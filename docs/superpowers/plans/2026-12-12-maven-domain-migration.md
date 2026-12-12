# Migração para Maven e extração do domínio — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Substituir Ant/NetBeans por Maven, subir o alvo de Java 10 para Java 21, e extrair a regra de cálculo da calculadora para uma classe `domain` sem Swing, testável com JUnit 5 — mantendo a interface Swing existente intacta e funcionando ao final de cada tarefa.

**Architecture:** O projeto atual mistura estado, cálculo e UI dentro de `CalculatorController`, que chama `CalculatorModel` (puro) mas também conhece `NewCalculatorGUI` (Swing) diretamente. A migração em duas frentes independentes: (1) trocar o empacotador/build (Ant/NetBeans → Maven) sem tocar em lógica, movendo arquivos para o layout padrão Maven; (2) extrair um `domain.CalculatorEngine` que absorve tudo que hoje está em `CalculatorModel` mais a máquina de estados hoje espalhada em `CalculatorController`, deixando o controller como camada fina de coordenação entre a view Swing e o `domain`. A view (`NewCalculatorGUI`, gerada pelo NetBeans Form Editor) não é tocada nesta rodada.

**Tech Stack:** Java 21, Maven 3.9+ com Maven Wrapper, JUnit 5 (Jupiter), Swing (mantido), `maven-compiler-plugin`, `exec-maven-plugin`.

**Spec:** [control/STATUS.md](../../../control/STATUS.md), seção "Plano de modernização (decidido em 2026-12-12)"; [specs/ARCHITECTURE_PROPOSAL.md](../../../specs/ARCHITECTURE_PROPOSAL.md)

## Global Constraints

- Java 21 como `maven.compiler.release`.
- Pacote base `br.com.bertassi.mvccalculator` mantido (decisão da proposta: evitar renomeação ampla desnecessária).
- Swing mantido nesta rodada; `NewCalculatorGUI`, `OldCalculatorGUI` e `AboutGUI` não são reescritos, só movidos de pasta.
- `domain` não pode importar nenhuma classe de `javax.swing.*` ou `java.awt.*`.
- Caminhos de recursos de imagem (`getClass().getResource("/br/com/bertassi/mvccalculator/gui/resources/...")`) permanecem idênticos; só a raiz onde esses arquivos ficam no disco muda, de `src/.../gui/resources/` para `src/main/resources/br/.../gui/resources/`.
- `AbsoluteLayout.jar` não entra no `pom.xml` (T-013: não é referenciado em nenhum `.java`; confirmado por busca no código-fonte).
- A cada tarefa, o projeto compila e o `jar` roda (`mvnw package` + `mvnw exec:java` ou execução manual do jar), antes do commit.
- Nomes de domínio: `domain.CalculatorEngine`, `domain.CalculatorState`, `domain.Operation` (não os nomes antigos do TODO).

## Review Focus

- Divisão por zero através do `domain.CalculatorEngine`: deve continuar resultando em estado de erro visível ("Error" no visor), não em exceção não tratada subindo até a UI — é o comportamento que T-002 já corrigiu no controller antigo; a extração não pode reintroduzir essa falha.
- Sequência `número → operação → EQUAL → operação → EQUAL` (encadeamento de operações): o `CalculatorController` de hoje guarda `acumulator`, `register`, `lastOperation` para isso; o `CalculatorEngine` precisa preservar exatamente esse comportamento, não só os quatro operadores isolados.
- Entrada de dígitos após um resultado (`append` voltando a `false` depois de `EQUAL`): se o próximo dígito digitado substitui o visor em vez de concatenar, é porque esse estado não foi migrado corretamente.
- Porcentagem (`PERCENTAGE`) e troca de sinal (`CHANGESIGNAL`) quando o acumulador é exatamente zero: o código atual pula o cálculo (`if (this.acumulator != 0)`); se o engine novo remover essa guarda, o comportamento visível muda.
- Imagens dos botões não aparecerem na janela Swing depois da migração (ícone ausente/exception silenciosa de `getResource` retornando `null`): só se descobre rodando a UI de verdade, não só compilando — por isso toda tarefa que move recursos tem passo de execução visual, não só de compilação.

---

## File Structure

```text
calculator-java-mvc/
├── pom.xml                                   [novo]
├── mvnw, mvnw.cmd, .mvn/wrapper/              [novo]
├── build.xml, manifest.mf, nbproject/         [removidos na Tarefa 6]
├── lib/                                       [removido na Tarefa 6]
├── src/
│   ├── main/
│   │   ├── java/br/com/bertassi/mvccalculator/
│   │   │   ├── app/
│   │   │   │   └── Calculator.java            [movido da Tarefa 2]
│   │   │   ├── domain/
│   │   │   │   ├── CalculatorEngine.java      [novo na Tarefa 3]
│   │   │   │   ├── CalculatorState.java       [novo na Tarefa 3]
│   │   │   │   ├── Operation.java             [novo na Tarefa 3]
│   │   │   │   └── DivideByZeroException.java [movido da Tarefa 3]
│   │   │   ├── controller/
│   │   │   │   └── CalculatorController.java  [reescrito na Tarefa 4]
│   │   │   └── gui/
│   │   │       ├── NewCalculatorGUI.java       [movido, intocado]
│   │   │       ├── OldCalculatorGUI.java       [movido, intocado]
│   │   │       ├── AboutGUI.java               [movido, intocado]
│   │   │       └── interfaces/CalculatorInterface.java [movido, intocado]
│   │   └── resources/br/com/bertassi/mvccalculator/gui/resources/
│   │       └── (69 imagens, movidas na Tarefa 2)
│   └── test/
│       └── java/br/com/bertassi/mvccalculator/domain/
│           └── CalculatorEngineTest.java       [novo na Tarefa 3]
```

`ButtonID.java` e `OperationID.java` (classes de constantes `int`) saem do projeto na Tarefa 3: seus papéis são absorvidos por `domain.Operation` (enum) e por `String` literais de tecla no lado da view/controller, que já são a interface pública que a GUI gerada usa (`dataset`-like via `ActionEvent`/método chamado). `TestCalculatorModel.java` (exemplos comentados) é removido na Tarefa 3, substituído pelo teste JUnit real.

---

### Task 1: Projeto Maven mínimo rodando a GUI atual, sem mover nada ainda

**Files:**
- Create: `pom.xml`
- Create: `.mvn/wrapper/maven-wrapper.properties`, `mvnw`, `mvnw.cmd` (via `mvn wrapper:wrapper`)
- Create: `src/main/java/` (vazio por ora — só para a estrutura existir)

**Interfaces:**
- Produces: comando `./mvnw -q compile` funcionando sobre uma árvore `src/main/java` vazia (prova que o `pom.xml` e o wrapper estão corretos antes de mover 11 arquivos de uma vez).

- [ ] **Passo 1: Criar `pom.xml` na raiz** com `groupId=br.com.bertassi`, `artifactId=calculator-java-mvc`, `maven.compiler.release=21`, dependência `org.junit.jupiter:junit-jupiter:5.11.0` em `test` scope, `maven-surefire-plugin` recente, `exec-maven-plugin` com `mainClass=br.com.bertassi.mvccalculator.app.Calculator`.
- [ ] **Passo 2: Gerar o Maven Wrapper**

Run: `mvn -N wrapper:wrapper -Dmaven=3.9.9` (requer Maven instalado uma única vez para gerar o wrapper; depois disso o projeto não depende mais de Maven global)
Expected: cria `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`

- [ ] **Passo 3: Verificar que o wrapper funciona numa árvore vazia**

Run: `mkdir -p src/main/java && ./mvnw -q compile`
Expected: build Maven `SUCCESS` sem fontes para compilar

- [ ] **Passo 4: Commit**

```bash
git add pom.xml mvnw mvnw.cmd .mvn/
git commit -m "build: add Maven project skeleton with wrapper"
```

---

### Task 2: Mover fontes e recursos para o layout Maven, sem mudar código

**Files:**
- Move: `src/br/com/bertassi/mvccalculator/**/*.java` → `src/main/java/br/com/bertassi/mvccalculator/**/*.java`
- Move: `src/br/com/bertassi/mvccalculator/gui/resources/**` → `src/main/resources/br/com/bertassi/mvccalculator/gui/resources/**`
- Move: `src/br/com/bertassi/mvccalculator/runnable/Calculator.java` → `src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java` (pacote `runnable` renomeado para `app`, conforme a proposta)
- Modify: `src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java` — atualizar `package` para `br.com.bertassi.mvccalculator.app`

**Interfaces:**
- Consumes: o `pom.xml` e wrapper da Tarefa 1.
- Produces: árvore completa em `src/main/java` e `src/main/resources`, compilando e executando a UI exatamente como antes.

- [ ] **Passo 1: Mover os `.java` preservando os pacotes**, exceto `runnable` → `app` (só esse pacote muda de nome; atualizar a linha `package` e o `import` em `Calculator.java` e em qualquer arquivo que importe `br.com.bertassi.mvccalculator.runnable.*`)

Run: `grep -rn "mvccalculator.runnable" src/` antes de mover, para listar todos os pontos a ajustar.

- [ ] **Passo 2: Mover as 69 imagens** de `src/br/com/bertassi/mvccalculator/gui/resources/` para `src/main/resources/br/com/bertassi/mvccalculator/gui/resources/`, mantendo a mesma subestrutura de pastas (`normal/`, etc.) — nenhuma string `getResource(...)` no código é alterada.
- [ ] **Passo 3: Atualizar `pom.xml`** se `mainClass` ainda apontar para o pacote antigo — ajustar para `br.com.bertassi.mvccalculator.app.Calculator`.
- [ ] **Passo 4: Compilar**

Run: `./mvnw -q clean compile`
Expected: build `SUCCESS`

- [ ] **Passo 5: Executar a aplicação e verificar visualmente**

Run: `./mvnw -q exec:java`
Expected: janela Swing abre, todos os ícones dos botões aparecem (nenhum ícone ausente), clicar em `12 + 30 =` mostra `42`.

- [ ] **Passo 6: Commit**

```bash
git add -A
git commit -m "build: move sources and resources to the Maven layout"
```

---

### Task 3: Extrair `domain.CalculatorEngine` com testes JUnit 5

**Files:**
- Create: `src/main/java/br/com/bertassi/mvccalculator/domain/Operation.java`
- Create: `src/main/java/br/com/bertassi/mvccalculator/domain/CalculatorState.java`
- Create: `src/main/java/br/com/bertassi/mvccalculator/domain/CalculatorEngine.java`
- Move: `src/main/java/br/com/bertassi/mvccalculator/model/exceptions/DivideByZeroException.java` → `src/main/java/br/com/bertassi/mvccalculator/domain/DivideByZeroException.java`
- Create: `src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java`
- Delete: `src/main/java/br/com/bertassi/mvccalculator/model/CalculatorModel.java`, `ButtonID.java`, `OperationID.java`
- Delete: `src/main/java/br/com/bertassi/mvccalculator/test/TestCalculatorModel.java`

**Interfaces:**
- Consumes: nada de Swing; esta camada não importa `javax.swing.*` nem `java.awt.*`.
- Produces (para a Tarefa 4):
  - `enum Operation { ADD, SUBTRACT, MULTIPLY, DIVIDE }`
  - `class CalculatorState { String display(); }` — snapshot imutável do visor após cada comando, usado pelo controller para atualizar a tela.
  - `class CalculatorEngine`:
    - `CalculatorEngine()`
    - `CalculatorState digit(int value)` — dígito 0–9
    - `CalculatorState dot()`
    - `CalculatorState operation(Operation op)` — registra `+ - * /` pendente, equivalente ao `operationActionPerformed` com `ADD/SUBTRACT/MULTIPLY/DIVIDE` do controller atual
    - `CalculatorState equals()` — aplica a operação pendente; em divisão por zero, retorna `CalculatorState` com `display() == "Error"` e zera acumulador/registrador/operação (mesmo comportamento hoje no `catch (DivideByZeroException)` do controller)
    - `CalculatorState clear()` — equivalente a `ACUMULATORCLEAR`
    - `CalculatorState changeSignal()` — só altera o valor se o acumulador for diferente de zero, replicando a guarda `if (this.acumulator != 0)` do controller atual
    - `CalculatorState percentage()` — mesma guarda de zero; fórmula `a / 100`, igual ao `CalculatorModel.Percentage` atual

- [ ] **Passo 1: Escrever os testes falhando primeiro**, cobrindo exatamente os cenários do Review Focus e os do débito T-014 (`control/STATUS.md`): operações básicas, divisão por zero, troca de sinal, decimal, clear, repetição de igual, limite de caracteres, encadeamento de operações, porcentagem/sinal com acumulador zero.

```java
@Test
void addsTwoNumbers() {
    CalculatorEngine engine = new CalculatorEngine();
    engine.digit(1); engine.digit(2);
    engine.operation(Operation.ADD);
    engine.digit(3); engine.digit(0);
    CalculatorState state = engine.equals();
    assertEquals("42.0", state.display());
}

@Test
void divisionByZeroShowsErrorAndResetsState() {
    CalculatorEngine engine = new CalculatorEngine();
    engine.digit(5);
    engine.operation(Operation.DIVIDE);
    engine.digit(0);
    CalculatorState state = engine.equals();
    assertEquals("Error", state.display());
}

@Test
void chainedOperationsReuseTheAccumulator() {
    CalculatorEngine engine = new CalculatorEngine();
    engine.digit(1); engine.digit(0);
    engine.operation(Operation.ADD);
    engine.digit(5);
    engine.operation(Operation.ADD);
    engine.digit(5);
    CalculatorState state = engine.equals();
    assertEquals("20.0", state.display());
}

@Test
void percentageDoesNothingWhenAccumulatorIsZero() {
    CalculatorEngine engine = new CalculatorEngine();
    CalculatorState state = engine.percentage();
    assertEquals("0.0", state.display());
}
```

(a lista completa de casos a escrever é a mesma do débito T-014 já registrado em `control/STATUS.md`; o implementador escreve um `@Test` por cenário ali listado, seguindo o padrão acima.)

- [ ] **Passo 2: Rodar os testes para confirmar que falham** (classe `CalculatorEngine` ainda não existe)

Run: `./mvnw -q test`
Expected: FAIL com "cannot find symbol: class CalculatorEngine"

- [ ] **Passo 3: Implementar `Operation`, `CalculatorState`, `CalculatorEngine` e mover `DivideByZeroException`** para `domain`, portando a lógica hoje espalhada entre `CalculatorModel` (cálculo) e `CalculatorController` (estado: `acumulator`, `register`, `operation`, `lastOperation`, `append`). A aritmética em si (`add`, `subtract`, `multiply`, `divide`, `percentage`, `changeSignal`) já está correta e nomeada em `CalculatorModel.java` depois da correção de T-003 — portar os corpos dos métodos sem alterar o cálculo.
- [ ] **Passo 4: Rodar os testes para confirmar que passam**

Run: `./mvnw -q test`
Expected: todos os testes de `CalculatorEngineTest` em verde

- [ ] **Passo 5: Commit**

```bash
git add -A
git commit -m "feat(domain): extract CalculatorEngine with JUnit 5 coverage"
```

---

### Task 4: Controller depende do `domain`, não mais de `CalculatorModel`/`ButtonID`/`OperationID`

**Files:**
- Modify: `src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java`

**Interfaces:**
- Consumes: `domain.CalculatorEngine`, `domain.CalculatorState`, `domain.Operation` (Tarefa 3).
- Produces: `CalculatorController(CalculatorEngine engine, NewCalculatorGUI view)` — a view continua `NewCalculatorGUI` diretamente (a interface enxuta de view, T-008, fica fora desta rodada: não está no alcance decidido em `control/STATUS.md`).

- [ ] **Passo 0: Remover `CalculatorModel.java`, `ButtonID.java`, `OperationID.java`, `TestCalculatorModel.java`** de `src/main/java/.../model/` e `src/main/java/.../test/` (seus papéis já foram absorvidos por `domain` na Tarefa 3). O projeto não compila entre este passo e o próximo, até `CalculatorController` parar de importá-los — por isso ambos os passos acontecem antes de qualquer verificação de build nesta tarefa.
- [ ] **Passo 1: Reescrever `CalculatorController`** para chamar `engine.digit(...)`, `engine.operation(Operation.ADD)`, `engine.equals()`, etc. em vez de manter `acumulator`/`register`/`operation` localmente, e usar `view.setJLabelVisor(state.display())` para renderizar o `CalculatorState` retornado por cada chamada. Remover os logs `System.out.println` de fluxo normal (T-023) nesta reescrita, já que o arquivo está sendo tocado por completo.
- [ ] **Passo 2: Atualizar `Calculator.java` (app)** para instanciar `new CalculatorEngine()` em vez de `new CalculatorModel()`.
- [ ] **Passo 3: Compilar**

Run: `./mvnw -q clean compile`
Expected: build `SUCCESS`, sem referências a `CalculatorModel`, `ButtonID` ou `OperationID`

- [ ] **Passo 4: Rodar os testes**

Run: `./mvnw -q test`
Expected: todos os testes de `CalculatorEngineTest` continuam em verde (o controller não tem teste próprio nesta rodada — T-015, testar a máquina de estado sem Swing, já está coberto pelos testes do `domain`)

- [ ] **Passo 5: Executar a aplicação e repetir a verificação visual da Tarefa 2**

Run: `./mvnw -q exec:java`
Expected: `12 + 30 =` mostra `42`; `5 / 0 =` mostra `Error` sem travar a janela; depois do `Error`, digitar um novo número substitui o visor normalmente (controller resetou o estado).

- [ ] **Passo 6: Commit**

```bash
git add -A
git commit -m "refactor(controller): depend on domain.CalculatorEngine"
```

---

### Task 5: Enum para o mapeamento de teclas numéricas, limpeza final de estilo

**Files:**
- Modify: `src/main/java/br/com/bertassi/mvccalculator/controller/CalculatorController.java`

**Interfaces:**
- Nenhuma mudança de interface pública; só limpeza interna (T-019, T-022, T-024 do STATUS.md).

- [ ] **Passo 1: Substituir os dez listeners quase idênticos de dígito (0–9)** por um laço ou mapa declarativo `Map<JButton, Integer>` associando botão ao dígito, reduzindo a repetição hoje presente em `initiateListeners()`.
- [ ] **Passo 2: Padronizar identificadores para português OU inglês** (escolher um idioma e aplicar; hoje há mistura de `acumulator`/`register`/`estadoAtual` com `operation`/`append` — T-022) — usar inglês, para manter consistência com `domain` (decisão do implementador, registrar no commit).
- [ ] **Passo 3: Compilar e rodar testes**

Run: `./mvnw -q clean test`
Expected: build e testes `SUCCESS`

- [ ] **Passo 4: Executar a aplicação e repetir a verificação visual**

Run: `./mvnw -q exec:java`
Expected: mesmo comportamento das tarefas anteriores, sem regressão

- [ ] **Passo 5: Commit**

```bash
git add -A
git commit -m "style(controller): deduplicate digit listeners and normalize naming"
```

---

### Task 6: Remover Ant/NetBeans e atualizar documentação

**Files:**
- Delete: `build.xml`, `manifest.mf`, `nbproject/`, `lib/`
- Modify: `.gitignore` — trocar `/build/` e `/dist/` (saída do Ant) por `/target/` (saída do Maven)
- Modify: `README.md` — seção "Como executar" e "Verificação" passam a usar `./mvnw`/`mvnw.cmd`; seção "Estrutura" reflete o layout Maven; remover a explicação de por que `lib/`, `nbproject/`, `build.xml`, `manifest.mf` ficam na raiz (não existem mais)
- Modify: `control/STATUS.md` — marcar como FEITO as tarefas T-005 a T-025 e T-010/T-011/T-013/T-014 resolvidas nesta migração; manter só o que de fato ficou fora (T-006 se não coberto, T-008/T-009 se a interface de view não foi extraída)

**Interfaces:**
- Produces: critério de sucesso da proposta cumprido — clonar, abrir no VS Code, rodar `./mvnw test` e `./mvnw exec:java` sem NetBeans nem Ant instalados.

- [ ] **Passo 1: Remover `build.xml`, `manifest.mf`, `nbproject/`, `lib/`**
- [ ] **Passo 2: Atualizar `.gitignore`**
- [ ] **Passo 3: Reescrever o README** nas seções citadas, com os comandos reais já verificados nas tarefas anteriores.
- [ ] **Passo 4: Atualizar `control/STATUS.md`**, revisando cada id de T-005 a T-025 contra o que foi de fato implementado nesta migração (alguns, como T-008/T-009 — interface de view enxuta — ficam fora do alcance decidido e continuam TODO; registrar isso explicitamente, não apagar o id).
- [ ] **Passo 5: Build final completo do zero**

Run: `rm -rf target && ./mvnw -q clean package`
Expected: `BUILD SUCCESS`, gera `target/calculator-java-mvc-1.0.jar` (ou nome equivalente definido no `pom.xml`)

- [ ] **Passo 6: Executar o jar gerado diretamente** (não só via `exec:java`), para provar que o empacotamento funciona:

Run: `java -jar target/calculator-java-mvc-*.jar` (ajustar nome exato gerado pelo `pom.xml`)
Expected: janela abre normalmente, mesmo comportamento das verificações anteriores

- [ ] **Passo 7: Commit**

```bash
git add -A
git commit -m "chore: remove Ant/NetBeans tooling and update docs for Maven"
```

---

## Self-Review

**1. Cobertura do escopo decidido:** Maven + wrapper (Tarefa 1–2), Java 21 (`pom.xml` na Tarefa 1), domínio isolado com JUnit 5 (Tarefa 3), controller dependendo do domínio (Tarefa 4), limpeza de estilo (Tarefa 5), remoção de Ant/NetBeans e atualização de docs (Tarefa 6). Swing mantido em todas as tarefas — nenhuma tarefa toca `NewCalculatorGUI.java`. JavaFX não aparece em nenhuma tarefa, conforme decidido.

**2. Steps sem ambiguidade:** cada passo de código lista a assinatura exata ou o comportamento a preservar (guardas de zero, estado pós-erro); passos de verificação têm comando e resultado esperado; a Tarefa 3 lista a assinatura completa de `CalculatorEngine` porque a Tarefa 4 depende dela byte a byte.

**3. Consistência de tipos/nomes:** `CalculatorEngine`/`CalculatorState`/`Operation` usados de forma idêntica nas Tarefas 3 e 4; `Calculator.java` (pacote `app`) referenciado da mesma forma nas Tarefas 2 e 4.

**4. Review Focus coberto:** divisão por zero (teste na Tarefa 3 + verificação visual na Tarefa 4), encadeamento de operações (teste na Tarefa 3), dígito após resultado (verificação visual na Tarefa 4), porcentagem/sinal com zero (teste na Tarefa 3), ícones ausentes após mover recursos (verificação visual na Tarefa 2, repetida nas Tarefas 4–6).

**5. Proporção:** plano do tamanho do código que descreve uma migração estrutural real (11 arquivos, 2 sistemas de build); corpos de método aparecem só nos dois testes de exemplo da Tarefa 3, como modelo para os demais casos já listados em T-014 — o implementador escreve os outros `@Test` seguindo esse padrão, não há bodies de produção transcritos.
