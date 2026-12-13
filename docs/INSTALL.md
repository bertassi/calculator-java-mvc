# Instalação, execução e contribuição

Guia prático para clonar, rodar, testar e contribuir com este projeto. A arquitetura e as decisões de design estão no [README](../README.md) e nos documentos em [specs/](../specs/).

## Pré-requisitos

- **JDK 21** instalado (qualquer distribuição: Temurin, Oracle, Corretto, etc.). A versão aparece com `java -version`.
- **Ambiente gráfico**, porque a interface é Swing — não roda em um servidor sem tela (headless), nem em um container sem X11/Wayland configurado.
- Não é preciso instalar Maven: o projeto usa o Maven Wrapper (`mvnw`/`mvnw.cmd`), que baixa a versão correta do Maven na primeira execução.

## Clonar e posicionar

```bash
git clone <url-do-repositorio>
cd calculator-java-mvc
```

Todos os comandos abaixo rodam a partir da raiz do repositório.

## Executar

Rodar direto pelo Maven, sem gerar um artefato:

```bash
./mvnw exec:java
```

No Windows (PowerShell ou cmd):

```bat
mvnw.cmd exec:java
```

Ou gerar o `.jar` standalone e executá-lo:

```bash
./mvnw clean package
java -jar target/calculator-java-mvc-1.0-SNAPSHOT.jar
```

A classe principal é [`br.com.bertassi.mvccalculator.app.Calculator`](../src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java), configurada como `mainClass` do `exec-maven-plugin` em [pom.xml](../pom.xml).

A janela funciona como uma calculadora comum: a sequência `12`, `+`, `30`, `=` deve mostrar `42.0` no visor.

## Testar

Os testes cobrem o domínio (`CalculatorEngine`) e o controller (`CalculatorController`, com uma tela falsa), sem abrir nenhuma janela:

```bash
./mvnw test
```

Para limpar artefatos de build e rodar os testes do zero:

```bash
./mvnw clean test
```

Os testes estão em [CalculatorEngineTest.java](../src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) e [CalculatorControllerTest.java](../src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java), usando JUnit 5.11.0 (dependência declarada em [pom.xml](../pom.xml)).

## Empacotar

```bash
./mvnw clean package
```

Gera `target/calculator-java-mvc-1.0-SNAPSHOT.jar`. O build usa `maven-surefire-plugin` para rodar os testes antes de empacotar — um teste quebrado interrompe o `package`.

## Solução de problemas

- **"Error: no display" ou janela não abre.** Falta ambiente gráfico. A aplicação precisa de uma sessão X11/Wayland ativa ou, em CI, de um display virtual (`Xvfb` no Linux).
- **`./mvnw: Permission denied` (Linux/macOS).** Dê permissão de execução: `chmod +x mvnw`.
- **Download do Maven Wrapper falha.** Verifique conectividade com a internet na primeira execução; a versão do Maven usada está em [.mvn/wrapper/maven-wrapper.properties](../.mvn/wrapper/maven-wrapper.properties).
- **`java -version` mostra uma versão menor que 21.** É preciso instalar um JDK 21 e apontar `JAVA_HOME`/`PATH` para ele antes de rodar `./mvnw`.

## Como contribuir

1. Antes de tudo, ler [control/STATUS.md](../control/STATUS.md) para saber o que está em aberto, pendente ou deliberadamente fora de escopo — evita reabrir uma decisão já tomada sem perceber.
2. Rodar `./mvnw test` antes de começar, para confirmar que o ambiente está íntegro.
3. Para mudanças na regra de cálculo, adicione ou ajuste testes em `CalculatorEngineTest.java` junto com a mudança — a camada de domínio existe justamente para ser testável sem interface gráfica.
4. Para mudanças de arquitetura ou decisões de escopo, registrar o motivo em `control/STATUS.md` (skill `check-project-status`, referenciada em [AGENTS.md](../AGENTS.md)), não só no histórico do Git.
5. Rodar `./mvnw clean package` antes de propor a mudança, para garantir que o projeto empacota com os testes passando.
