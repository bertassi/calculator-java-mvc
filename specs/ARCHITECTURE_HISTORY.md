# História da arquitetura

Esta página conta como o projeto chegou ao formato atual: como ele era, o que atrapalhava, o que mudou e por que valeu a pena. O padrão MVC aplicado a este código está em [MVC_PATTERN.md](MVC_PATTERN.md), e o plano que guiou a migração, na [proposta de arquitetura](ARCHITECTURE_PROPOSAL.md).

## Como era

O projeto nasceu em 2018 como um exercício de Swing feito no NetBeans. Em 26/11/2026, chegou a este repositório do jeito que estava: compilado com Ant (`build.xml`, `nbproject/`), voltado para o Java 10 e com quase tudo dentro de uma única classe, a `CalculatorController`. Ela guardava os números da conta, fazia os cálculos e ainda mexia direto nos botões e no visor da tela.

```mermaid
flowchart TD
    subgraph original["Estrutura original (NetBeans/Ant)"]
        direction TB
        NB["nbproject/<br/>configuração e scripts do NetBeans"]
        ANT["build.xml<br/>build Ant"]
        LIB["lib/<br/>AbsoluteLayout.jar e libs do NetBeans"]
        CTRL["CalculatorController.java"]
        EST["estado<br/>(acumulador, registrador, operação pendente)"]
        REGRA["regra aritmética<br/>(+, -, *, /, %, trocar sinal)"]
        SWING["acesso direto a JButton/JLabel da tela"]
        NEW["NewCalculatorGUI.java<br/>tela Swing, com próprio main()"]
        OLD["OldCalculatorGUI.java<br/>tela antiga, mantida, com próprio main()"]
        ABOUT["AboutGUI.java"]

        NB --> CTRL
        ANT --> CTRL
        LIB --> CTRL
        CTRL --> EST
        CTRL --> REGRA
        CTRL --> SWING
        CTRL --> NEW
        CTRL --> OLD
        CTRL --> ABOUT
    end
```

## O que atrapalhava

O pacote se chamava `mvccalculator`, mas não havia MVC nenhum: uma classe fazia o trabalho das três camadas. Na prática, isso causava três problemas:

- **Para testar uma conta, era preciso abrir a janela.** Não havia como escrever um teste automático para "quanto é `200 + 10 %`" sem criar a tela inteira.
- **Compilar dependia da máquina.** Ant e NetBeans precisavam estar configurados em cada computador (um arquivo chegou a guardar um caminho do Windows), e o Java 10 já não recebia atualizações.
- **Números soltos no lugar de tipos.** As operações eram identificadas por constantes `int`, e não por um `enum`. Nada impedia passar um número qualquer por engano. Também havia `System.out.println` esquecidos de depurações antigas.

## O que mudou

Em 12/12/2026, foi decidido modernizar o projeto em seis passos. Cada passo só começava depois de o anterior compilar e passar nos testes:

```mermaid
flowchart TD
    P1["1. Esqueleto Maven<br/>(pom.xml, Maven Wrapper, Java 21 como alvo)"]
    P2["2. Mover fontes e recursos para o layout padrão do Maven<br/>(src/main/java, src/main/resources)<br/>sem mudar comportamento"]
    P3["3. Extrair domain/CalculatorEngine<br/>com testes JUnit 5<br/>cobrindo os cenários do TODO original"]
    P4["4. Adaptar o controller<br/>para depender do domínio,<br/>não mais do estado bruto"]
    P5["5. Limpar ButtonID/OperationID → enum Operation,<br/>remover logs de depuração"]
    P6["6. Remover Ant/NetBeans e artefatos gerados;<br/>atualizar o README"]

    P1 --> P2 --> P3 --> P4 --> P5 --> P6
```

O Maven veio primeiro de propósito. Com o build novo funcionando, cada mudança na lógica podia ser conferida na hora, compilando e rodando, em vez de mexer em tudo de uma vez e torcer para dar certo.

Ao fim dos seis passos, cada camada tinha seu lugar:

```mermaid
flowchart TD
    subgraph domain["Model — domain/"]
        direction TB
        ENGINE["CalculatorEngine.java<br/>estado + regra aritmética, sem Swing"]
        STATE["CalculatorState.java"]
        OP["Operation.java<br/>enum ADD/SUBTRACT/MULTIPLY/DIVIDE"]
        EXC["DivideByZeroException.java"]
    end

    subgraph controller["Controller — controller/"]
        CTRL["CalculatorController.java<br/>traduz cliques em chamadas ao domínio<br/>e repassa o estado para a view"]
    end

    subgraph gui["View — gui/"]
        direction TB
        NEW["NewCalculatorGUI.java<br/>tela Swing"]
        ABOUT["AboutGUI.java"]
    end

    CTRL --> ENGINE
    CTRL --> STATE
    CTRL --> OP
    CTRL --> EXC
    gui --> CTRL
```

O `CalculatorEngine` passou a ser testado sem abrir janela nenhuma. A migração deixou 24 testes em [CalculatorEngineTest.java](../src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java), cobrindo as quatro operações, divisão por zero, troca de sinal, ponto decimal, contas encadeadas e o limite de dígitos do visor. Todos rodam em milissegundos.

No dia seguinte, 13/12/2026, a tela passou a se chamar `CalculatorWindow` e o controller deixou de conhecê-la diretamente: hoje ele só conhece o contrato `CalculatorView`. O desenho atual está em [MVC_PATTERN.md](MVC_PATTERN.md).

## Por que valeu a pena

- **Testar não exige mais tela.** As contas são conferidas numa camada que não sabe que existe janela.
- **Compilar não depende mais da máquina.** O Maven Wrapper (`./mvnw`) baixa o que precisa; `./mvnw test` e `./mvnw exec:java` bastam.
- **Java 21 no lugar do Java 10.** É uma versão com suporte de longo prazo.
- **A calculadora continuou fazendo as mesmas contas.** A revisão final comparou o comportamento novo com o antigo, até em casos estranhos, como trocar o sinal no meio de uma operação. Essas esquisitices foram mantidas de propósito e estão explicadas no Javadoc do `CalculatorEngine`.

## O que ficou para depois

A migração não tentou resolver tudo de uma vez, para reduzir o risco. Três coisas ficaram para uma segunda rodada, feita em 13/12/2026:

- **Um contrato para a tela**, para o controller não depender da classe Swing. Virou o `CalculatorView` (detalhes em [MVC_PATTERN.md](MVC_PATTERN.md)).
- **Nomes em português ou com erro de grafia**, como `acumulator` e `jLabelVisor`. Foram trocados por `accumulator` e `jLabelDisplay`.
- **Um defeito antigo no ponto decimal**: apertar o ponto logo depois de uma operação gerava um erro. A migração confirmou que o defeito já existia antes e só depois o corrigiu, com testes que reproduzem o problema.
