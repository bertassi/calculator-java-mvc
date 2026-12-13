# Desafios para quem estuda este código

A calculadora funciona, tem testes e separa Model, View e Controller. É um bom ponto de partida para praticar. Cada desafio abaixo diz o que construir, por que vale a pena e quais passos seguir. Eles são independentes e podem ser feitos em qualquer ordem, mas os três primeiros mexem com a separação em camadas e costumam ser os mais instrutivos.

Uma regra vale para todos: rodar `./mvnw test` antes de começar e depois de cada passo. Se um teste antigo quebrar sem querer, o passo mudou mais do que devia.

## 1. Avisos automáticos do Model

Hoje o Model não avisa ninguém quando muda. Quem faz a ponte é o Controller: chama o `CalculatorEngine`, recebe o estado novo e entrega para a tela. Com uma tela só, isso é o mais simples. Mas o MVC clássico usa o padrão Observer, em que o Model avisa sozinho todo mundo que se inscreveu, sem saber quem são.

**Por que fazer:** o Observer só mostra seu valor quando há mais de um interessado na mesma mudança. Criando uma segunda tela, fica claro quando o padrão compensa e quando seria exagero.

**Passos:**
1. Criar uma interface de ouvinte, por exemplo `CalculatorListener`, com um método `stateChanged(CalculatorState state)`.
2. Dar ao `CalculatorEngine` uma lista de ouvintes e um método para inscrever (`addListener`).
3. Fazer cada operação do `CalculatorEngine` avisar todos os ouvintes depois de mudar o estado.
4. Criar uma segunda tela: uma fita que mostra as contas feitas, numa janela ao lado ou num painel abaixo do visor.
5. Inscrever o visor e a fita como ouvintes. O Controller deixa de chamar `render` depois de cada tecla.
6. Escrever um teste com dois ouvintes falsos e conferir que os dois recebem o mesmo estado.

## 2. A mesma calculadora em JavaFX

O Swing é antigo; o JavaFX é a alternativa mais moderna para telas em Java.

**Por que fazer:** é a prova final de que a separação funciona. Se o MVC estiver certo, só a tela muda: `domain/` e `controller/` ficam intactos e os testes deles continuam passando sem alteração.

**Passos:**
1. Acrescentar as dependências do OpenJFX e o plugin `javafx-maven-plugin` ao `pom.xml`.
2. Criar um pacote novo, por exemplo `fx/`, com uma classe que implementa `CalculatorView`.
3. Montar visor e botões com componentes do JavaFX, reaproveitando as imagens de `gui/resources`.
4. Ligar cada botão ao aviso correspondente do contrato (`onDigit`, `onOperation` e os demais) e fazer `render` atualizar o visor.
5. Criar uma classe de entrada JavaFX que monta `CalculatorEngine`, a tela nova e o `CalculatorController`.
6. Conferir com `git diff` que nada mudou em `domain/` e `controller/`.

## 3. Uma versão no terminal

Uma terceira tela, só de texto: a pessoa digita `12 + 30 =` e vê `42.0`.

**Por que fazer:** é a mesma lição do JavaFX, com bem menos trabalho. Sem botões nem imagens, sobra só o essencial e fica fácil ver o que é obrigação da tela e o que não é.

**Passos:**
1. Criar uma classe `ConsoleView` que implementa `CalculatorView`.
2. Ler a entrada linha a linha e transformar cada símbolo no aviso certo (`7` em `onDigit`, `+` em `onOperation` e assim por diante).
3. Fazer `render` imprimir o texto do visor.
4. Criar uma classe de entrada própria para o terminal, separada da versão Swing.
5. Testar com uma entrada simulada, sem digitar nada à mão.

## 4. Usar o teclado

Hoje a calculadora só responde ao mouse.

**Por que fazer:** obriga a decidir em que camada fica uma entrada nova. A resposta certa é a tela, porque ler o teclado é assunto do Swing. E a tecla deve gerar exatamente o mesmo aviso do botão, sem duplicar nenhuma regra de cálculo.

**Passos:**
1. Na `CalculatorWindow`, mapear as teclas físicas (dígitos, `+`, `-`, `*`, `/`, Enter, Esc, vírgula) com `InputMap` e `ActionMap`.
2. Fazer cada tecla chamar o mesmo aviso que o botão correspondente já chama.
3. Fazer o botão na tela parecer apertado quando a tecla for usada.
4. Conferir que nenhum arquivo fora de `gui/` precisou mudar.

## 5. Teclas de memória (M+, M−, MR, MC)

Quase toda calculadora de mesa guarda um número na memória.

**Por que fazer:** treina aumentar o Model escrevendo o teste antes do código. O teste falha primeiro, o código faz passar, e o resto do sistema é ajustado depois.

**Passos:**
1. Escrever testes no `CalculatorEngineTest` para as quatro teclas, por exemplo `5 M+ 3 M+ MR` mostra `8.0`. Rodar e ver todos falharem.
2. Criar no `CalculatorEngine` um campo para a memória e os quatro métodos.
3. Rodar os testes até passarem.
4. Acrescentar os avisos novos em `CalculatorView` e ligá-los no `CalculatorController`.
5. Criar os quatro botões na `CalculatorWindow`.
6. Mostrar no visor um pequeno "M" quando houver algo guardado.

## 6. Desfazer a última ação

Um botão que volta a calculadora ao estado anterior.

**Por que fazer:** é o padrão Command na prática, um dos 23 do catálogo clássico ([DESIGN_PATTERNS.md](DESIGN_PATTERNS.md)). Cada ação vira um objeto que sabe ser executado e desfeito.

**Passos:**
1. Criar uma interface `Command` com `execute()` e `undo()`.
2. Criar um comando para cada ação da calculadora. Cada um guarda o estado anterior antes de executar.
3. Fazer o Controller executar comandos em vez de chamar o `CalculatorEngine` direto, guardando cada um numa pilha.
4. Criar a ação de desfazer: tira o último comando da pilha e chama `undo()`.
5. Testar sequências como `12 + 3 desfazer` e conferir o visor depois de cada passo.

## 7. Contas sem erro de arredondamento

Em Java, `0.1 + 0.2` dá `0.30000000000000004`. A calculadora herda esse problema porque guarda tudo em `double`.

**Por que fazer:** ensina os limites dos números de ponto flutuante, que aparecem em qualquer linguagem. E mostra a vantagem de ter o cálculo isolado: a troca fica toda dentro do Model.

**Passos:**
1. Escrever um teste que falha: `0.1 + 0.2 =` deve mostrar `0.3`.
2. Trocar os campos `double` do `CalculatorEngine` por `BigDecimal`.
3. Trocar as operações para os métodos de `BigDecimal` (`add`, `subtract`, `multiply` e `divide` com uma precisão definida).
4. Decidir quantas casas mostrar e como arredondar na divisão.
5. Rodar todos os testes e corrigir os que esperavam o resultado antigo, um a um, entendendo cada diferença.

## 8. Uma classe para cada operação

Hoje o `CalculatorEngine` decide a conta com uma sequência de `if`: se for soma, soma; se for subtração, subtrai.

**Por que fazer:** é o padrão Strategy. Cada operação vira uma classe com o mesmo método, e uma operação nova (potência, raiz) passa a ser só uma classe nova, sem mexer no código que já funciona.

**Passos:**
1. Criar uma interface, por exemplo `BinaryOperation`, com `double apply(double a, double b)`.
2. Criar uma classe para cada operação atual: soma, subtração, multiplicação e divisão.
3. Fazer cada valor do enum `Operation` apontar para a sua classe.
4. Trocar a sequência de `if` no `CalculatorEngine` por uma chamada única: `operation.apply(a, b)`.
5. Rodar os testes. Eles devem passar sem nenhuma mudança, porque o comportamento é o mesmo.
6. Acrescentar uma operação nova, como potência, e conferir que o `CalculatorEngine` não precisou mudar.
