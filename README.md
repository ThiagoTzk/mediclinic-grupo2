# projeto-padroes-comportamentais

MediClinic: pseudo-sistema de clínica usado na AV3 de Padrões de Projeto para
aplicar padrões comportamentais do GoF.

## Grupo 2

| Integrante | Padrão implementado | Padrão analisado |
|---|---|---|
| Thiago José Camêlo Nunes | Strategy | Template Method |
| Waldemar Lins | Observer | (preencher) |
| Rafael Alves | Template Method | (preencher) |
| Rodrigo Abreu | Memento | (preencher) |

Padrões sorteados para o grupo: Memento, Observer, Strategy e Template Method.

## Requisitos

- JDK 17 ou mais novo (o projeto usa `var` e `List.of`).
- Nenhuma biblioteca externa.

Os comandos abaixo são executados na raiz do repositório e funcionam igual no
Windows, no macOS e no Linux.

## Executar o sistema inteiro

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No IntelliJ: abrir a pasta do projeto e executar `ClinicaMain`.

## Strategy (Thiago José Camêlo Nunes)

**Problema:** o `EstrategiaAtendimentoService` tinha um método fixo por modalidade de
atendimento (`atenderPresencial`, `atenderTelemedicina`, `atenderEmergencia`). Quem
usava o serviço precisava saber qual método chamar, e uma modalidade nova obrigava a
mexer no serviço e em todo lugar que o chamava.

**Solução:** cada modalidade virou uma estratégia que implementa a mesma interface. O
serviço passou a ser o contexto: guarda uma estratégia e delega o atendimento a ela, e
a estratégia pode ser trocada em tempo de execução.

| Arquivo | Papel no padrão | Situação |
|---|---|---|
| `src/br/edu/clinica/service/estrategia/EstrategiaAtendimento.java` | Interface da estratégia | criado |
| `src/br/edu/clinica/service/estrategia/AtendimentoPresencial.java` | Estratégia concreta | criado |
| `src/br/edu/clinica/service/estrategia/AtendimentoTelemedicina.java` | Estratégia concreta | criado |
| `src/br/edu/clinica/service/estrategia/AtendimentoEmergencia.java` | Estratégia concreta | criado |
| `src/br/edu/clinica/service/EstrategiaAtendimentoService.java` | Contexto | modificado |
| `src/br/edu/clinica/controller/AtendimentoController.java` | Cliente (escolhe a estratégia) | modificado (só `atendimentoComEstrategia`) |
| `test/br/edu/clinica/service/estrategia/EstrategiaAtendimentoTest.java` | Testes automatizados | criado |

**Ver funcionando:** executar o sistema (seção acima) e olhar o bloco
`== Strategy — Modos de Atendimento ==`. O mesmo paciente é atendido três vezes pelo
mesmo serviço, e cada vez a estratégia trocada muda as etapas.

**Testes automatizados** (sem JUnit; rodam só com o JDK):

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/estrategia/EstrategiaAtendimentoTest.java
java -cp out br.edu.clinica.service.estrategia.EstrategiaAtendimentoTest
```

Saída esperada: `7 aprovado(s), 0 reprovado(s)`. Se algum teste falhar, o programa
mostra `[FALHA]` com o motivo e termina com código de saída 1.

## Memento (Rodrigo Abreu)

**Responsável:** Rodrigo Abreu

Arquivos, como executar e como verificar.

## Observer (Waldemar Lins)

**Responsável:** Waldemar Lins

Arquivos, como executar e como verificar.

## Template Method (Rafael Alves)

**Responsável:** Rafael Alves

Arquivos, como executar e como verificar.
