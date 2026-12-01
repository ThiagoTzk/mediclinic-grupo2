package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.observer.EventoConsulta;

public class EstadoConsultaService {

    private final NotificacaoService notificacaoService;

    public EstadoConsultaService(){
        this(new NotificacaoService());
    }

    public EstadoConsultaService(NotificacaoService notificacaoService){
        this.notificacaoService = notificacaoService;
    }

    public void avancar(Consulta c){
        // PADRÃO SUGERIDO: STATE
        // Ideia: encapsular cada estado como classe (Agendada, EmAtendimento, Concluida, Cancelada)
        // com transições válidas via método "avancar/cancelar".
        // TODO alunos: substituir String por objeto EstadoConsulta.
        String anterior = c.getEstado();
        switch (anterior) {
            case "AGENDADA" -> c.setEstado("EM_ATENDIMENTO");
            case "EM_ATENDIMENTO" -> c.setEstado("CONCLUIDA");
            default -> { /* nada */ }
        }
        System.out.println("[Service] Estado => " + c.getEstado());
        notificarSeMudou(c, anterior);
    }

    public void cancelar(Consulta c){
        // TODO alunos: mover esta transição para o Estado (padrão State).
        String anterior = c.getEstado();
        c.setEstado("CANCELADA");
        System.out.println("[Service] Estado => " + c.getEstado());
        notificarSeMudou(c, anterior);
    }

    private void notificarSeMudou(Consulta c, String anterior){
        if (!anterior.equals(c.getEstado())) {
            notificacaoService.notificarMudanca(new EventoConsulta(c, anterior, c.getEstado()));
        }
    }
}
