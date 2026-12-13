# Proposta de arquitetura moderna

Analise feita em 2026-07-26. Esta é uma proposta de modernização; a implementação atual é NetBeans/Ant. O acompanhamento editável das tarefas está em [control/STATUS.md](../control/STATUS.md).

## Direção proposta

Migrar o projeto para Maven com Maven Wrapper, manter a UI Swing inicialmente e separar a regra de calculo em uma camada pura, sem dependencia de Swing. Essa abordagem moderniza build, testes e organizacao para VS Code/Codex sem exigir uma reescrita visual completa no primeiro passo.

JavaFX pode ser uma segunda fase se a meta for modernizar tambem a tecnologia da interface grafica. Para este projeto, a maior dor atual nao e Swing em si, mas a mistura entre UI, controller, estado, calculo, logs e build legado.

## Referencias consultadas

- Maven Standard Directory Layout: https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout
- Maven Wrapper: https://maven.apache.org/tools/wrapper/
- Java no VS Code: https://code.visualstudio.com/docs/languages/java
- JUnit 5 User Guide: https://junit.org/junit5/docs/current/user-guide/
- JavaFX com Maven/VS Code, opcional para fase futura: https://openjfx.io/openjfx-docs/

## Estrutura proposta

```text
calculator-java-mvc/
├── .mvn/
│   └── wrapper/
├── .vscode/
│   ├── launch.json
│   └── tasks.json
├── control/
│   ├── STATUS.md
│   └── historico.md
├── specs/
│   └── ARCHITECTURE_PROPOSAL.md
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── br/com/bertassi/mvccalculator/
│   │   │       ├── app/
│   │   │       │   └── CalculatorApplication.java
│   │   │       ├── controller/
│   │   │       │   └── CalculatorController.java
│   │   │       ├── domain/
│   │   │       │   ├── CalculatorEngine.java
│   │   │       │   ├── CalculatorState.java
│   │   │       │   ├── DisplayValue.java
│   │   │       │   └── Operation.java
│   │   │       └── view/
│   │   │           ├── CalculatorView.java
│   │   │           └── swing/
│   │   │               ├── SwingCalculatorView.java
│   │   │               ├── SwingButtonBinder.java
│   │   │               └── SwingResourceLoader.java
│   │   └── resources/
│   │       └── br/com/bertassi/mvccalculator/view/swing/
│   │           └── images/
│   └── test/
│       └── java/
│           └── br/com/bertassi/mvccalculator/
│               ├── domain/
│               │   └── CalculatorEngineTest.java
│               └── controller/
│                   └── CalculatorControllerTest.java
├── pom.xml
├── mvnw
├── mvnw.cmd
├── README.md
└── LICENSE
```

## Camadas

### `app`

Ponto de entrada da aplicacao.

Responsabilidades:

- configurar Look and Feel;
- criar `CalculatorEngine`;
- criar `SwingCalculatorView`;
- criar `CalculatorController`;
- exibir a janela na Event Dispatch Thread.

Regra: nenhuma logica de calculo aqui.

### `domain`

Nucleo da calculadora, sem Swing, sem arquivos, sem Maven, sem console.

Responsabilidades:

- representar o estado atual da calculadora;
- processar comandos como digito, ponto, operacao, igual, limpar, sinal e porcentagem;
- formatar o valor do visor de forma previsivel;
- tratar erros de dominio, como divisao por zero.

Classes sugeridas:

- `CalculatorEngine`: maquina de estado e regra de calculo.
- `CalculatorState`: estado imutavel ou controlado do display, operacao pendente, acumulador e entrada atual.
- `Operation`: enum para `ADD`, `SUBTRACT`, `MULTIPLY`, `DIVIDE`.
- `DisplayValue`: helper para parsing/formatacao, evitando `Double.parseDouble` espalhado.

Regra: esta camada deve ser testada com JUnit sem abrir a interface.

### `controller`

Camada fina entre view e dominio.

Responsabilidades:

- receber eventos da view;
- chamar metodos do `CalculatorEngine`;
- mandar a view renderizar o novo estado.

Regra: o controller nao deve conhecer `JButton`, `JLabel`, `JPanel` ou classes concretas Swing.

### `view`

Contrato de UI independente da implementacao.

Interface sugerida:

```java
public interface CalculatorView {
    void onDigit(IntConsumer handler);
    void onDecimalSeparator(Runnable handler);
    void onOperation(Consumer<Operation> handler);
    void onEquals(Runnable handler);
    void onClear(Runnable handler);
    void onChangeSignal(Runnable handler);
    void onPercentage(Runnable handler);
    void render(CalculatorState state);
}
```

### `view.swing`

Implementacao Swing atual, mas isolada.

Responsabilidades:

- montar componentes Swing;
- carregar imagens;
- vincular botoes a callbacks;
- renderizar display e expressao.

Regra: Swing fica confinado aqui. Se houver migracao futura para JavaFX, a camada `domain` e quase todo o `controller` continuam.

## Build moderno com Maven

`pom.xml` recomendado:

- `maven-compiler-plugin` com Java 21;
- `maven-surefire-plugin` recente para JUnit 5;
- `exec-maven-plugin` para rodar a aplicacao por Maven;
- `junit-jupiter` em escopo de teste;
- opcionalmente `maven-checkstyle-plugin` ou `spotless-maven-plugin` depois da migracao estabilizar.

Comandos esperados:

```bash
./mvnw test
./mvnw package
./mvnw exec:java
```

No Windows:

```bat
mvnw.cmd test
mvnw.cmd package
mvnw.cmd exec:java
```

## VS Code + Codex

Para o VS Code, a arquitetura deve favorecer comandos simples e padronizados:

- abrir a pasta do projeto diretamente;
- usar Maven Wrapper para nao depender de Maven instalado globalmente;
- ter `pom.xml` na raiz;
- ter testes em `src/test/java`;
- ter `.vscode/tasks.json` chamando `./mvnw test` e `./mvnw package`;
- ter `.vscode/launch.json` apontando para `br.com.bertassi.mvccalculator.app.CalculatorApplication`.

Isso tambem ajuda o Codex: a ferramenta consegue rodar testes, localizar pontos de entrada e alterar codigo com menos conhecimento implicito do NetBeans.

## O que deve sair

- `build/classes`, porque Maven gera artefatos em `target`.
- `nbproject/private`, porque e configuracao local.
- `src/br/.../test/TestCalculatorModel.java`, porque nao e teste automatizado real.
- `main` dentro de `NewCalculatorGUI`.
- constantes `int` em `ButtonID` e `OperationID`.
- logs extensivos com `System.out.println`.
- dependencia de `AbsoluteLayout.jar`, se a UI final nao precisar dela.

## O que pode ficar temporariamente

- Swing, para reduzir risco da primeira migracao.
- imagens atuais, movidas para `src/main/resources`.
- pacote base `br.com.bertassi.mvccalculator`, para evitar renomeacao ampla desnecessaria.
- arquivos NetBeans, apenas ate Maven compilar e executar com sucesso.

## Alternativa: migrar UI para JavaFX

> Descartada em 2026-12-13: o projeto continua em Swing e não haverá migração para JavaFX. A seção abaixo fica como registro da proposta original.

JavaFX e uma boa opcao se o objetivo incluir modernizar a interface, acessibilidade, CSS e empacotamento visual. O proprio OpenJFX documenta uso com Maven e VS Code.

Arquitetura nesse caso:

```text
domain/
controller/
view/
view/javafx/
```

Com dependencias:

- `org.openjfx:javafx-controls`;
- opcionalmente `org.openjfx:javafx-fxml`;
- `org.openjfx:javafx-maven-plugin`.

Minha recomendacao: nao fazer JavaFX na primeira etapa. Primeiro estabilizar regra, testes e Maven; depois trocar Swing por JavaFX com menos risco.

## Sequência a confirmar

A proposta original começava por Maven e reorganização das fontes antes de JUnit e extração do engine, e retirava Ant/NetBeans somente após validar o novo fluxo. O TODO original recomendava começar pela validação Ant, testes e correções antes de migrar para Maven. A ordem foi decidida em 2026-12-12: Maven primeiro (registro em `control/STATUS.md` no commit `511c373`); as tarefas são acompanhadas no STATUS.

Os critérios abaixo descrevem o alvo futuro, não uma verificação já concluída.

## Criterio de sucesso

O projeto estara moderno o suficiente quando uma pessoa conseguir clonar, abrir no VS Code e executar:

```bash
./mvnw test
./mvnw exec:java
```

sem instalar NetBeans, sem configurar Ant e sem depender de classes compiladas versionadas.

## Critérios complementares do TODO original

- Uma classe principal única, iniciando a interface na EDT.
- Controller sem acesso direto a `JButton`, `JLabel` ou `JPanel`.
- Nenhuma classe compilada versionada em `build/classes`.
- README descrevendo build, teste, execução e arquitetura correspondentes à implementação.

Na estrutura Maven proposta, `src/test/java` segue o layout convencional da ferramenta; documentar essa exceção de organização quando a migração for implementada.
