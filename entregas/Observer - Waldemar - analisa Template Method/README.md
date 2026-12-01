# Observer: Waldemar Lins

Padrão implementado: **Observer**. Segundo padrão analisado: **Template Method** (Rafael Alves).

O código está integrado ao sistema, em `src/` e `test/` na raiz do repositório. Esta pasta
explica o que foi feito e como verificar.

## O problema

Quando o estado de uma consulta muda (AGENDADA, EM_ATENDIMENTO, CONCLUIDA, CANCELADA), três
setores precisam saber: a Enfermagem (paciente entrou em atendimento), a Farmácia (consulta
concluída, prescrição pode ser aviada) e a Recepção (consulta cancelada, horário liberado).

O código anterior não tinha isso. `EstadoConsultaService` mudava o estado e não avisava
ninguém, e `NotificacaoService` guardava `Runnable` sem dados do evento, com mensagens fixas
impressas pelo controller.

## A solução

`NotificacaoService` virou o Subject. Ele guarda uma lista de `ObservadorConsulta` e avisa
todos quando recebe um `EventoConsulta` (consulta, estado anterior e estado novo).
`EstadoConsultaService` publica o evento só quando o estado realmente muda. Cada setor é uma
classe que implementa `ObservadorConsulta` e decide sozinho quais estados lhe interessam.

```java
// Subject: notifica todos os assinantes, sem conhecer cada um
public void notificarMudanca(EventoConsulta evento){
    System.out.println("[Service] Notificando: " + evento.estadoAnterior() + " -> " + evento.estadoNovo());
    for (ObservadorConsulta obs : List.copyOf(observadores)) {
        obs.atualizar(evento);
    }
}

// Disparo: só notifica quando o estado mudou de fato
private void notificarSeMudou(Consulta c, String anterior){
    if (!anterior.equals(c.getEstado())) {
        notificacaoService.notificarMudanca(new EventoConsulta(c, anterior, c.getEstado()));
    }
}
```

## Arquivos

| Arquivo | Papel no padrão | Situação |
|---|---|---|
| [ObservadorConsulta.java](../../src/br/edu/clinica/observer/ObservadorConsulta.java) | Interface do Observer | criado |
| [EventoConsulta.java](../../src/br/edu/clinica/observer/EventoConsulta.java) | Dados entregues aos observadores (record) | criado |
| [EnfermagemObservador.java](../../src/br/edu/clinica/observer/EnfermagemObservador.java) | Observador concreto (reage a EM_ATENDIMENTO) | criado |
| [FarmaciaObservador.java](../../src/br/edu/clinica/observer/FarmaciaObservador.java) | Observador concreto (reage a CONCLUIDA) | criado |
| [RecepcaoObservador.java](../../src/br/edu/clinica/observer/RecepcaoObservador.java) | Observador concreto (reage a CANCELADA) | criado |
| [NotificacaoService.java](../../src/br/edu/clinica/service/NotificacaoService.java) | Subject | modificado |
| [EstadoConsultaService.java](../../src/br/edu/clinica/service/EstadoConsultaService.java) | Publica a mudança de estado | modificado |
| [NotificacaoController.java](../../src/br/edu/clinica/controller/NotificacaoController.java) | Cliente (só o método `dispararNotificacoes`) | modificado |
| [ObservadorConsultaTest.java](../../test/br/edu/clinica/observer/ObservadorConsultaTest.java) | Testes automatizados | criado |

## Como verificar

Na raiz do repositório, com JDK 17 ou mais novo.

**Ver funcionando no sistema:**

```bash
javac -encoding UTF-8 -d out -sourcepath src src/br/edu/clinica/main/ClinicaMain.java
java -cp out br.edu.clinica.main.ClinicaMain
```

No bloco `== Observer — Eventos e Assinantes ==`, uma consulta passa por dois estados e outra é
cancelada. Cada mudança notifica os setores interessados:

```
[Service] Estado => EM_ATENDIMENTO
[Service] Notificando: AGENDADA -> EM_ATENDIMENTO
[Observer] Enfermagem avisada: Fábio em atendimento
[Service] Estado => CONCLUIDA
[Service] Notificando: EM_ATENDIMENTO -> CONCLUIDA
[Observer] Farmácia avisada: preparar prescrição de Fábio
[Service] Estado => CANCELADA
[Service] Notificando: AGENDADA -> CANCELADA
[Observer] Recepção avisada: horário de Gabriela liberado
```

**Testes automatizados:**

```bash
javac -encoding UTF-8 -d out -sourcepath src test/br/edu/clinica/observer/ObservadorConsultaTest.java
java -cp out br.edu.clinica.observer.ObservadorConsultaTest
```

Saída esperada: `OK: 4 testes do Observer passaram`. Os testes cobrem: notificação ao mudar de
estado, ausência de notificação quando o estado não muda, remoção de observador e observador que
se remove durante a notificação.

## Análise do Template Method (Rafael Alves)

**Propósito e problema.** O Template Method define o esqueleto de um algoritmo em uma classe
base e deixa às subclasses só os passos que variam. No MediClinic, os relatórios de consultas e
de prescrições seguem a mesma sequência (cabeçalho, corpo e rodapé). Sem o padrão, cada tipo de
relatório repetiria essa sequência, e uma mudança no formato geral exigiria alterar todos eles.

**Componentes centrais** (em `src/br/edu/clinica/service/template_method/`):

- `RelatorioTemplate`: a classe abstrata. O método `gerar()` é `final`, então nenhuma subclasse
  altera a ordem dos passos. `titulo()` e `linhasCorpo()` são abstratos e obrigatórios.
  `cabecalho()`, `corpo()` e `rodape()` têm implementação padrão e podem ser sobrescritos.
  `incluirRodape()` é um hook booleano.
- `RelatorioConsulta`: define o título e transforma cada consulta em linha do corpo.
- `RelatorioPrescricao`: além dos passos obrigatórios, sobrescreve `rodape()` e reaproveita o
  rodapé padrão com `super.rodape()`, acrescentando um aviso.

**Quando o padrão não seria adequado.** Se um relatório precisasse de um fluxo diferente, por
exemplo, calcular totais antes de montar o corpo, consultar outra fonte de dados no meio do
processo ou gerar um layout que não segue cabeçalho, corpo e rodapé, a herança obrigaria esse
relatório a encaixar-se em uma sequência que não é dele. Nesses casos, seria melhor compor o
relatório com estratégias ou funções separadas. Com um único tipo de relatório, o padrão também
traria mais estrutura do que benefício.
