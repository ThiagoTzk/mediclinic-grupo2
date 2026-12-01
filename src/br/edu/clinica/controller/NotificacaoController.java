package br.edu.clinica.controller;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.observer.EnfermagemObservador;
import br.edu.clinica.observer.FarmaciaObservador;
import br.edu.clinica.observer.RecepcaoObservador;
import br.edu.clinica.service.ComunicacaoService;
import br.edu.clinica.service.EstadoConsultaService;
import br.edu.clinica.service.NotificacaoService;
import br.edu.clinica.view.ConsoleView;

import java.time.LocalDateTime;

public class NotificacaoController {
    private final ConsoleView view = new ConsoleView();
    private final ComunicacaoService comunicacaoService = new ComunicacaoService();
    private final NotificacaoService notificacaoService = new NotificacaoService();

    public void comunicarEntreSetores(){
        view.titulo("Mediator — Comunicação entre setores");
        comunicacaoService.enviar("Recepcao", "Laboratorio", "Paciente aguardando coleta.");
        comunicacaoService.enviar("Laboratorio", "Farmacia", "Exame liberado; preparar medicação.");
        view.linha();
    }

    public void dispararNotificacoes(){
        view.titulo("Observer — Eventos e Assinantes");
        notificacaoService.adicionarObservador(new EnfermagemObservador());
        notificacaoService.adicionarObservador(new FarmaciaObservador());
        notificacaoService.adicionarObservador(new RecepcaoObservador());

        var estadoService = new EstadoConsultaService(notificacaoService);
        var consulta = new Consulta(new Paciente("Fábio", "666"), new Medico("Ana", "CRM-9", "Clínico"),
                LocalDateTime.now().plusHours(2));
        estadoService.avancar(consulta);   // AGENDADA -> EM_ATENDIMENTO (Enfermagem)
        estadoService.avancar(consulta);   // EM_ATENDIMENTO -> CONCLUIDA (Farmácia)

        var cancelada = new Consulta(new Paciente("Gabriela", "777"), new Medico("Ana", "CRM-9", "Clínico"),
                LocalDateTime.now().plusHours(4));
        estadoService.cancelar(cancelada); // AGENDADA -> CANCELADA (Recepção)
        view.linha();
    }
}
