package br.edu.clinica.service.estrategia;

import br.edu.clinica.model.Paciente;

import java.util.List;

/**
 * PADRÃO STRATEGY: interface da estratégia.
 *
 * Cada modalidade de atendimento da clínica (presencial,
 * telemedicina, emergência) é um algoritmo diferente que
 * implementa esta interface. O contexto
 * (EstrategiaAtendimentoService) conhece só esta interface,
 * por isso uma modalidade nova entra sem mexer nele.
 */
public interface EstrategiaAtendimento {

    /** Nome da modalidade, usado na saída do sistema. */
    String getModalidade();

    /**
     * Executa o atendimento do paciente e devolve as etapas
     * realizadas, na ordem. Devolver a lista (em vez de só
     * imprimir) permite testar cada estratégia isoladamente.
     */
    List<String> atender(Paciente paciente);
}
