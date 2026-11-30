package br.edu.clinica.service;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.estrategia.EstrategiaAtendimento;

import java.util.List;
import java.util.Objects;

/**
 * PADRÃO STRATEGY: contexto.
 *
 * Antes havia um método fixo por modalidade
 * (atenderPresencial, atenderTelemedicina, atenderEmergencia).
 * Agora o serviço guarda uma estratégia e delega o atendimento
 * a ela; a modalidade é trocada em tempo de execução.
 */
public class EstrategiaAtendimentoService {

    private EstrategiaAtendimento estrategia;

    public void definirEstrategia(
            EstrategiaAtendimento nova) {
        this.estrategia = Objects.requireNonNull(
                nova, "A estratégia não pode ser nula");
    }

    public EstrategiaAtendimento getEstrategia() {
        return estrategia;
    }

    public List<String> atender(Paciente paciente) {
        // Falha clara em vez de NullPointerException lá dentro.
        if (estrategia == null) {
            throw new IllegalStateException(
                    "Nenhuma estratégia de atendimento definida");
        }
        List<String> etapas = estrategia.atender(paciente);

        // Só o nome do paciente vai para a tela, nunca o CPF.
        System.out.println("[Strategy] "
                + estrategia.getModalidade()
                + " | Paciente: " + paciente.getNome());
        for (int i = 0; i < etapas.size(); i++) {
            System.out.println(
                    "  " + (i + 1) + ". " + etapas.get(i));
        }
        return etapas;
    }
}
