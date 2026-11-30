package br.edu.clinica.service.template_method;

import br.edu.clinica.model.Prescricao;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Relatório de prescrições: além das operações primitivas, sobrescreve o hook
 * rodape() para acrescentar um aviso, reaproveitando o rodapé padrão via super.
 */
public class RelatorioPrescricao extends RelatorioTemplate {

    private final List<Prescricao> prescricoes;

    public RelatorioPrescricao(List<Prescricao> prescricoes) {
        this.prescricoes = prescricoes;
    }

    public RelatorioPrescricao(List<Prescricao> prescricoes, LocalDateTime emitidoEm) {
        super(emitidoEm);
        this.prescricoes = prescricoes;
    }

    @Override
    protected String titulo() {
        return "Relatorio de Prescricoes";
    }

    @Override
    protected List<String> linhasCorpo() {
        List<String> linhas = new ArrayList<>();
        for (Prescricao p : prescricoes) {
            linhas.add(p.getTextoPadronizado());
        }
        return linhas;
    }

    @Override
    protected String rodape() {
        return super.rodape() + System.lineSeparator()
                + "Uso conforme orientacao medica.";
    }
}
