# O padrão MVC, aplicado a este código

Este projeto existe como exercício do padrão Model-View-Controller (MVC). O panorama de onde o MVC se encaixa entre os design patterns mais conhecidos está em [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md). Esta página detalha o padrão em si e mostra, com classes reais deste repositório, onde cada papel vive — e onde o projeto, apesar do nome, não aplicou o padrão por um bom tempo.

## Por que separar Model, View e Controller

A motivação do MVC é isolar três preocupações que tendem a se misturar em código de interface:

- **Model** — o estado e a regra de negócio. Não sabe nada sobre botões, janelas ou cliques.
- **View** — a apresentação. Não sabe calcular nada; só mostra o que o Model diz e informa que houve uma interação.
- **Controller** — a ponte. Recebe o evento da View, decide o que fazer com o Model, e manda a View se atualizar.

Essa separação paga dividendos concretos: o Model pode ser testado sem abrir uma janela, a View pode ser trocada (Swing por JavaFX, por exemplo) sem tocar na regra de negócio, e um bug de cálculo não se esconde atrás de código de desenho de tela.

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

Em código, uma tecla digitada percorre exatamente esse caminho. Ao ser criado, o `CalculatorController` (Controller) se inscreve nos avisos da View para ser chamado quando uma operação for apertada. O botão `+` da `CalculatorWindow` (View) então avisa `Operation.ADD`. O Controller chama `engine.operation(Operation.ADD)` no `CalculatorEngine` (Model), recebe de volta um `CalculatorState` com o novo texto do visor e o entrega à View com `view.render(state)`. Código em [CalculatorController.java](../src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java).

O Controller conhece só o contrato [CalculatorView.java](../src/main/java/br/com/bertassi/mvccalculator/view/CalculatorView.java), que não menciona Swing. É a `CalculatorWindow` que sabe quais `JButton` correspondem a cada aviso. Por isso o Controller pode ser testado com uma tela falsa, sem abrir janela, em [CalculatorControllerTest.java](../src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java).

## Os três padrões do GoF por trás do MVC

Como [DESIGN_PATTERNS.md](DESIGN_PATTERNS.md) descreve, o GoF enxerga o MVC como combinação de três padrões do catálogo. Vale olhar cada um à luz deste projeto especificamente — porque nem todos aparecem aqui da forma "livro-texto":

- **Observer.** Na formulação clássica, o Model notifica automaticamente as Views interessadas quando seu estado muda, sem conhecê-las diretamente (um `Subject` com `attach`/`notify`). **Neste projeto isso não está implementado.** O `CalculatorEngine` não notifica nada; é o `CalculatorController` quem pergunta o resultado de cada chamada e empurra o texto manualmente para a View (`render`, acima). O efeito observado por quem usa a calculadora é parecido — o visor atualiza sozinho a cada clique —, mas o mecanismo é invocação direta e síncrona do Controller sobre a View, não um Model que avisa seus observadores. Introduzir um Observer de verdade aqui seria fazer o `CalculatorEngine` expor um jeito de registrar ouvintes e chamá-los quando o estado muda, para que a View (ou qualquer outra interessada) reaja sem depender do Controller buscar e empurrar o valor a cada clique. Curiosamente, a ideia do Observer aparece no sentido oposto: o Controller se inscreve nos avisos da View (`onDigit`, `onOperation` etc.) e a View o notifica a cada tecla, sem saber quem está ouvindo.
- **Composite.** A View é composta por componentes Swing aninhados — painéis que contêm botões, rótulos e outros painéis, todos tratados de forma uniforme pela API do Swing (`Container`/`Component`). Isso aparece em [CalculatorWindow.java](../src/main/java/br/com/bertassi/mvccalculator/gui/CalculatorWindow.java), mas é uma composição herdada do próprio framework Swing (que já é Composite por dentro), não algo que este projeto implementou por conta própria.
- **Strategy.** A ideia é a View delegar a resposta à interação do usuário a um Controller intercambiável — trocar o Controller muda o comportamento sem tocar na View. Aqui, quem é intercambiável de fato é o outro lado: o `CalculatorController` depende só do contrato `CalculatorView`, então qualquer tela que o implemente serve. Os testes do Controller usam uma tela falsa no lugar da `CalculatorWindow`, o que mostra a troca funcionando na prática. A troca do próprio Controller continua possível em tese, mas o projeto nunca precisou de um segundo Controller.

## O erro didático: o nome prometia, o código não entregava

O pacote se chama `mvccalculator` desde o primeiro commit deste repositório (`874e2f5`, 26/11/2026) — mas, até a migração de 12/12/2026, o `CalculatorController` concentrava as três responsabilidades ao mesmo tempo: guardava o estado da calculadora (acumulador, registrador, operação pendente), continha a regra aritmética e manipulava diretamente os componentes Swing (`JButton`, `JLabel`). Não havia Model separado — a "máquina de estados" vivia dentro do Controller.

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

Esse é o exemplo prático de uma lição recorrente em design patterns: **nomear uma classe ou um pacote segundo um padrão não aplica o padrão.** Só a separação de responsabilidades aplica. A migração descrita em [ARCHITECTURE_HISTORY.md](ARCHITECTURE_HISTORY.md) extraiu o `CalculatorEngine` (Model puro, sem Swing) e reduziu o `CalculatorController` a tradutor de eventos — só então o MVC passou a existir de fato, não só no nome do pacote. O último passo veio em 13/12/2026: o Controller deixou de conhecer a tela Swing concreta e passou a depender só do contrato `CalculatorView`.

## Como verificar a separação por conta própria

- Testabilidade: o `CalculatorEngine` tem [testes JUnit 5](../src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) que rodam sem abrir nenhuma janela — prova de que a regra de negócio não depende de Swing.
- O Controller também é testado sem janela: [CalculatorControllerTest.java](../src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java) usa uma tela falsa que implementa `CalculatorView`.
- Busca de dependência: `grep -rE "javax.swing|java.awt" src/main/java/br/com/bertassi/mvccalculator/domain src/main/java/br/com/bertassi/mvccalculator/controller src/main/java/br/com/bertassi/mvccalculator/view` não deve retornar nada. O Swing fica confinado em `gui/`.
- Papel do Controller: `CalculatorController` não guarda nenhum campo de estado de cálculo. Cada aviso da View vira uma chamada ao `CalculatorEngine`, e o resultado volta para a View.
