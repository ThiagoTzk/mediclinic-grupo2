package br.edu.clinica.service.template_method;

import br.edu.clinica.model.Consulta;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Relatório de consultas: só define o título e como cada consulta vira uma linha. */
public class RelatorioConsulta extends RelatorioTemplate {

    private final List<Consulta> consultas;

    public RelatorioConsulta(List<Consulta> consultas) {
        this.consultas = consultas;
    }

    public RelatorioConsulta(List<Consulta> consultas, LocalDateTime emitidoEm) {
        super(emitidoEm);
        this.consultas = consultas;
    }

    @Override
    protected String titulo() {
        return "Relatorio de Consultas";
    }

    @Override
    protected List<String> linhasCorpo() {
        List<String> linhas = new ArrayList<>();
        for (Consulta c : consultas) {
            linhas.add(c.toString());
        }
        return linhas;
    }
}
