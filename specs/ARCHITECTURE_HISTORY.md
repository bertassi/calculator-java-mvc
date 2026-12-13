# História da arquitetura

Esta página conta como o projeto chegou à arquitetura atual: de onde ele veio, que problema isso trazia, o que foi corrigido e por que valeu modernizar. Para o padrão MVC em si, aplicado a este código, veja [MVC_PATTERN.md](MVC_PATTERN.md); para o estado presente da implementação, veja o [README](../README.md); para o plano que guiou a migração, veja a [proposta de arquitetura](ARCHITECTURE_PROPOSAL.md); para o que falta, veja [control/STATUS.md](../control/STATUS.md).

## Onde começou

O projeto nasceu como um exercício de Swing em NetBeans, com copyright de 2018 nos cabeçalhos do código. Esses cabeçalhos diziam "All Rights Reserved", o que contradizia a licença GPLv3 do projeto, e foram removidos em 13/12/2026. O commit inicial deste repositório (`874e2f5`, 26/11/2026) importou esse projeto como estava: build em Ant (`build.xml`, `nbproject/`), Java 10 como alvo de compilação, e uma única classe `CalculatorController` concentrando quase tudo — estado da calculadora, regra aritmética e manipulação direta dos componentes Swing (`JButton`, `JLabel`).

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

## O problema

O nome do pacote (`mvccalculator`) prometia MVC, mas o controller fazia o papel de três camadas ao mesmo tempo. Isso trazia três dores concretas, registradas no `TODO.md` herdado do projeto original e depois rastreadas como tarefas no `control/STATUS.md`:

- **Testar a regra de cálculo exigia abrir uma janela.** Sem uma camada de domínio isolada, não havia como escrever um teste automatizado para "quanto é `200 + 10%`" sem instanciar Swing.
- **O build dependia de ferramenta instalada globalmente e de artefatos versionados.** Ant e NetBeans exigiam configuração local (`nbproject/private/private.properties` chegou a guardar um caminho absoluto do Windows), e o projeto visava Java 10, já fora do ciclo de suporte longo.
- **Constantes soltas em vez de tipos.** `ButtonID` e `OperationID` eram classes de constantes `int`, sem a segurança de tipo de um enum; e havia `System.out.println` espalhado em fluxo normal, sobra de depuração.

## O que foi corrigido

Em 12/12/2026, foi decidido o alcance de uma rodada de modernização (registrada em `control/STATUS.md`, seção "Plano de modernização", no commit `511c373`) e a execução seguiu em passos, cada um validado por compilação e testes antes do próximo:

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

Essa ordem — Maven primeiro, lógica depois — foi uma escolha deliberada: ter o build novo funcionando antes de tocar na regra de negócio permitia validar cada passo compilando e rodando o `jar`, em vez de arriscar mudar tudo de uma vez.

O resultado é a separação que o nome do pacote sempre prometeu:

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

Depois disso, em 13/12/2026, a tela foi renomeada para `CalculatorWindow` e o controller passou a depender só do contrato `CalculatorView`. A estrutura atual está em [MVC_PATTERN.md](MVC_PATTERN.md).

`CalculatorEngine` passou a ser testável sem abrir nenhuma janela: a migração entregou 24 testes JUnit 5 em [CalculatorEngineTest.java](../src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java), que cobrem operações básicas, divisão por zero, troca de sinal, decimal, encadeamento de operações e o limite de dígitos do visor — rodando em milissegundos, sem interface gráfica.

## Por que modernizar valia a pena

- **Testar deixou de exigir interface gráfica.** A regra de negócio agora roda e é verificada em uma camada pura, isolada da tela.
- **O build deixou de depender de instalação local.** O Maven Wrapper (`./mvnw`) dispensa ter Maven ou NetBeans instalados; `./mvnw test` e `./mvnw exec:java` bastam.
- **Java 21 (LTS) substituiu o alvo Java 10**, já fora do ciclo de suporte longo quando a migração começou.
- **Nada essencial se perdeu no caminho.** A revisão final de branch (commit `cc755e9`, 12/12/2026) comparou o comportamento novo com o antigo e confirmou paridade, inclusive em comportamentos obscuros como a interação entre troca de sinal e operação pendente — documentada no Javadoc de `CalculatorEngine` como fidelidade proposital ao original, não limpeza.

## O que ficou de fora, de propósito

A migração não tentou resolver tudo de uma vez. Ficaram fora desta rodada, por decisão explícita, registradas como pendências reais em [control/STATUS.md](../control/STATUS.md):

- **Extrair uma interface de view enxuta**, para o controller não depender de `NewCalculatorGUI` concreto. Foi feito depois, em 13/12/2026, com o contrato `CalculatorView` (veja [MVC_PATTERN.md](MVC_PATTERN.md)).
- **Padronizar nomenclatura**: identificadores em português ou com grafia errada, como `acumulator` e `jLabelVisor`, continuaram como estavam, por fidelidade comportamental deliberada. Foram renomeados depois, em 13/12/2026, junto com a tela `NewCalculatorGUI`, que passou a se chamar `CalculatorWindow`.
- Um comportamento legado específico (ponto decimal duplicado depois de uma operação, que gera erro não tratado) foi confirmado como idêntico ao comportamento original, não uma regressão — e ficou registrado em vez de corrigido. Foi corrigido depois, em 13/12/2026, com testes que reproduzem o erro.

Essas pendências não são lacunas descobertas depois: são o resultado de uma escolha de escopo, para reduzir o risco da primeira migração.
