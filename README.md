# Calculator Java MVC

Calculadora desktop em Java Swing, com camadas de modelo, visão e controle, imagens locais para a interface e licença GPLv3.

Para acompanhamento do trabalho, consulte [control/STATUS.md](control/STATUS.md).

## O que você aprende com este código

Este projeto existe, em parte, como exercício do design pattern MVC — não só para usar o padrão, mas para mostrar, com um caso real, a diferença entre nomear algo segundo um padrão e de fato aplicá-lo. Leitura recomendada, nesta ordem:

1. [specs/DESIGN_PATTERNS.md](specs/DESIGN_PATTERNS.md) — panorama dos design patterns mais conhecidos (o catálogo do GoF, suas três famílias, outras referências) e onde o MVC se encaixa nesse mapa.
2. [specs/MVC_PATTERN.md](specs/MVC_PATTERN.md) — o padrão MVC detalhado com as classes reais deste projeto: o que é Model, View e Controller aqui, os três padrões do GoF que compõem o MVC (Observer, Composite, Strategy) e como aplicá-los — ou não — apareceu neste código, incluindo o período em que o projeto se chamava `mvccalculator` sem de fato separar as três camadas.
3. [specs/ARCHITECTURE_HISTORY.md](specs/ARCHITECTURE_HISTORY.md) — a história de como a migração de NetBeans/Ant para Maven aconteceu, por que era necessária e o que ficou de fora de propósito.

Outros pontos de interesse no código:

- **Como uma calculadora guarda estado entre um clique e outro.** `CalculatorEngine` mantém um acumulador, um registrador e a operação pendente para saber, por exemplo, que depois de `12 +` o próximo número digitado deve se somar ao 12 guardado, e não substituí-lo. É um exemplo pequeno de máquina de estados implementada à mão, sem framework, e agora testável sem abrir nenhuma janela.
- **Diferença entre exceção checked e unchecked na prática.** `DivideByZeroException` estende `ArithmeticException` (que é `RuntimeException`), por isso o código compila mesmo sem tratar o erro — mas "compilar" não quer dizer "estar correto": sem o `try/catch`, uma divisão por zero derrubava a lógica sem avisar o usuário. O projeto mostra o risco concreto de confiar só no compilador para saber se um erro foi tratado.

## Como executar, testar e contribuir

Guia completo em [docs/INSTALL.md](docs/INSTALL.md): pré-requisitos, passo a passo de execução e testes, solução de problemas comuns e como contribuir.

Resumo rápido (requer JDK 21 e ambiente gráfico, porque a interface usa Swing):

```bash
./mvnw exec:java   # executar
./mvnw test        # rodar os testes, sem abrir janela
```

## Estrutura

```text
calculator-java-mvc/
├── README.md
├── AGENTS.md
├── CLAUDE.md
├── LICENSE
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/wrapper/   # Maven Wrapper
├── control/                        # acompanhamento e histórico
├── docs/                           # instalação, execução e contribuição
├── specs/                          # proposta de arquitetura e documentos didáticos
└── src/
    ├── main/
    │   ├── java/br/com/bertassi/mvccalculator/
    │   │   ├── app/          # ponto de entrada (Calculator.java)
    │   │   ├── domain/       # máquina de estado e regra de cálculo, sem Swing
    │   │   ├── controller/   # coordenação entre domínio e view
    │   │   ├── view/         # contrato da tela (CalculatorView), sem Swing
    │   │   └── gui/          # telas Swing e carregamento de imagens
    │   └── resources/br/com/bertassi/mvccalculator/gui/resources/
    │       # imagens dos botões e telas
    └── test/java/br/com/bertassi/mvccalculator/
        ├── domain/       # testes JUnit 5 de CalculatorEngine
        └── controller/   # testes do controller com uma tela falsa
```

## Componentes

- [Calculator.java](src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java) é a única entrada da aplicação. Ele liga o domínio e o controlador à tela na thread do Swing e só então mostra a janela.
- [CalculatorEngine.java](src/main/java/br/com/bertassi/mvccalculator/domain/CalculatorEngine.java) é a camada de domínio: guarda o estado da calculadora e faz as operações aritméticas, sem depender de Swing.
- [CalculatorController.java](src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java) recebe os avisos de tecla da tela, delega cada um ao `CalculatorEngine` e devolve o resultado para a tela mostrar. Ele só conhece o contrato [CalculatorView.java](src/main/java/br/com/bertassi/mvccalculator/view/CalculatorView.java), sem nada de Swing.
- [CalculatorWindow.java](src/main/java/br/com/bertassi/mvccalculator/gui/CalculatorWindow.java) é a tela Swing. Ela implementa `CalculatorView`: liga cada botão ao aviso correspondente e mostra no visor o estado recebido.
- [CalculatorEngineTest.java](src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) cobre o domínio com JUnit 5: operações básicas, divisão por zero, troca de sinal, porcentagem, encadeamento de operações e limite de dígitos.
- [CalculatorControllerTest.java](src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java) testa o controller com uma tela falsa, sem abrir janela.
- [Proposta de arquitetura](specs/ARCHITECTURE_PROPOSAL.md) descreve o plano de modernização original (Maven + domínio independente de Swing).

## Licença

[GNU General Public License v3.0](LICENSE).
