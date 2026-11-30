package br.edu.clinica.service.estrategia;

import br.edu.clinica.model.Paciente;

import java.util.List;

/** PADRÃO STRATEGY: estratégia concreta (consulta no local). */
public class AtendimentoPresencial
        implements EstrategiaAtendimento {

    @Override
    public String getModalidade() {
        return "Presencial";
    }

    @Override
    public List<String> atender(Paciente paciente) {
        return List.of(
                "Check-in de " + paciente.getNome()
                        + " na recepção",
                "Aguarda chamada na sala de espera",
                "Consulta realizada no consultório");
    }
}
