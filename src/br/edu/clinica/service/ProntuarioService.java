package br.edu.clinica.service;

import br.edu.clinica.service.memento.HistoricoProntuario;
import br.edu.clinica.service.memento.Prontuario;
import br.edu.clinica.service.memento.ProntuarioSnapshot;

import java.util.Objects;

/**
 * PADRÃO MEMENTO: serviço que coordena Originator e Caretaker.
 */
public class ProntuarioService {
    private final Prontuario prontuario = new Prontuario();
    private final HistoricoProntuario historico = new HistoricoProntuario();

    public void escrever(String texto){
        Objects.requireNonNull(texto, "O texto do prontuário não pode ser nulo");
        historico.salvar(prontuario.criarSnapshot());
        prontuario.escrever(texto);
        System.out.println("[Memento] Prontuário agora: " + prontuario.getTextoAtual());
    }

    public void desfazer(){
        if (!historico.isEmpty()) {
            ProntuarioSnapshot snapshot = historico.desfazer();
            prontuario.restaurar(snapshot);
            System.out.println("[Memento] (undo) Restaurado: " + prontuario.getTextoAtual());
        } else {
            System.out.println("[Memento] Nenhuma alteração para desfazer");
        }
    }

    public String getTextoAtual() {
        return prontuario.getTextoAtual();
    }

    public boolean podeDesfazer() {
        return !historico.isEmpty();
    }
}
