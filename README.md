# Calculator Java MVC

Calculadora desktop em Java Swing, com camadas de modelo, visão e controle, imagens locais para a interface e licença GPLv3.

Para acompanhamento do trabalho, consulte [control/STATUS.md](control/STATUS.md).

## O que você aprende com este código

- **MVC aplicado a uma interface desktop real.** [domain/CalculatorEngine](src/main/java/br/com/bertassi/mvccalculator/domain/CalculatorEngine.java) só faz contas e guarda estado, sem conhecer Swing; [NewCalculatorGUI](src/main/java/br/com/bertassi/mvccalculator/gui/NewCalculatorGUI.java) só desenha a tela e não calcula nada; [CalculatorController](src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java) é a camada fina que liga os dois lados, traduzindo cliques em chamadas ao domínio. Dá para ver a separação de responsabilidades funcionando, não só descrita em teoria.
- **Como uma calculadora guarda estado entre um clique e outro.** `CalculatorEngine` mantém um acumulador, um registrador e a operação pendente para saber, por exemplo, que depois de `12 +` o próximo número digitado deve se somar ao 12 guardado, e não substituí-lo. É um exemplo pequeno de máquina de estados implementada à mão, sem framework, e agora testável sem abrir nenhuma janela.
- **Diferença entre exceção checked e unchecked na prática.** `DivideByZeroException` estende `ArithmeticException` (que é `RuntimeException`), por isso o código compila mesmo sem tratar o erro — mas "compilar" não quer dizer "estar correto": sem o `try/catch`, uma divisão por zero derrubava a lógica sem avisar o usuário. O projeto mostra o risco concreto de confiar só no compilador para saber se um erro foi tratado.
- **Migração de build sem reescrever a regra de negócio.** O projeto começou em NetBeans/Ant (Java 10) e foi migrado para Maven (Java 21) em etapas: primeiro o empacotador, depois a extração do domínio, depois a limpeza do controller — compilando e rodando a cada passo. [A proposta de modernização](specs/ARCHITECTURE_PROPOSAL.md) descreve o plano original; [control/STATUS.md](control/STATUS.md) registra o que foi feito e o que ficou pendente.

## Como executar

Você precisa de um JDK 21 e de um ambiente gráfico, porque a interface usa Swing. O projeto usa o Maven Wrapper, então não é preciso instalar Maven: use `./mvnw` (Linux/macOS/Git Bash) ou `mvnw.cmd` (Windows).

Na raiz do repositório, para rodar direto pelo Maven:

```bash
./mvnw exec:java
```

Ou para gerar e rodar o jar standalone:

```bash
./mvnw clean package
java -jar target/calculator-java-mvc-1.0-SNAPSHOT.jar
```

A classe principal é `br.com.bertassi.mvccalculator.app.Calculator`.

Ao abrir a janela, clique nos botões como numa calculadora comum. Por exemplo, digite 12, clique em `+`, digite 30 e clique em `=`. O visor mostra 42.

## Verificação

Para rodar os testes JUnit 5 da camada de domínio (`domain.CalculatorEngine`, sem abrir nenhuma janela):

```bash
./mvnw test
```

Para limpar e rodar os testes do zero:

```bash
./mvnw clean test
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
├── specs/                          # proposta de arquitetura
└── src/
    ├── main/
    │   ├── java/br/com/bertassi/mvccalculator/
    │   │   ├── app/          # ponto de entrada (Calculator.java)
    │   │   ├── domain/       # máquina de estado e regra de cálculo, sem Swing
    │   │   ├── controller/   # coordenação entre domínio e view
    │   │   └── gui/          # telas Swing, formulários e ícones
    │   └── resources/br/com/bertassi/mvccalculator/gui/resources/
    │       # imagens dos botões e telas
    └── test/
        └── java/br/com/bertassi/mvccalculator/domain/
            # testes JUnit 5 de CalculatorEngine
```

## Componentes

- [Calculator.java](src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java) é a entrada da aplicação. Ele liga o domínio e o controlador à tela nova.
- [CalculatorEngine.java](src/main/java/br/com/bertassi/mvccalculator/domain/CalculatorEngine.java) é a camada de domínio: guarda o estado da calculadora e faz as operações aritméticas, sem depender de Swing.
- [CalculatorController.java](src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java) trata os eventos dos botões, delega cada um ao `CalculatorEngine` e atualiza o visor com o resultado.
- [NewCalculatorGUI.java](src/main/java/br/com/bertassi/mvccalculator/gui/NewCalculatorGUI.java) é a interface principal.
- [OldCalculatorGUI.java](src/main/java/br/com/bertassi/mvccalculator/gui/OldCalculatorGUI.java) é a interface antiga, mantida como legado. Ela tem o próprio `main`, que só abre a janela, sem domínio nem controlador.
- [CalculatorEngineTest.java](src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) cobre o domínio com JUnit 5: operações básicas, divisão por zero, troca de sinal, porcentagem, encadeamento de operações e limite de dígitos.
- [Proposta de arquitetura](specs/ARCHITECTURE_PROPOSAL.md) descreve o plano de modernização original (Maven + domínio independente de Swing).

## Licença

[GNU General Public License v3.0](LICENSE).
