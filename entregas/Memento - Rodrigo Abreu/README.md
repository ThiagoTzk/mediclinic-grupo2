# Memento: Rodrigo Abreu

Padrão implementado: **Memento**. Segundo padrão analisado: **Strategy** (Thiago José Camêlo Nunes).

O código está integrado ao sistema, em `src/` e `test/` na raiz do repositório. Esta pasta
explica o que foi feito e como verificar.

## O problema

O prontuário precisava desfazer alterações sem misturar o histórico com o estado atual.
Guardar apenas uma `String` no serviço criaria uma pilha de dados sem representar claramente
o estado e sem separar as responsabilidades do padrão.

## A solução

O padrão foi dividido em três papéis:

- `Prontuario` é o Originator: mantém o texto atual e cria/restaura snapshots.
- `ProntuarioSnapshot` é o Memento: guarda de forma imutável o estado registrado.
- `HistoricoProntuario` é o Caretaker: mantém uma pilha de snapshots.
- `ProntuarioService` coordena os três papéis e mantém a API usada pelo controller.

Antes de cada alteração, o serviço salva o snapshot do estado atual. Ao desfazer, remove o
snapshot mais recente e restaura o texto nele registrado.

```java
public void escrever(String texto) {
    historico.salvar(prontuario.criarSnapshot());
    prontuario.escrever(texto);
}

public void desfazer() {
    ProntuarioSnapshot snapshot = historico.desfazer();
    prontuario.restaurar(snapshot);
}
```

## Arquivos

| Arquivo | Papel no padrão | Situação |
|---|---|---|
| [Prontuario.java](../../src/br/edu/clinica/service/memento/Prontuario.java) | Originator: mantém o estado e cria/restaura snapshots | criado |
| [ProntuarioSnapshot.java](../../src/br/edu/clinica/service/memento/ProntuarioSnapshot.java) | Memento/Snapshot: representa o estado registrado | criado |
| [HistoricoProntuario.java](../../src/br/edu/clinica/service/memento/HistoricoProntuario.java) | Caretaker: mantém os snapshots em uma pilha | criado |
| [ProntuarioService.java](../../src/br/edu/clinica/service/ProntuarioService.java) | Coordena Originator e Caretaker | modificado |
| [AtendimentoController.java](../../src/br/edu/clinica/controller/AtendimentoController.java) | Cliente que escreve no prontuário e solicita o desfazer | modificado |
| [MementoProntuarioTest.java](../../test/br/edu/clinica/service/memento/MementoProntuarioTest.java) | Testes automatizados | criado |

## Como verificar

Na raiz do repositório, com JDK 17 ou mais novo.

**Ver funcionando no sistema:**

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No bloco `== Memento — Histórico / Desfazer ==` o sistema escreve duas entradas e desfaz a
última alteração:

```text
[Memento] Prontuário agora: Entrada 1: sinais vitais estáveis
[Memento] Prontuário agora: Entrada 2: prescrição adicionada
[Memento] (undo) Restaurado: Entrada 1: sinais vitais estáveis
```

**Testes automatizados** (sem JUnit; rodam só com o JDK):

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/memento/MementoProntuarioTest.java
java -cp out br.edu.clinica.service.memento.MementoProntuarioTest
```

Saída esperada: `7 aprovado(s), 0 reprovado(s)`. Os testes cobrem o estado inicial vazio,
as alterações, desfazer único e sucessivo, o Caretaker, a rejeição de texto nulo e a
preservação do estado no snapshot. Se algum falhar, o programa mostra `[FALHA]` e termina
com código 1.

## Análise do padrão Strategy

O padrão Strategy permite selecionar entre algoritmos de atendimento sem espalhar
`if`/`switch` pelo sistema. Foi implementado por Thiago José Camêlo Nunes na modalidade de
atendimento da clínica.

### Problema resolvido

Antes da separação em estratégias, o controller precisaria saber qual método chamar para
atendimento presencial, telemedicina ou emergência. Adicionar uma nova modalidade exigiria
modificar o contexto e provavelmente aumentar as decisões espalhadas pelo sistema.

Além disso, regras diferentes ficariam acopladas a uma única classe de serviço. Isso dificulta
a manutenção, porque uma mudança em uma modalidade poderia afetar as outras.

### Interface e estratégias concretas

[EstrategiaAtendimento.java](../../src/br/edu/clinica/service/estrategia/EstrategiaAtendimento.java)
é a interface comum às modalidades. Ela declara `getModalidade()` e `atender(Paciente)`.

- [AtendimentoPresencial.java](../../src/br/edu/clinica/service/estrategia/AtendimentoPresencial.java)
  realiza check-in, espera na sala e consulta no consultório.
- [AtendimentoTelemedicina.java](../../src/br/edu/clinica/service/estrategia/AtendimentoTelemedicina.java)
  envia o link, verifica o vídeo e realiza atendimento por chamada.
- [AtendimentoEmergencia.java](../../src/br/edu/clinica/service/estrategia/AtendimentoEmergencia.java)
  faz classificação de risco e encaminha diretamente para a emergência.

### Contexto e cliente

[EstrategiaAtendimentoService.java](../../src/br/edu/clinica/service/EstrategiaAtendimentoService.java)
é o contexto. Ele guarda a estratégia atual, valida que não seja nula e delega o método
`atender`. A estratégia pode ser trocada em tempo de execução:

```java
servico.definirEstrategia(new AtendimentoPresencial());
servico.atender(paciente);

servico.definirEstrategia(new AtendimentoEmergencia());
servico.atender(paciente);
```

O método `atendimentoComEstrategia` do
[AtendimentoController.java](../../src/br/edu/clinica/controller/AtendimentoController.java)
é o cliente. Ele escolhe presencial, telemedicina e emergência, mas não conhece os passos
internos de cada modalidade.

### Avaliação

A implementação está aberta a extensões: uma nova classe pode implementar
`EstrategiaAtendimento` e ser passada ao mesmo contexto sem alterar o contexto original.
Isso ilustra o princípio aberto/fechado e permite testar as etapas separadamente.

Como possível desvantagem, o cliente precisa conhecer e instanciar cada estratégia concreta,
e o sistema não possui uma regra automática para escolher a modalidade. Mesmo assim, essa
responsabilidade é apropriada para o exemplo.

### Relação entre Memento e Strategy

Os padrões resolvem problemas diferentes. Strategy escolhe qual algoritmo executar agora e
permite trocar esse algoritmo em tempo de execução. Memento registra estados anteriores e
permite restaurá-los posteriormente.

No MediClinic, Strategy está relacionado às modalidades de atendimento e Memento está
relacionado ao histórico de alterações do prontuário. Os serviços mantêm suas
responsabilidades encapsuladas: o Contexto delega o algoritmo, o Originator possui o estado,
o Caretaker preserva os snapshots e os controllers usam os resultados sem conhecer os
detalhes internos.

## Relatório

Relatório técnico individual, com a Parte 2 (Memento) e a Parte 3 (análise do Strategy de
Thiago José Camêlo Nunes): [Relatorio_AV3_Memento_Rodrigo.pdf](Relatorio_AV3_Memento_Rodrigo.pdf).
