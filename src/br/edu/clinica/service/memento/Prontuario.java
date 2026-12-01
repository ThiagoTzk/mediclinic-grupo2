package br.edu.clinica.service.memento;

import java.util.Objects;

/**
 * PADRÃO MEMENTO: Originator.
 *
 * Conhece o estado atual e cria/restaura snapshots dele.
 */
public class Prontuario {
    private String textoAtual = "";

    public void escrever(String texto) {
        textoAtual = Objects.requireNonNull(
                texto, "O texto do prontuário não pode ser nulo");
    }

    public String getTextoAtual() {
        return textoAtual;
    }

    public ProntuarioSnapshot criarSnapshot() {
        return new ProntuarioSnapshot(textoAtual);
    }

    public void restaurar(ProntuarioSnapshot snapshot) {
        textoAtual = Objects.requireNonNull(
                snapshot, "O snapshot não pode ser nulo").getTexto();
    }
}
