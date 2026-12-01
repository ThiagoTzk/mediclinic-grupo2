package br.edu.clinica.observer;

import br.edu.clinica.model.Consulta;

/** Dados entregues aos observadores quando o estado de uma consulta muda. */
public record EventoConsulta(Consulta consulta, String estadoAnterior, String estadoNovo) {}
