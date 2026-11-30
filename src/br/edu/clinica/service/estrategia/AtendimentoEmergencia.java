package br.edu.clinica.service.estrategia;

import br.edu.clinica.model.Paciente;

import java.util.List;

/**
 * PADRÃO STRATEGY: estratégia concreta (emergência).
 * Diferente das outras, pula a fila: a triagem define a
 * prioridade e o paciente vai direto para a sala.
 */
public class AtendimentoEmergencia
        implements EstrategiaAtendimento {

    @Override
    public String getModalidade() {
        return "Emergência";
    }

    @Override
    public List<String> atender(Paciente paciente) {
        return List.of(
                "Classificação de risco de " + paciente.getNome(),
                "Direto para a sala de emergência, sem fila",
                "Atendimento imediato pela equipe de plantão");
    }
}
