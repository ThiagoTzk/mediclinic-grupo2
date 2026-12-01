package br.edu.clinica.service.memento;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * PADRÃO MEMENTO: Caretaker.
 *
 * Guarda snapshots sem conhecer os detalhes internos do estado.
 */
public class HistoricoProntuario {
    private final Deque<ProntuarioSnapshot> snapshots = new ArrayDeque<>();

    public void salvar(ProntuarioSnapshot snapshot) {
        snapshots.push(Objects.requireNonNull(
                snapshot, "O snapshot não pode ser nulo"));
    }

    public ProntuarioSnapshot desfazer() {
        if (snapshots.isEmpty()) {
            throw new NoSuchElementException(
                    "Nenhuma alteração para desfazer");
        }
        return snapshots.pop();
    }

    public boolean isEmpty() {
        return snapshots.isEmpty();
    }

    public int getQuantidade() {
        return snapshots.size();
    }
}
