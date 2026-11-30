# MediClinic: Grupo 2

MediClinic: pseudo-sistema de clínica usado na AV3 de Padrões de Projeto para aplicar
padrões comportamentais do GoF. Projeto-base do professor:
https://github.com/viniciusjlc/projeto-padroes-comportamentais

## Grupo 2

Padrões sorteados: Memento, Observer, Strategy e Template Method.

| Integrante | Padrão implementado | Padrão analisado | Pasta |
|---|---|---|---|
| Thiago José Camêlo Nunes | Strategy | Memento | [Strategy - Thiago - analisa Memento](<entregas/Strategy - Thiago - analisa Memento/>) |
| Rodrigo Abreu | Memento | Strategy | (criar) |
| Waldemar Lins | Observer | (preencher) | (criar) |
| Rafael Alves | Template Method | (preencher) | (criar) |

## Organização do repositório

O código dos quatro padrões fica **integrado num único sistema**, como pede a atividade
("mantendo a estrutura geral do sistema"). Cada integrante cria a sua pasta em `entregas/`, com
a explicação do seu padrão, como verificar e o relatório individual. Nome da pasta:
`<Padrão> - <Nome> - analisa <Padrão>` (exemplo: `Strategy - Thiago - analisa Memento`).

```
src/        código do MediClinic com os quatro padrões
test/       testes automatizados de cada padrão
entregas/   uma pasta por integrante (explicação, verificação, relatório)
```

## Requisitos

- JDK 17 ou mais novo (o projeto usa `var` e `List.of`).
- Nenhuma biblioteca externa.

Os comandos abaixo são executados na raiz do repositório e funcionam igual no Windows, no
macOS e no Linux.

## Executar o sistema inteiro

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No IntelliJ: abrir a pasta do projeto e executar `ClinicaMain`. A saída mostra um bloco
para cada padrão.

## Como verificar cada padrão

### Strategy (Thiago José Camêlo Nunes)

No sistema: bloco `== Strategy — Modos de Atendimento ==`. Testes:

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/estrategia/EstrategiaAtendimentoTest.java
java -cp out br.edu.clinica.service.estrategia.EstrategiaAtendimentoTest
```

Saída esperada: `7 aprovado(s), 0 reprovado(s)`. Detalhes na
[pasta do Strategy](<entregas/Strategy - Thiago - analisa Memento/README.md>).

### Memento (Rodrigo Abreu)

No sistema: bloco `== Memento — Histórico / Desfazer ==`. Testes: (preencher).

### Observer (Waldemar Lins)

No sistema: bloco `== Observer — Eventos e Assinantes ==`. Testes: (preencher).

### Template Method (Rafael Alves)


**Responsável:** Rafael Alves

**Problema:** `RelatorioService` era apenas um esboço; cada novo tipo de relatório (consulta, prescrição…) precisaria repetir a sequência cabeçalho → corpo → rodapé.

**Solução:** `RelatorioTemplate` define o esqueleto em `gerar()` (final); `RelatorioConsulta` e `RelatorioPrescricao` implementam só o que varia.

**Arquivos criados:** `src/br/edu/clinica/service/relatorio/{RelatorioTemplate,RelatorioConsulta,RelatorioPrescricao}.java`, `test/br/edu/clinica/service/relatorio/RelatorioTemplateTest.java`, `scripts/testar-template-method.sh`
**Arquivos modificados:** `service/RelatorioService.java`, `controller/RelatorioController.java`

**Como executar e verificar** (JDK 17+; sem dependências externas):

    ./scripts/testar-template-method.sh

No Windows sem Git Bash:

    javac -encoding UTF-8 -d out -sourcepath src src\br\edu\clinica\main\ClinicaMain.java test\br\edu\clinica\service\relatorio\RelatorioTemplateTest.java
    java -cp out br.edu.clinica.service.relatorio.RelatorioTemplateTest
    java -cp out br.edu.clinica.main.ClinicaMain
