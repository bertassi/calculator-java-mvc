# O padrão MVC, aplicado a este código

Este projeto existe para praticar o padrão Model-View-Controller (MVC). Esta página explica o padrão com as classes reais do repositório e mostra também onde o projeto, apesar do nome, passou muito tempo sem aplicá-lo. Para ver onde o MVC se encaixa entre os outros padrões de projeto, o ponto de partida é [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md).

## Por que separar Model, View e Controller

Em programas com tela, três assuntos costumam se misturar. O MVC dá a cada um seu lugar:

- **Model:** os dados e as regras. Na calculadora, os números guardados e as contas. Não sabe que existem botões ou janelas.
- **View:** a tela. Mostra o que recebe e avisa quando alguém clica. Não sabe fazer conta.
- **Controller:** o meio de campo. Recebe o aviso da tela, pede ao Model o que fazer e manda a tela mostrar o resultado.

Com essa separação, as contas podem ser testadas sem abrir janela, a tela pode ser trocada (de Swing para JavaFX, por exemplo) sem mexer nas contas, e um erro de cálculo não fica escondido no meio do código que desenha botões.

## Os três papéis, neste projeto

```mermaid
flowchart TD
    subgraph model["Model"]
        ENGINE["CalculatorEngine.java<br/>estado (acumulador, operação pendente)<br/>+ regra aritmética"]
    end

    subgraph controller["Controller"]
        CTRL["CalculatorController.java<br/>recebe o clique, chama o Model,<br/>manda a View renderizar o resultado"]
    end

    subgraph view["View"]
        CONTRACT["CalculatorView.java<br/>contrato sem Swing:<br/>avisa cada tecla, mostra um estado"]
        GUI["CalculatorWindow.java<br/>implementa o contrato em Swing:<br/>botões, visor, nenhuma lógica de cálculo"]
        CONTRACT --- GUI
    end

    GUI -- "onOperation: avisa ADD" --> CTRL
    CTRL -- "engine.operation(ADD)" --> ENGINE
    ENGINE -- "retorna o novo CalculatorState" --> CTRL
    CTRL -- "view.render(state)" --> GUI
```

Um exemplo concreto: o clique no botão `+`.

1. Ao ser criado, o `CalculatorController` pede à tela para ser avisado sempre que uma operação for apertada.
2. O clique no `+` faz a `CalculatorWindow` avisar `Operation.ADD`.
3. O Controller chama `engine.operation(Operation.ADD)` no `CalculatorEngine`.
4. O `CalculatorEngine` devolve um `CalculatorState`, com o texto que o visor deve mostrar.
5. O Controller entrega esse estado à tela com `view.render(state)`.

O código está em [CalculatorController.java](../src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java).

O Controller não conhece a janela Swing, só o contrato [CalculatorView.java](../src/main/java/br/com/bertassi/mvccalculator/view/CalculatorView.java), que não menciona Swing. Quem sabe qual `JButton` corresponde a cada aviso é a `CalculatorWindow`. Por isso o Controller pode ser testado com uma tela falsa, sem abrir janela, em [CalculatorControllerTest.java](../src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java).

## Os três padrões por trás do MVC

O livro que catalogou os padrões de projeto (o do "GoF", apresentado em [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md)) descreve o MVC como a soma de três padrões menores. Nem todos aparecem aqui do jeito que o livro conta:

- **Observer.** No MVC clássico, o Model avisa sozinho todas as telas interessadas quando muda, sem saber quem elas são. **Este projeto não faz isso, de propósito.** Aqui o `CalculatorEngine` não avisa ninguém: o Controller chama o Model, recebe o estado novo como resposta e entrega para a tela. Para quem usa, dá no mesmo, porque o visor muda a cada clique. A escolha é pela simplicidade. Com uma tela só, o Controller já tem tudo em mãos, e um sistema de avisos seria código a mais sem ganho nenhum. O Observer passa a compensar quando várias telas precisam reagir à mesma mudança, e montar esse cenário é o [primeiro desafio](CHALLENGES.md#1-avisos-automáticos-do-model). Curiosamente, a ideia aparece no sentido contrário: o Controller se inscreve nos avisos da tela (`onDigit`, `onOperation` e os demais), e a tela avisa a cada tecla sem saber quem está ouvindo.
- **Composite.** A tela é feita de peças encaixadas umas nas outras: painéis que contêm botões, rótulos e outros painéis, todos tratados do mesmo jeito pelo Swing. Isso aparece em [CalculatorWindow.java](../src/main/java/br/com/bertassi/mvccalculator/gui/CalculatorWindow.java), mas quem implementa o padrão é o próprio Swing, não este projeto.
- **Strategy.** No livro, a tela entrega a reação aos cliques a um Controller que pode ser trocado por outro. Aqui, o que pode ser trocado é a tela: o Controller só conhece o contrato `CalculatorView`, então qualquer tela que o cumpra serve. Os testes do Controller usam uma tela falsa no lugar da janela, o que mostra a troca funcionando. Trocar o Controller também seria possível, mas o projeto nunca precisou de um segundo.

## O erro didático: o nome prometia, o código não cumpria

O pacote se chama `mvccalculator` desde o início. Mas, até a migração de 12/12/2026, a `CalculatorController` fazia tudo sozinha: guardava os números da conta, fazia os cálculos e mexia direto nos botões e no visor. Não havia Model; as contas moravam dentro do Controller.

```mermaid
flowchart TD
    subgraph antes["Antes (nome MVC, sem separação real)"]
        direction TB
        CTRL1["CalculatorController.java"]
        EST["estado da calculadora"]
        REGRA["regra aritmética"]
        SWING["acesso direto a JButton/JLabel"]
        CTRL1 --> EST
        CTRL1 --> REGRA
        CTRL1 --> SWING
    end
```

Fica a lição: **dar a uma classe ou pacote o nome de um padrão não aplica o padrão.** O que aplica é separar as responsabilidades. A migração contada em [ARCHITECTURE_HISTORY.md](ARCHITECTURE_HISTORY.md) tirou as contas do Controller e as colocou no `CalculatorEngine`, que não sabe nada de Swing. O Controller ficou só com a tarefa de traduzir cliques em chamadas. Em 13/12/2026 veio o último passo: o Controller deixou de conhecer a janela e passou a conhecer só o contrato `CalculatorView`.

## Como conferir a separação

- **As contas são testadas sem janela:** os [testes do `CalculatorEngine`](../src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) rodam sem abrir tela nenhuma.
- **O Controller também:** [CalculatorControllerTest.java](../src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java) usa uma tela falsa que cumpre o contrato `CalculatorView`.
- **Nenhum Swing fora da tela:** `grep -rE "javax.swing|java.awt" src/main/java/br/com/bertassi/mvccalculator/domain src/main/java/br/com/bertassi/mvccalculator/controller src/main/java/br/com/bertassi/mvccalculator/view` não encontra nada. O Swing fica só em `gui/`.
- **O Controller não guarda números:** a `CalculatorController` não tem nenhum campo com estado de conta. Cada aviso da tela vira uma chamada ao `CalculatorEngine`, e o resultado volta para a tela.
