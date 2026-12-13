# Calculator Java MVC

Calculadora desktop em Java Swing, com camadas de modelo, visão e controle, imagens locais para a interface e licença GPLv3.

O andamento do trabalho fica em [control/STATUS.md](control/STATUS.md).

## O que este código ensina

Este projeto serve para praticar o padrão MVC e mostra, com um caso real, que dar a um código o nome de um padrão é diferente de aplicá-lo. A leitura sugerida segue esta ordem:

1. [specs/DESIGN_PATTERNS.md](specs/DESIGN_PATTERNS.md) — os padrões de projeto mais conhecidos, com exemplos, e onde o MVC entra nessa lista.
2. [specs/MVC_PATTERN.md](specs/MVC_PATTERN.md) — o MVC explicado com as classes deste projeto: quem é Model, quem é View, quem é Controller, os três padrões que formam o MVC e a época em que o projeto se chamava `mvccalculator` sem separar nada.
3. [specs/ARCHITECTURE_HISTORY.md](specs/ARCHITECTURE_HISTORY.md) — como o projeto saiu do NetBeans e do Ant para o Maven, por que isso foi preciso e o que ficou para depois.
4. [specs/CHALLENGES.md](specs/CHALLENGES.md) — oito desafios para praticar em cima deste código, como trocar a tela por JavaFX ou fazer o Model avisar as telas sozinho, cada um com o motivo e os passos.

Outros pontos de interesse no código:

- **Como a calculadora lembra o que veio antes.** Depois de `12 +`, ela precisa saber que o próximo número vai ser somado ao 12, e não ocupar o lugar dele. O `CalculatorEngine` guarda para isso o número anterior, o número em digitação e a operação pendente. É uma pequena máquina de estados escrita à mão, sem biblioteca, e testada sem abrir janela.
- **Por que compilar não garante que o erro foi tratado.** `DivideByZeroException` herda de `RuntimeException`, um tipo de exceção que o Java não obriga a tratar. O código antigo compilava sem tratar a divisão por zero, e a calculadora quebrava sem avisar ninguém. Hoje o erro é tratado e o visor mostra `Error`.

## Como executar, testar e contribuir

O guia completo de execução está em [docs/INSTALL.md](docs/INSTALL.md): pré-requisitos, execução, testes e solução de problemas. Para contribuir, o guia é o [CONTRIBUTING.md](CONTRIBUTING.md).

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
├── CONTRIBUTING.md
├── LICENSE
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/wrapper/   # Maven Wrapper
├── control/                        # acompanhamento e histórico
├── docs/                           # instalação e execução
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

- [Calculator.java](src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java) é o ponto de partida do programa. Monta o Model, a tela e o Controller, liga os três e só então mostra a janela.
- [CalculatorEngine.java](src/main/java/br/com/bertassi/mvccalculator/domain/CalculatorEngine.java) é o Model: guarda os números da conta e faz os cálculos, sem saber nada de Swing.
- [CalculatorController.java](src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java) recebe cada clique da tela, pede a conta ao `CalculatorEngine` e devolve o resultado para a tela mostrar. Ele só conhece o contrato [CalculatorView.java](src/main/java/br/com/bertassi/mvccalculator/view/CalculatorView.java), sem nada de Swing.
- [CalculatorWindow.java](src/main/java/br/com/bertassi/mvccalculator/gui/CalculatorWindow.java) é a tela Swing. Cumpre o contrato `CalculatorView`: cada botão dispara o aviso certo, e o visor mostra o que chega do Controller.
- [CalculatorEngineTest.java](src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) testa as contas com JUnit 5: as quatro operações, divisão por zero, troca de sinal, porcentagem, contas encadeadas e limite de dígitos.
- [CalculatorControllerTest.java](src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java) testa o controller com uma tela falsa, sem abrir janela.
- [Proposta de arquitetura](specs/ARCHITECTURE_PROPOSAL.md) guarda o plano original da modernização (Maven e contas separadas do Swing).

## Licença

[GNU General Public License v3.0](LICENSE).
