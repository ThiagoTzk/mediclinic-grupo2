package br.edu.clinica.observer;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.EstadoConsultaService;
import br.edu.clinica.service.NotificacaoService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Testes do Observer sem dependências externas. Executar: ver README (seção Observer). */
public class ObservadorConsultaTest {

    public static void main(String[] args) {
        notificaQuandoEstadoMuda();
        naoNotificaQuandoEstadoNaoMuda();
        removerObservadorInterrompeNotificacoes();
        observadorPodeSeRemoverDuranteNotificacao();
        System.out.println("OK: 4 testes do Observer passaram");
    }

    static void notificaQuandoEstadoMuda(){
        var svc = new NotificacaoService();
        List<EventoConsulta> recebidos = new ArrayList<>();
        svc.adicionarObservador(recebidos::add);
        var estado = new EstadoConsultaService(svc);

        estado.avancar(novaConsulta());

        check(recebidos.size() == 1, "esperava 1 evento, veio " + recebidos.size());
        check("AGENDADA".equals(recebidos.get(0).estadoAnterior()), "estado anterior incorreto");
        check("EM_ATENDIMENTO".equals(recebidos.get(0).estadoNovo()), "estado novo incorreto");
    }

    static void naoNotificaQuandoEstadoNaoMuda(){
        var svc = new NotificacaoService();
        int[] contador = {0};
        svc.adicionarObservador(e -> contador[0]++);
        var estado = new EstadoConsultaService(svc);
        var c = novaConsulta();

        estado.cancelar(c);   // muda para CANCELADA -> notifica
        estado.cancelar(c);   // já cancelada -> não muda -> não notifica
        estado.avancar(c);    // CANCELADA não avança -> não notifica

        check(contador[0] == 1, "esperava 1 notificação, veio " + contador[0]);
    }

    static void removerObservadorInterrompeNotificacoes(){
        var svc = new NotificacaoService();
        int[] contador = {0};
        ObservadorConsulta obs = e -> contador[0]++;
        svc.adicionarObservador(obs);
        svc.removerObservador(obs);
        new EstadoConsultaService(svc).avancar(novaConsulta());

        check(svc.getQuantidadeObservadores() == 0, "lista deveria estar vazia");
        check(contador[0] == 0, "observador removido não deveria ser chamado");
    }

    static void observadorPodeSeRemoverDuranteNotificacao(){
        var svc = new NotificacaoService();
        int[] autoRemovido = {0};
        int[] outro = {0};
        ObservadorConsulta[] self = new ObservadorConsulta[1];
        self[0] = e -> { autoRemovido[0]++; svc.removerObservador(self[0]); };
        svc.adicionarObservador(self[0]);
        svc.adicionarObservador(e -> outro[0]++);
        var estado = new EstadoConsultaService(svc);
        var c = novaConsulta();

        estado.avancar(c);   // ambos são chamados; o primeiro se remove
        estado.avancar(c);   // só o segundo é chamado

        check(autoRemovido[0] == 1, "observador auto-removido deveria ser chamado só uma vez");
        check(outro[0] == 2, "outro observador deveria ser chamado nas duas notificações");
    }

    private static Consulta novaConsulta(){
        return new Consulta(new Paciente("Teste", "000"), new Medico("Médico", "CRM-0", "Clínico"),
                LocalDateTime.now().plusDays(1));
    }

    private static void check(boolean condicao, String mensagem){
        if (!condicao) throw new AssertionError("FALHOU: " + mensagem);
    }
}
