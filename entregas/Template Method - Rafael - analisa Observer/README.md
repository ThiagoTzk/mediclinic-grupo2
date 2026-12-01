# Template Method: Rafael Alves

Padrão implementado: **Template Method**. Segundo padrão analisado: **Observer** (Waldemar Lins).

O código está integrado ao sistema, em `src/` e `test/` na raiz do repositório. Esta pasta
explica o que foi feito e como verificar.

## O problema

O `RelatorioService` original era só um esboço: `gerarRelatorioConsulta()` imprimia uma
mensagem fixa e deixava um `TODO` pedindo o esqueleto `cabecalho()` → `corpo()` → `rodape()`.
O sistema precisa de relatórios de tipos diferentes (consultas, prescrições e outros no
futuro). Sem uma estrutura comum, cada tipo repetiria a mesma sequência de passos, e uma
mudança no formato geral exigiria alterar todos eles.

## A solução

`RelatorioTemplate` é uma classe abstrata cujo método `gerar()` é `final` e fixa a ordem dos
passos. O que varia (título e linhas do corpo) fica em métodos abstratos que cada relatório
implementa. O rodapé tem uma versão padrão que as subclasses podem estender.

```java
// Método-template: a ordem dos passos não pode ser alterada pelas subclasses
public final String gerar() {
    StringBuilder sb = new StringBuilder();
    sb.append(cabecalho()).append(System.lineSeparator());
    sb.append(corpo()).append(System.lineSeparator());
    if (incluirRodape()) {
        sb.append(rodape()).append(System.lineSeparator());
    }
    return sb.toString();
}

// Cliente: o serviço só conhece a abstração
relatorioService.emitir(new RelatorioPrescricao(prescricoes));
```

## Arquivos

| Arquivo | Papel no padrão | Situação |
|---|---|---|
| [RelatorioTemplate.java](../../src/br/edu/clinica/service/template_method/RelatorioTemplate.java) | Classe abstrata com o método-template | criado |
| [RelatorioConsulta.java](../../src/br/edu/clinica/service/template_method/RelatorioConsulta.java) | Classe concreta | criado |
| [RelatorioPrescricao.java](../../src/br/edu/clinica/service/template_method/RelatorioPrescricao.java) | Classe concreta (estende o rodapé) | criado |
| [RelatorioService.java](../../src/br/edu/clinica/service/RelatorioService.java) | Cliente | modificado |
| [RelatorioController.java](../../src/br/edu/clinica/controller/RelatorioController.java) | Cliente (só o método `gerarRelatorio`) | modificado |
| [RelatorioTemplateTest.java](../../test/br/edu/clinica/service/template_method/RelatorioTemplateTest.java) | Testes automatizados | criado |

## Como verificar

Na raiz do repositório, com JDK 17 ou mais novo.

**Ver funcionando no sistema:**

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No bloco `== Template Method — Relatórios ==` os dois relatórios saem com o mesmo esqueleto
e conteúdos diferentes (as datas mudam a cada execução):

```
MediClinic - Relatorio de Consultas
Emitido em: 30/11/2026 17:42
---------------------------------------
1. Maria Silva com Dr(a). Ana Souza - Clinica Geral em 2026-12-01T17:42 [AGENDADA]
2. Joao Pereira com Dr(a). Ana Souza - Clinica Geral em 2026-12-02T17:42 [AGENDADA]
---------------------------------------
Total de registros: 2

MediClinic - Relatorio de Prescricoes
Emitido em: 30/11/2026 17:42
---------------------------------------
1. 1cp 8/8h por 5d
2. 2cp 12/12h por 7d
---------------------------------------
Total de registros: 2
Uso conforme orientacao medica.
```

**Testes automatizados** (sem JUnit; rodam só com o JDK):

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/template_method/RelatorioTemplateTest.java
java -cp out br.edu.clinica.service.template_method.RelatorioTemplateTest
```

Saída esperada: `6/6 testes passaram.` Os testes cobrem a ordem dos passos, o uso dos dados de
`Consulta`, a extensão do rodapé via `super`, a lista vazia, o hook `incluirRodape()` e que
`gerar()` é `final`. Se algum falhar, o programa mostra `[FALHA]` e termina com código 1.

## Relatório

O relatório individual (Template Method + análise do Observer) está nesta pasta:
[Relatorio_AV3_Template_Method_Rafael.pdf](Relatorio_AV3_Template_Method_Rafael.pdf).