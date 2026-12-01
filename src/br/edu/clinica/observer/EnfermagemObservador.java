package br.edu.clinica.observer;

/** Enfermagem reage quando o paciente entra em atendimento. */
public class EnfermagemObservador implements ObservadorConsulta {
    @Override
    public void atualizar(EventoConsulta evento) {
        if ("EM_ATENDIMENTO".equals(evento.estadoNovo())) {
            System.out.println("[Observer] Enfermagem avisada: " + evento.consulta().getPaciente().getNome() + " em atendimento");
        }
    }
}
