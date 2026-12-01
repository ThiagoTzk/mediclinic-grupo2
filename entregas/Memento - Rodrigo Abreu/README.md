# Memento: Rodrigo Abreu

Padrão implementado: **Memento**. Segundo padrão analisado: **Strategy** (Thiago José Camêlo Nunes).

O código está integrado ao sistema, em `src/` e `test/` na raiz do repositório.

## O problema

O prontuário precisava desfazer alterações sem misturar o histórico com o estado atual.
Guardar apenas `String` no serviço fazia o histórico virar uma pilha de dados sem uma
representação clara do estado e sem distinguir as responsabilidades do padrão.

## A solução

O padrão foi dividido em três papéis:

- `Prontuario` é o Originator: mantém o texto atual e cria/restaura snapshots.
- `ProntuarioSnapshot` é o Memento: guarda de forma imutável o estado registrado.
- `HistoricoProntuario` é o Caretaker: mantém uma pilha de snapshots.
- `ProntuarioService` coordena os três papéis e mantém a API usada pelo controller.

Antes de cada alteração, o serviço salva o snapshot do estado atual. Ao desfazer, ele
remove o snapshot mais recente e restaura o texto nele registrado.

## Arquivos

| Arquivo | Papel no padrão | Situação |
|---|---|---|
| `src/br/edu/clinica/service/memento/Prontuario.java` | Originator | criado |
| `src/br/edu/clinica/service/memento/ProntuarioSnapshot.java` | Memento/Snapshot | criado |
| `src/br/edu/clinica/service/memento/HistoricoProntuario.java` | Caretaker | criado |
| `src/br/edu/clinica/service/ProntuarioService.java` | Coordenação do padrão | modificado |
| `src/br/edu/clinica/controller/AtendimentoController.java` | Uso do desfazer no sistema | modificado |
| `test/br/edu/clinica/service/memento/MementoProntuarioTest.java` | Testes automatizados | criado |

## Relatório

### 1. Implementação do padrão Memento

A implementação representa o estado da versão atual do prontuário e permite restaurar
valores anteriores sem que o `AtendimentoController` manipule diretamente a pilha de
estados.

#### Originator: `Prontuario`

`Prontuario` é o objeto que possui o estado do qual interessa manter um histórico. Seu
estado atual é a `String textoAtual`. Antes de alterar esse estado, o objeto cria um
`ProntuarioSnapshot` por meio de `criarSnapshot()`:

```java
public ProntuarioSnapshot criarSnapshot() {
    return new ProntuarioSnapshot(textoAtual);
}
```

Quando recebe um snapshot, o método `restaurar` copia o texto salvo de volta para o
estado atual. O objeto também valida o texto recebido para evitar `null`.

#### Memento: `ProntuarioSnapshot`

`ProntuarioSnapshot` representa uma fotografia de estado. A variável `texto` é `final`,
a classe é `final` e não oferece método para alterar o valor registrado. Assim, o histórico
preserva estados antigos sem permitir que o próprio snapshot seja modificado pelo fluxo
normal da aplicação:

```java
public final class ProntuarioSnapshot {
    private final String texto;

    public ProntuarioSnapshot(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}
```

#### Caretaker: `HistoricoProntuario`

`HistoricoProntuario` mantém os snapshots em um `ArrayDeque`. Ele somente guarda e
remove estados; não conhece o conteúdo nem as regras internas do prontuário:

```java
private final Deque<ProntuarioSnapshot> snapshots = new ArrayDeque<>();

public void salvar(ProntuarioSnapshot snapshot) {
    snapshots.push(snapshot);
}

public ProntuarioSnapshot desfazer() {
    return snapshots.pop();
}
```

O uso de uma pilha faz o último estado salvo ser o primeiro desfeito, isto é, desfazer
em ordem inversa às alterações realizadas.

#### Coordenação: `ProntuarioService`

O serviço combina o Originator e o Caretaker sem deixar que o controller saiba como
salvar ou restaurar snapshots.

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

Antes da escrita é criado o snapshot do estado anterior. Portanto, após as escritas
`Entrada 1` e `Entrada 2`, a pilha permite restaurar `Entrada 1` e depois restaurar o
estado vazio.

### 2. Uso no sistema

O método `historicoProntuario` do `AtendimentoController` demonstra o padrão:

```java
prontuarioService.escrever("Entrada 1: sinais vitais estáveis");
prontuarioService.escrever("Entrada 2: prescrição adicionada");
prontuarioService.desfazer();
```

A saída esperada no bloco `== Memento — Histórico / Desfazer ==` é:

```text
[Memento] Prontuário agora: Entrada 1: sinais vitais estáveis
[Memento] Prontuário agora: Entrada 2: prescrição adicionada
[Memento] (undo) Restaurado: Entrada 1: sinais vitais estáveis
```

### 3. Cobertura dos testes

Os sete testes de `MementoProntuarioTest` cobrem:

1. Estado inicial vazio.
2. Atualização do texto pelo Originator.
3. Restauração do estado anterior por uma única ação de desfazer.
4. Desfazer sucessivo em várias alterações.
5. Funcionamento básico do Caretaker e quantidade de snapshots.
6. Rejeição de texto nulo.
7. Preservação do estado no snapshot após o Originator ser alterado.

Isso verifica não apenas a saída apresentada no console, mas a ordem da pilha e o
encapsulamento do estado entre as classes.

## Como verificar

Na raiz do repositório, com JDK 17 ou mais novo.

### Sistema completo

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No bloco `== Memento — Histórico / Desfazer ==` são escritas duas entradas e a última
alteração é desfeita, restaurando a primeira entrada.

### Testes

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/memento/MementoProntuarioTest.java
java -cp out br.edu.clinica.service.memento.MementoProntuarioTest
```

Saída esperada: `7 aprovado(s), 0 reprovado(s)`.

### 4. Análise do padrão Strategy

O padrão Strategy é responsável por selecionar entre algoritmos de atendimento sem
colocar vários `if` ou `switch` no sistema. Foi implementado por Thiago José Camêlo
Nunes na modalidade de atendimento da clínica.

#### Problema resolvido

Antes da separação em estratégias, o controller precisaria saber qual método chamar para
presencial, telemedicina ou emergência. Adicionar uma nova modalidade exigiria modificar
o código do contexto e provavelmente aumentar as decisões espalhadas pelo sistema.

Além disso, regras diferentes ficariam acopladas a uma única classe de serviço. Isso
dificulta a manutenção, porque uma mudança em uma modalidade poderia afetar as outras.

#### Interface Strategy

[EstrategiaAtendimento.java](../../src/br/edu/clinica/service/estrategia/EstrategiaAtendimento.java)
é a interface comum às modalidades. Ela declara `getModalidade()` e `atender(Paciente)`:

```java
List<String> etapas = estrategia.atender(paciente);
```

O contexto não precisa conhecer detalhes de cada algoritmo. Ele apenas conhece a
interface e delega o atendimento.

#### Estratégias concretas

As três implementações concretas produzem sequências diferentes:

- [AtendimentoPresencial.java](../../src/br/edu/clinica/service/estrategia/AtendimentoPresencial.java)
  realiza check-in, espera na sala e consulta no consultório.
- [AtendimentoTelemedicina.java](../../src/br/edu/clinica/service/estrategia/AtendimentoTelemedicina.java)
  envia o link, verifica o vídeo e realiza atendimento por chamada.
- [AtendimentoEmergencia.java](../../src/br/edu/clinica/service/estrategia/AtendimentoEmergencia.java)
  faz classificação de risco e encaminha diretamente para a emergência.

Cada uma devolve uma `List<String>` com as etapas. Essa escolha facilita testes separados
e evita que a execução seja observada apenas por mensagens escritas no console.

#### Contexto Strategy

[EstrategiaAtendimentoService.java](../../src/br/edu/clinica/service/EstrategiaAtendimentoService.java)
é o contexto. Ele guarda a estratégia atual, valida que não seja nula e delega o método
`atender`:

```java
servico.definirEstrategia(new AtendimentoPresencial());
servico.atender(paciente);

servico.definirEstrategia(new AtendimentoEmergencia());
servico.atender(paciente);
```

Neste mesmo objeto de serviço, a escolha pode mudar em tempo de execução. O método
também lança uma `IllegalStateException` clara caso nenhuma estratégia tenha sido
definida.

#### Cliente

O método `atendimentoComEstrategia` do
[AtendimentoController.java](../../src/br/edu/clinica/controller/AtendimentoController.java)
é o cliente do padrão. Ele cria o paciente e escolhe presencial, telemedicina e emergência
na ordem desejada. O controller não contém os passos internos de cada modalidade.

#### Uso no sistema

Ao executar o sistema completo, o bloco `== Strategy — Modos de Atendimento ==` mostra o
mesmo paciente sendo atendido pelas três modalidades:

```text
[Strategy] Presencial | Paciente: Igor
[Strategy] Telemedicina | Paciente: Igor
[Strategy] Emergência | Paciente: Igor
```

Cada modalidade possui etapas próprias. Nenhuma delas precisa alterar a classe
`EstrategiaAtendimentoService`.

### 5. Como verificar o Strategy

Na raiz do repositório:

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/service/estrategia/EstrategiaAtendimentoTest.java
java -cp out br.edu.clinica.service.estrategia.EstrategiaAtendimentoTest
```

Saída esperada: `7 aprovado(s), 0 reprovado(s)`.

Os testes verificam as três estratégias, a troca em tempo de execução, uma estratégia nova
criada diretamente no teste, ausência de estratégia definida e a privacidade do CPF.

### 6. Avaliação do padrão Strategy

A implementação está bem organizada e aberta a extensões. Uma nova modalidade pode
implementar `EstrategiaAtendimento` e ser passada ao mesmo contexto, sem alterar o
contexto original. Isso ilustra o princípio aberto/fechado: o código aceita novos
comportamentos sem precisar ser modificado.

Como vantagem adicional, o teste consegue verificar as etapas por meio da lista retornada
em vez de depender apenas da saída em tela. Também não expõe o CPF do paciente, exibindo
somente o nome.

Como possível desvantagem, o cliente precisa conhecer e instanciar cada estratégia
concreta, e o sistema não possui uma regra automática para escolher a modalidade. Mesmo
assim, essa responsabilidade é apropriada para o contexto do exemplo.

### 7. Relação entre os padrões implementados

Memento e Strategy resolvem problemas diferentes. Strategy escolhe qual algoritmo executar
agora e permite trocar esse algoritmo em tempo de execução. Memento registra estados
anteriores e permite restaurá-los posteriormente.

No MediClinic, o Strategy está relacionado às modalidades de atendimento, enquanto o
Memento está relacionado ao histórico de alterações do prontuário. O Service de cada
padrão mantém encapsuladas as suas responsabilidades:

- o Contexto do Strategy delega o algoritmo;
- o Originator do Memento possui o estado;
- o Caretaker do Memento preserva snapshots sem interpretar o estado;
- os controllers usam os resultados sem conhecer os detalhes internos.

Os padrões podem ser usados juntos em um sistema maior. Por exemplo, uma modalidade
poderia ser aplicada a um atendimento e o estado anterior do prontuário poderia ser
salvo antes de uma alteração, mas no MediClinic eles permanecem separados e integrados
ao mesmo fluxo principal.
