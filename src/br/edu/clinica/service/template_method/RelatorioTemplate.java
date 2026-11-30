package br.edu.clinica.service.template_method;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Template Method: define o esqueleto fixo da geração de relatórios do MediClinic
 * (cabeçalho -> corpo -> rodapé) e deixa para as subclasses os passos que variam.
 *
 * - gerar(): método-template (final, a ordem dos passos não pode ser alterada).
 * - titulo() / linhasCorpo(): operações primitivas (abstratas, obrigatórias).
 * - cabecalho() / rodape(): passos com implementação padrão, podem ser sobrescritos (hooks).
 * - incluirRodape(): hook booleano para ligar/desligar um passo opcional.
 */
public abstract class RelatorioTemplate {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final String SEPARADOR = "---------------------------------------";

    private final LocalDateTime emitidoEm;

    protected RelatorioTemplate() {
        this(LocalDateTime.now());
    }

    /** Permite fixar a data de emissão (útil para testes determinísticos). */
    protected RelatorioTemplate(LocalDateTime emitidoEm) {
        this.emitidoEm = emitidoEm;
    }

    /** Método-template: o esqueleto do algoritmo. Subclasses NÃO podem alterá-lo. */
    public final String gerar() {
        StringBuilder sb = new StringBuilder();
        sb.append(cabecalho()).append(System.lineSeparator());
        sb.append(corpo()).append(System.lineSeparator());
        if (incluirRodape()) {
            sb.append(rodape()).append(System.lineSeparator());
        }
        return sb.toString();
    }

    // ---- Operações primitivas: cada relatório concreto DEVE implementar ----

    protected abstract String titulo();

    protected abstract List<String> linhasCorpo();

    // ---- Passos com implementação padrão (hooks) ----

    protected String cabecalho() {
        return "MediClinic - " + titulo() + System.lineSeparator()
                + "Emitido em: " + emitidoEm.format(FORMATO) + System.lineSeparator()
                + SEPARADOR;
    }

    protected String corpo() {
        List<String> linhas = linhasCorpo();
        if (linhas.isEmpty()) {
            return "(nenhum registro)";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < linhas.size(); i++) {
            if (i > 0) sb.append(System.lineSeparator());
            sb.append(i + 1).append(". ").append(linhas.get(i));
        }
        return sb.toString();
    }

    protected String rodape() {
        return SEPARADOR + System.lineSeparator() + "Total de registros: " + linhasCorpo().size();
    }

    /** Hook: subclasses podem retornar false para omitir o rodapé. */
    protected boolean incluirRodape() {
        return true;
    }
}
