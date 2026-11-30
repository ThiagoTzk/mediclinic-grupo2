package br.edu.clinica.service.template_method;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.Prescricao;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Testes automatizados do Template Method, sem dependências externas.
 * Execução: ver README (scripts/testar-template-method.sh). Sai com código 1 se algum teste falhar.
 */
public class RelatorioTemplateTest {

    private static final LocalDateTime EMISSAO = LocalDateTime.of(2026, 11, 30, 10, 0);
    private static int falhas = 0;
    private static int total = 0;

    public static void main(String[] args) {
        executar("ordem cabecalho -> corpo -> rodape (consulta)", RelatorioTemplateTest::ordemDosPassos);
        executar("relatorio de consulta usa dados da Consulta", RelatorioTemplateTest::conteudoConsulta);
        executar("relatorio de prescricao sobrescreve o rodape via super", RelatorioTemplateTest::rodapePrescricao);
        executar("lista vazia gera '(nenhum registro)'", RelatorioTemplateTest::listaVazia);
        executar("hook incluirRodape()=false omite o rodape", RelatorioTemplateTest::hookOmiteRodape);
        executar("gerar() e final (esqueleto nao pode ser alterado)", RelatorioTemplateTest::gerarEFinal);

        System.out.println("\n" + (total - falhas) + "/" + total + " testes passaram.");
        if (falhas > 0) System.exit(1);
    }

    static void ordemDosPassos() {
        String r = new RelatorioConsulta(List.of(consulta()), EMISSAO).gerar();
        int cab = r.indexOf("MediClinic - Relatorio de Consultas");
        int corpo = r.indexOf("1. ");
        int rod = r.indexOf("Total de registros: 1");
        verdade(cab >= 0 && corpo > cab && rod > corpo, "ordem incorreta:\n" + r);
        verdade(r.contains("Emitido em: 30/11/2026 10:00"), "data de emissao ausente");
    }

    static void conteudoConsulta() {
        String r = new RelatorioConsulta(List.of(consulta()), EMISSAO).gerar();
        verdade(r.contains("Maria Silva") && r.contains("Ana Souza") && r.contains("[AGENDADA]"),
                "dados da consulta ausentes:\n" + r);
    }

    static void rodapePrescricao() {
        String r = new RelatorioPrescricao(List.of(new Prescricao("1cp 8/8h por 5d")), EMISSAO).gerar();
        verdade(r.contains("Relatorio de Prescricoes"), "titulo errado");
        verdade(r.contains("1. 1cp 8/8h por 5d"), "corpo errado");
        verdade(r.contains("Total de registros: 1"), "rodape padrao (super) ausente");
        verdade(r.contains("Uso conforme orientacao medica."), "rodape especializado ausente");
    }

    static void listaVazia() {
        String r = new RelatorioPrescricao(List.of(), EMISSAO).gerar();
        verdade(r.contains("(nenhum registro)") && r.contains("Total de registros: 0"), "lista vazia mal tratada:\n" + r);
    }

    static void hookOmiteRodape() {
        RelatorioTemplate semRodape = new RelatorioTemplate(EMISSAO) {
            @Override protected String titulo() { return "Teste"; }
            @Override protected List<String> linhasCorpo() { return List.of("a"); }
            @Override protected boolean incluirRodape() { return false; }
        };
        String r = semRodape.gerar();
        verdade(r.contains("1. a") && !r.contains("Total de registros"), "hook ignorado:\n" + r);
    }

    static void gerarEFinal() throws Exception {
        int mods = RelatorioTemplate.class.getMethod("gerar").getModifiers();
        verdade(java.lang.reflect.Modifier.isFinal(mods), "gerar() deveria ser final");
    }

    // ---- utilitários mínimos ----

    private static Consulta consulta() {
        return new Consulta(new Paciente("Maria Silva", "111.111.111-11"),
                new Medico("Ana Souza", "CRM-123", "Clinica Geral"),
                LocalDateTime.of(2026, 12, 1, 9, 0));
    }

    private interface Teste { void rodar() throws Exception; }

    private static void executar(String nome, Teste t) {
        total++;
        try {
            t.rodar();
            System.out.println("[OK]    " + nome);
        } catch (Throwable e) {
            falhas++;
            System.out.println("[FALHA] " + nome + " -> " + e.getMessage());
        }
    }

    private static void verdade(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }
}
