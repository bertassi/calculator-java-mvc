# Calculator Java MVC

Calculadora desktop em Java Swing, com camadas de modelo, visão e controle, imagens locais para a interface e licença GPLv3.

Para acompanhamento do trabalho, consulte [control/STATUS.md](control/STATUS.md).

## O que você aprende com este código

- **MVC aplicado a uma interface desktop real.** [CalculatorModel](src/br/com/bertassi/mvccalculator/model/CalculatorModel.java) só faz contas e não conhece Swing; [NewCalculatorGUI](src/br/com/bertassi/mvccalculator/gui/NewCalculatorGUI.java) só desenha a tela e não calcula nada; [CalculatorController](src/br/com/bertassi/mvccalculator/controller/CalculatorController.java) é quem liga os dois lados, interpretando cliques e decidindo o que mostrar. Dá para ver a separação de responsabilidades funcionando, não só descrita em teoria.
- **Como uma calculadora guarda estado entre um clique e outro.** O controller mantém um acumulador, um registrador e a operação pendente (`this.operation`) para saber, por exemplo, que depois de `12 +` o próximo número digitado deve se somar ao 12 guardado, e não substituí-lo. É um exemplo pequeno de máquina de estados implementada à mão, sem framework.
- **Diferença entre exceção checked e unchecked na prática.** `DivideByZeroException` estende `ArithmeticException` (que é `RuntimeException`), por isso o código compila mesmo sem tratar o erro — mas "compilar" não quer dizer "estar correto": sem o `try/catch`, uma divisão por zero derrubava a lógica sem avisar o usuário. O projeto mostra o risco concreto de confiar só no compilador para saber se um erro foi tratado.
- **Por que nomes e comparações de texto importam.** O modelo tinha métodos como `Mutiply` (erro de digitação) e o controller comparava strings com `==` em vez de `.equals(...)` ou um valor numérico. Nenhum dos dois quebrava sempre, o que é justamente o ponto: bugs de nome e de comparação de referência costumam passar despercebidos até o dia em que não passam.
- **Onde fica a fronteira entre código "seu" e código "da ferramenta".** O projeto usa NetBeans/Ant, e o README explica por que `lib/`, `nbproject/` e `build.xml` ficam na raiz mesmo fugindo da organização por papel: são exigências da ferramenta, não escolhas de arquitetura. [A proposta de modernização](specs/ARCHITECTURE_PROPOSAL.md) mostra como seria migrar isso para Maven sem reescrever a regra de negócio.

## Como executar

Você precisa de um JDK que aceite o nível Java 10 configurado no projeto, do Apache Ant 1.10.0 ou mais novo no PATH e de um ambiente gráfico, porque a interface usa Swing. As bibliotecas do projeto NetBeans ficam em `lib/`.

Na raiz do repositório:

```bash
ant clean jar
ant run
```

O build usa [build.xml](build.xml) e [nbproject/project.properties](nbproject/project.properties). Ele define `javac.source=10` e `javac.target=10` e gera `dist/java-mvc-calculator.jar`. A classe principal é `br.com.bertassi.mvccalculator.runnable.Calculator`. Se preferir, abra a raiz como projeto Java no NetBeans.

Ao abrir a janela, clique nos botões como numa calculadora comum. Por exemplo, digite 12, clique em `+`, digite 30 e clique em `=`. O visor mostra 42.

## Verificação

`ant clean jar` compila e empacota a aplicação. Se você só quer conferir a compilação, sem tocar em `build/` e `dist/`, use este comando em Bash, com um JDK que aceite `--release 10`:

```bash
scratch_dir=$(mktemp -d)
find src -name '*.java' -print > "$scratch_dir/sources.txt"
javac --release 10 -encoding UTF-8 \
  -cp lib/absolutelayout/AbsoluteLayout.jar \
  -d "$scratch_dir/classes" @"$scratch_dir/sources.txt"
```

Esse comando só verifica a compilação. Para ver a tela, use o fluxo com Ant acima. O arquivo [TestCalculatorModel.java](src/br/com/bertassi/mvccalculator/test/TestCalculatorModel.java) traz exemplos comentados de chamadas ao modelo.

## Estrutura

```text
calculator-java-mvc/
├── README.md
├── AGENTS.md
├── CLAUDE.md
├── LICENSE
├── build.xml
├── manifest.mf
├── control/                  # acompanhamento e histórico
├── specs/                    # proposta de arquitetura
├── src/br/com/bertassi/mvccalculator/
│   ├── controller/           # eventos, estado e atualização da tela
│   ├── gui/                  # telas Swing, formulários e imagens
│   ├── model/                # operações aritméticas
│   ├── runnable/             # ponto de entrada (Calculator.java)
│   └── test/                 # exemplos de uso do modelo
├── lib/                      # bibliotecas do projeto NetBeans
├── nbproject/                # configuração e scripts Ant do NetBeans
└── build/                    # saída da compilação (criada pelo build, fora do git)
```

Alguns itens ficam na raiz mesmo fugindo da organização por papel. Cada um tem um motivo:

- `lib/` fica na raiz porque `nbproject/project.xml` aponta para `lib/nblibraries.properties`, que encontra os JARs locais do projeto.
- `nbproject/` fica na raiz porque `build.xml` importa `nbproject/build-impl.xml` e o NetBeans usa essa pasta para abrir o projeto.
- `build/` é a saída configurada em `build.dir=build`. Manter esse caminho evita quebrar o Ant e o NetBeans.
- `manifest.mf` fica na raiz porque é o `manifest.file` do build Ant.
- Os exemplos em `src/.../test/` ficam dentro da pasta de fontes definida em `src.dir=src`. A organização de testes da proposta com Maven está descrita em `specs/`.

## Componentes

- [Calculator.java](src/br/com/bertassi/mvccalculator/runnable/Calculator.java) é a entrada da aplicação. Ele liga o modelo e o controlador à tela nova.
- [CalculatorModel.java](src/br/com/bertassi/mvccalculator/model/CalculatorModel.java) faz as operações aritméticas.
- [CalculatorController.java](src/br/com/bertassi/mvccalculator/controller/CalculatorController.java) trata os eventos, guarda o estado e atualiza a interface.
- [NewCalculatorGUI.java](src/br/com/bertassi/mvccalculator/gui/NewCalculatorGUI.java) é a interface principal.
- [OldCalculatorGUI.java](src/br/com/bertassi/mvccalculator/gui/OldCalculatorGUI.java) é a interface antiga, mantida como legado. Ela tem o próprio `main`, que só abre a janela, sem modelo nem controlador.
- [Proposta de arquitetura](specs/ARCHITECTURE_PROPOSAL.md) descreve a modernização para Maven e para um domínio independente de Swing.

## Licença

[GNU General Public License v3.0](LICENSE).
