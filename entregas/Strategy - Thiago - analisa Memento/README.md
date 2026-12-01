# Strategy: Thiago José Camêlo Nunes

Padrão implementado: **Strategy**. Segundo padrão analisado: **Memento** (Rodrigo Abreu).

O código está integrado ao sistema, em `src/` e `test/` na raiz do repositório. Esta pasta
explica o que foi feito e como verificar.

## O problema

O `EstrategiaAtendimentoService` original tinha um método fixo para cada modalidade de
atendimento: `atenderPresencial`, `atenderTelemedicina` e `atenderEmergencia`. O controller
precisava saber qual método chamar. Para escolher a modalidade conforme a situação do
paciente, seria preciso um `if`/`switch` em todo lugar que atende, e uma modalidade nova
(por exemplo, domiciliar) obrigaria a mexer no serviço e em todos os lugares que o chamam.

## A solução

Cada modalidade virou uma classe que implementa a mesma interface (a estratégia). O serviço
passou a ser o contexto: guarda a estratégia atual e repassa o atendimento para ela, sem
saber qual modalidade está rodando. O controller escolhe a estratégia e pode trocá-la em
tempo de execução.

```java
// Contexto: só conhece a interface
List<String> etapas = estrategia.atender(paciente);

// Cliente: mesmo serviço, estratégia trocada conforme a situação
estrategiaService.definirEstrategia(new AtendimentoPresencial());
estrategiaService.atender(p);
estrategiaService.definirEstrategia(new AtendimentoEmergencia());
estrategiaService.atender(p);
```

## Arquivos

| Arquivo | Papel no padrão | Situação |
|---|---|---|
| [EstrategiaAtendimento.java](../../src/br/edu/clinica/service/estrategia/EstrategiaAtendimento.java) | Interface da estratégia | criado |
| [AtendimentoPresencial.java](../../src/br/edu/clinica/service/estrategia/AtendimentoPresencial.java) | Estratégia concreta | criado |
| [AtendimentoTelemedicina.java](../../src/br/edu/clinica/service/estrategia/AtendimentoTelemedicina.java) | Estratégia concreta | criado |
| [AtendimentoEmergencia.java](../../src/br/edu/clinica/service/estrategia/AtendimentoEmergencia.java) | Estratégia concreta (pula a fila) | criado |
| [EstrategiaAtendimentoService.java](../../src/br/edu/clinica/service/EstrategiaAtendimentoService.java) | Contexto | modificado |
| [AtendimentoController.java](../../src/br/edu/clinica/controller/AtendimentoController.java) | Cliente (só o método `atendimentoComEstrategia`) | modificado |
| [EstrategiaAtendimentoTest.java](../../test/br/edu/clinica/service/estrategia/EstrategiaAtendimentoTest.java) | Testes automatizados | criado |

## Como verificar

Na raiz do repositório, com JDK 17 ou mais novo.

**Ver funcionando no sistema:**

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No bloco `== Strategy — Modos de Atendimento ==` o mesmo paciente é atendido três vezes pelo
mesmo serviço, e cada estratégia mostra etapas diferentes:

```
[Strategy] Presencial | Paciente: Igor
  1. Check-in de Igor na recepção
  2. Aguarda chamada na sala de espera
  3. Consulta realizada no consultório
[Strategy] Telemedicina | Paciente: Igor
  1. Link da sala virtual enviado a Igor
  2. Conexão de áudio e vídeo verificada
  3. Consulta realizada por videochamada
[Strategy] Emergência | Paciente: Igor
  1. Classificação de risco de Igor
  2. Direto para a sala de emergência, sem fila
  3. Atendimento imediato pela equipe de plantão
```

**Testes automatizados** (sem JUnit; rodam só com o JDK):

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/estrategia/EstrategiaAtendimentoTest.java
java -cp out br.edu.clinica.service.estrategia.EstrategiaAtendimentoTest
```

Saída esperada: `7 aprovado(s), 0 reprovado(s)`. Os testes cobrem cada estratégia, a troca em
tempo de execução, uma modalidade nova criada só no teste (domiciliar) funcionando sem
alterar o contexto, o erro quando não há estratégia definida, e que o CPF do paciente nunca
aparece na saída. Se algum falhar, o programa mostra `[FALHA]` e termina com código 1.

## Relatório

Relatório técnico individual, com a Parte 2 (Strategy) e a Parte 3 (análise do Memento de
Rodrigo Abreu): [Relatorio_AV3_Strategy_Thiago.pdf](Relatorio_AV3_Strategy_Thiago.pdf).
