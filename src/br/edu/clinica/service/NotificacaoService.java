package br.edu.clinica.service;

import br.edu.clinica.observer.EventoConsulta;
import br.edu.clinica.observer.ObservadorConsulta;

import java.util.ArrayList;
import java.util.List;

/** Observer (Subject): mantém os assinantes e os notifica a cada mudança de estado. */
public class NotificacaoService {
    private final List<ObservadorConsulta> observadores = new ArrayList<>();

    public void adicionarObservador(ObservadorConsulta obs){
        if (obs != null && !observadores.contains(obs)) {
            observadores.add(obs);
        }
    }

    public void removerObservador(ObservadorConsulta obs){
        observadores.remove(obs);
    }

    public int getQuantidadeObservadores(){
        return observadores.size();
    }

    public void notificarMudanca(EventoConsulta evento){
        System.out.println("[Service] Notificando: " + evento.estadoAnterior() + " -> " + evento.estadoNovo());
        // Cópia da lista: um observador pode se remover durante a notificação sem gerar ConcurrentModificationException.
        for (ObservadorConsulta obs : List.copyOf(observadores)) {
            obs.atualizar(evento);
        }
    }
}
