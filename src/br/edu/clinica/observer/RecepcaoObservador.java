package br.edu.clinica.observer;

/** Recepção reage quando a consulta é cancelada (liberar o horário). */
public class RecepcaoObservador implements ObservadorConsulta {
    @Override
    public void atualizar(EventoConsulta evento) {
        if ("CANCELADA".equals(evento.estadoNovo())) {
            System.out.println("[Observer] Recepção avisada: horário de " + evento.consulta().getPaciente().getNome() + " liberado");
        }
    }
}
