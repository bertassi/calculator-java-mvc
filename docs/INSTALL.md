# Instalação e execução

Como baixar, rodar e testar este projeto. Para contribuir, o guia é o [CONTRIBUTING.md](../CONTRIBUTING.md). A arquitetura e as decisões de projeto estão no [README](../README.md) e em [specs/](../specs/).

## Pré-requisitos

- **JDK 21** instalado (Temurin, Oracle, Corretto ou outro). O comando `java -version` mostra a versão.
- **Ambiente gráfico**, porque a calculadora abre uma janela. Num servidor sem tela ou num container sem X11/Wayland, ela não abre.
- Não é preciso instalar o Maven: o Maven Wrapper (`mvnw`/`mvnw.cmd`) baixa a versão certa na primeira execução.

## Baixar o projeto

```bash
git clone https://github.com/bertassi/calculator-java-mvc.git
cd calculator-java-mvc
```

Todos os comandos abaixo rodam a partir da raiz do repositório.

## Executar

Direto pelo Maven, sem gerar arquivo:

```bash
./mvnw exec:java
```

No Windows (PowerShell ou cmd):

```bat
mvnw.cmd exec:java
```

Ou gerando o `.jar` e rodando:

```bash
./mvnw clean package
java -jar target/calculator-java-mvc-1.0-SNAPSHOT.jar
```

A classe principal é [`br.com.bertassi.mvccalculator.app.Calculator`](../src/main/java/br/com/bertassi/mvccalculator/app/Calculator.java), configurada como `mainClass` do `exec-maven-plugin` em [pom.xml](../pom.xml).

A janela funciona como uma calculadora comum: a sequência `12`, `+`, `30`, `=` deve mostrar `42.0` no visor.

## Testar

Os testes conferem as contas (`CalculatorEngine`) e o controller (`CalculatorController`, com uma tela falsa), sem abrir janela:

```bash
./mvnw test
```

Para apagar o que foi compilado e rodar os testes do zero:

```bash
./mvnw clean test
```

Os testes estão em [CalculatorEngineTest.java](../src/test/java/br/com/bertassi/mvccalculator/domain/CalculatorEngineTest.java) e [CalculatorControllerTest.java](../src/test/java/br/com/bertassi/mvccalculator/controller/CalculatorControllerTest.java), usando JUnit 5.11.0 (dependência declarada em [pom.xml](../pom.xml)).

## Empacotar

```bash
./mvnw clean package
```

Gera `target/calculator-java-mvc-1.0-SNAPSHOT.jar`. Os testes rodam antes de o `.jar` ser gerado; se um falhar, o `.jar` não sai.

## Solução de problemas

- **"Error: no display" ou janela não abre.** Falta ambiente gráfico. A calculadora precisa de uma sessão X11/Wayland ativa ou, em CI, de um display virtual (`Xvfb` no Linux).
- **`./mvnw: Permission denied` (Linux/macOS).** Falta permissão de execução, resolvida com `chmod +x mvnw`.
- **Download do Maven Wrapper falha.** A primeira execução precisa de internet; a versão do Maven usada está em [.mvn/wrapper/maven-wrapper.properties](../.mvn/wrapper/maven-wrapper.properties).
- **`java -version` mostra uma versão menor que 21.** É preciso instalar um JDK 21 e apontar `JAVA_HOME`/`PATH` para ele antes de rodar `./mvnw`.
