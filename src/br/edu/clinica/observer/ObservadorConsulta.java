package br.edu.clinica.observer;

/**
 * Observer: interface que todo assinante de eventos de consulta implementa.
 * O Subject (NotificacaoService) chama atualizar() sempre que o estado muda.
 */
@FunctionalInterface
public interface ObservadorConsulta {
    void atualizar(EventoConsulta evento);
}
