package br.edu.clinica.controller;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.Prescricao;
import br.edu.clinica.model.RegistroClinico;
import br.edu.clinica.model.RegistroConsulta;
import br.edu.clinica.model.RegistroPrescricao;
import br.edu.clinica.service.RelatorioService;
import br.edu.clinica.service.VisitaService;
import br.edu.clinica.view.ConsoleView;

import java.time.LocalDateTime;
import java.util.List;

public class RelatorioController {
    private final ConsoleView view = new ConsoleView();
    private final RelatorioService relatorioService = new RelatorioService();
    private final VisitaService visitaService = new VisitaService();

    public void gerarRelatorio(){
        view.titulo("Template Method — Relatórios");
        var medico = new Medico("Ana Souza", "CRM-123", "Clinica Geral");
        List<Consulta> consultas = List.of(
                new Consulta(new Paciente("Maria Silva", "111.111.111-11"), medico, LocalDateTime.now().plusDays(1).withSecond(0).withNano(0)),
                new Consulta(new Paciente("Joao Pereira", "222.222.222-22"), medico, LocalDateTime.now().plusDays(2).withSecond(0).withNano(0))
        );
        relatorioService.gerarRelatorioConsulta(consultas);
        view.linha();
        relatorioService.gerarRelatorioPrescricao(List.of(
                new Prescricao("1cp 8/8h por 5d"),
                new Prescricao("2cp 12/12h por 7d")
        ));
        view.linha();
    }

    public void executarVisitante(){
        view.titulo("Visitor — Operação sobre registros diversos");
        List<RegistroClinico> registros = List.of(
                new RegistroConsulta("c-001"),
                new RegistroPrescricao("p-010"),
                new RegistroConsulta("c-002")
        );
        visitaService.visitarRegistros(registros);
        view.linha();
    }
}
