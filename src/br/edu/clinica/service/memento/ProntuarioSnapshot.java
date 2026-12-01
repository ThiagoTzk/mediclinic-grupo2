package br.edu.clinica.service.memento;

/**
 * PADRÃO MEMENTO: Memento/Snapshot.
 *
 * A classe expõe somente uma leitura do estado e não permite alterar o texto.
 */
public final class ProntuarioSnapshot {
    private final String texto;

    public ProntuarioSnapshot(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}
