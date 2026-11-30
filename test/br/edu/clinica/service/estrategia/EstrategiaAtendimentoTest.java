package br.edu.clinica.service.estrategia;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.EstrategiaAtendimentoService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;

/**
 * Testes automatizados do padrão Strategy.
 *
 * Não usa JUnit para rodar só com o JDK, sem baixar nada:
 * cada teste é um método, e o programa termina com código 1
 * se algum falhar (é o que um script ou CI usa para saber).
 */
public class EstrategiaAtendimentoTest {

    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args) {
        executar("presencial segue as etapas do consultório",
                EstrategiaAtendimentoTest::presencial);
        executar("telemedicina segue as etapas da videochamada",
                EstrategiaAtendimentoTest::telemedicina);
        executar("emergência passa direto, sem fila",
                EstrategiaAtendimentoTest::emergencia);
        executar("contexto troca a estratégia durante a execução",
                EstrategiaAtendimentoTest::trocaEmTempoDeExecucao);
        executar("estratégia nova funciona sem mudar o contexto",
                EstrategiaAtendimentoTest::estrategiaNova);
        executar("contexto sem estratégia avisa o erro",
                EstrategiaAtendimentoTest::semEstrategia);
        executar("saída mostra o nome e nunca o CPF",
                EstrategiaAtendimentoTest::naoExpoeCpf);

        System.out.println();
        System.out.println(aprovados + " aprovado(s), "
                + reprovados + " reprovado(s)");
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    // ---------- testes ----------

    static void presencial() {
        var etapas = new AtendimentoPresencial().atender(igor());
        igual("Presencial",
                new AtendimentoPresencial().getModalidade());
        igual(3, etapas.size());
        verdade(etapas.get(0).contains("recepção"));
        verdade(etapas.get(2).contains("consultório"));
    }

    static void telemedicina() {
        var etapas = new AtendimentoTelemedicina().atender(igor());
        igual("Telemedicina",
                new AtendimentoTelemedicina().getModalidade());
        verdade(etapas.get(0).contains("sala virtual"));
        verdade(etapas.get(2).contains("videochamada"));
    }

    static void emergencia() {
        var etapas = new AtendimentoEmergencia().atender(igor());
        igual("Emergência",
                new AtendimentoEmergencia().getModalidade());
        verdade(etapas.get(0).contains("Classificação de risco"));
        verdade(etapas.get(1).contains("sem fila"));
    }

    static void trocaEmTempoDeExecucao() {
        var servico = new EstrategiaAtendimentoService();
        var paciente = igor();

        servico.definirEstrategia(new AtendimentoPresencial());
        var primeira = silencioso(() -> servico.atender(paciente));

        // Mesmo objeto de serviço, só a estratégia mudou.
        servico.definirEstrategia(new AtendimentoEmergencia());
        var segunda = silencioso(() -> servico.atender(paciente));

        verdade(primeira.get(0).contains("recepção"));
        verdade(segunda.get(1).contains("sem fila"));
    }

    static void estrategiaNova() {
        // Modalidade que não existe no sistema, criada só aqui.
        // Se o contexto aceita sem alteração, ele está aberto
        // para extensão e fechado para modificação.
        EstrategiaAtendimento domiciliar =
                new EstrategiaAtendimento() {
            public String getModalidade() {
                return "Domiciliar";
            }

            public List<String> atender(Paciente p) {
                return List.of("Visita na casa de " + p.getNome());
            }
        };
        var servico = new EstrategiaAtendimentoService();
        servico.definirEstrategia(domiciliar);
        var etapas = silencioso(() -> servico.atender(igor()));
        igual(List.of("Visita na casa de Igor"), etapas);
    }

    static void semEstrategia() {
        var servico = new EstrategiaAtendimentoService();
        try {
            servico.atender(igor());
            falhar("deveria lançar IllegalStateException");
        } catch (IllegalStateException esperado) {
            verdade(esperado.getMessage().contains("Nenhuma"));
        }
        try {
            servico.definirEstrategia(null);
            falhar("deveria recusar estratégia nula");
        } catch (NullPointerException esperado) {
            // ok
        }
    }

    static void naoExpoeCpf() {
        var servico = new EstrategiaAtendimentoService();
        var paciente = new Paciente("Igor", "123.456.789-00");
        var saida = new ByteArrayOutputStream();
        var original = System.out;
        System.setOut(new PrintStream(saida));
        try {
            for (EstrategiaAtendimento e : List.of(
                    new AtendimentoPresencial(),
                    new AtendimentoTelemedicina(),
                    new AtendimentoEmergencia())) {
                servico.definirEstrategia(e);
                servico.atender(paciente);
            }
        } finally {
            System.setOut(original);
        }
        verdade(saida.toString().contains("Igor"));
        verdade(!saida.toString().contains("123.456.789-00"));
    }

    // ---------- apoio ----------

    private static Paciente igor() {
        return new Paciente("Igor", "555");
    }

    interface Acao<T> {
        T executar();
    }

    // Esconde o que o serviço imprime para a saída do teste
    // ficar só com o resultado de cada verificação.
    private static <T> T silencioso(Acao<T> acao) {
        var original = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            return acao.executar();
        } finally {
            System.setOut(original);
        }
    }

    private static void executar(String nome, Runnable teste) {
        try {
            teste.run();
            aprovados++;
            System.out.println("[OK]    " + nome);
        } catch (AssertionError | RuntimeException e) {
            reprovados++;
            System.out.println("[FALHA] " + nome + ": "
                    + e.getMessage());
        }
    }

    private static void igual(Object esperado, Object obtido) {
        if (!esperado.equals(obtido)) {
            falhar("esperado <" + esperado + "> mas veio <"
                    + obtido + ">");
        }
    }

    private static void verdade(boolean condicao) {
        if (!condicao) {
            falhar("condição falsa");
        }
    }

    private static void falhar(String mensagem) {
        throw new AssertionError(mensagem);
    }
}
