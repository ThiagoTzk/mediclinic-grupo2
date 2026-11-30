package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Prescricao;
import br.edu.clinica.service.template_method.RelatorioConsulta;
import br.edu.clinica.service.template_method.RelatorioPrescricao;
import br.edu.clinica.service.template_method.RelatorioTemplate;

import java.util.List;

public class RelatorioService {

    /** Gera e exibe qualquer relatório; o serviço não conhece o formato de cada um. */
    public String emitir(RelatorioTemplate relatorio){
        String texto = relatorio.gerar();
        System.out.println("[Service] (Template) Relatório gerado:");
        System.out.print(texto);
        return texto;
    }

    public String gerarRelatorioConsulta(List<Consulta> consultas){
        return emitir(new RelatorioConsulta(consultas));
    }

    public String gerarRelatorioPrescricao(List<Prescricao> prescricoes){
        return emitir(new RelatorioPrescricao(prescricoes));
    }
}
