package br.edu.clinica.observer;

/** Farmácia reage quando a consulta é concluída (prescrição pode ser aviada). */
public class FarmaciaObservador implements ObservadorConsulta {
    @Override
    public void atualizar(EventoConsulta evento) {
        if ("CONCLUIDA".equals(evento.estadoNovo())) {
            System.out.println("[Observer] Farmácia avisada: preparar prescrição de " + evento.consulta().getPaciente().getNome());
        }
    }
}
