package br.edu.clinica.service.estrategia;

import br.edu.clinica.model.Paciente;

import java.util.List;

/** PADRÃO STRATEGY: estratégia concreta (consulta por vídeo). */
public class AtendimentoTelemedicina
        implements EstrategiaAtendimento {

    @Override
    public String getModalidade() {
        return "Telemedicina";
    }

    @Override
    public List<String> atender(Paciente paciente) {
        return List.of(
                "Link da sala virtual enviado a "
                        + paciente.getNome(),
                "Conexão de áudio e vídeo verificada",
                "Consulta realizada por videochamada");
    }
}
