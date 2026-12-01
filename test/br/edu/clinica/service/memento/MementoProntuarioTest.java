package br.edu.clinica.service.memento;

import br.edu.clinica.service.ProntuarioService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

public class MementoProntuarioTest {
    private static int aprovados = 0;
    private static int reprovados = 0;

    public static void main(String[] args) {
        executar("estado inicial começa vazio",
                MementoProntuarioTest::estadoInicial);
        executar("escrever atualiza o Originator",
                MementoProntuarioTest::escreverAtualiza);
        executar("desfazer restaura o estado anterior",
                MementoProntuarioTest::desfazUmaAlteracao);
        executar("desfazer percorre várias alterações",
                MementoProntuarioTest::desfazMultiplasAlteracoes);
        executar("caretaker informa vazio e quantidade",
                MementoProntuarioTest::caretaker);
        executar("texto nulo é rejeitado",
                MementoProntuarioTest::textoNulo);
        executar("snapshot mantém o estado registrado",
                MementoProntuarioTest::snapshotImutavel);

        System.out.println();
        System.out.println(aprovados + " aprovado(s), "
                + reprovados + " reprovado(s)");
        if (reprovados > 0) {
            System.exit(1);
        }
    }

    static void estadoInicial() {
        igual("", silencioso(() -> new ProntuarioService().getTextoAtual()));
    }

    static void escreverAtualiza() {
        var service = new ProntuarioService();
        silencioso(() -> service.escrever("Entrada 1"));
        igual("Entrada 1", service.getTextoAtual());
        verdade(service.podeDesfazer());
    }

    static void desfazUmaAlteracao() {
        var service = new ProntuarioService();
        silencioso(() -> service.escrever("Entrada 1"));
        silencioso(() -> service.escrever("Entrada 2"));
        silencioso(service::desfazer);
        igual("Entrada 1", service.getTextoAtual());
    }

    static void desfazMultiplasAlteracoes() {
        var service = new ProntuarioService();
        silencioso(() -> service.escrever("Entrada 1"));
        silencioso(() -> service.escrever("Entrada 2"));
        silencioso(service::desfazer);
        silencioso(service::desfazer);
        igual("", service.getTextoAtual());
        verdade(!service.podeDesfazer());
    }

    static void caretaker() {
        var historico = new HistoricoProntuario();
        verdade(historico.isEmpty());
        historico.salvar(new ProntuarioSnapshot("A"));
        historico.salvar(new ProntuarioSnapshot("B"));
        igual(2, historico.getQuantidade());
        igual("B", historico.desfazer().getTexto());
        igual("A", historico.desfazer().getTexto());
        verdade(historico.isEmpty());
    }

    static void textoNulo() {
        var service = new ProntuarioService();
        try {
            service.escrever(null);
            falhar("deveria lançar NullPointerException");
        } catch (NullPointerException esperado) {
            // ok
        }
    }

    static void snapshotImutavel() {
        var prontuario = new Prontuario();
        prontuario.escrever("Estado 1");
        var snapshot = prontuario.criarSnapshot();
        prontuario.escrever("Estado 2");
        igual("Estado 1", snapshot.getTexto());
        prontuario.restaurar(snapshot);
        igual("Estado 1", prontuario.getTextoAtual());
    }

    interface Acao {
        void executar();
    }

    interface Resultado<T> {
        T executar();
    }

    private static void silencioso(Acao acao) {
        var original = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream()));
        try {
            acao.executar();
        } finally {
            System.setOut(original);
        }
    }

    private static <T> T silencioso(Resultado<T> acao) {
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
            System.out.println("[FALHA] " + nome + ": " + e.getMessage());
        }
    }

    private static void igual(Object esperado, Object obtido) {
        if (!esperado.equals(obtido)) {
            falhar("esperado <" + esperado + "> mas veio <" + obtido + ">");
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
