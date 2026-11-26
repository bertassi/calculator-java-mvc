# Calculator Java MVC

Calculadora desktop em Java Swing, com camadas de modelo, visão e controle, imagens locais para a interface e licença GPLv3.

Para acompanhamento do trabalho, consulte [control/STATUS.md](control/STATUS.md).

## Como executar

Requisitos: JDK compatível com o nível Java 10 configurado no projeto, Apache Ant no PATH e ambiente gráfico para a interface Swing. As bibliotecas usadas pelo projeto NetBeans estão em `lib/`.

Na raiz do repositório:

```bash
ant clean jar
ant run
```

O build usa [build.xml](build.xml) e [nbproject/project.properties](nbproject/project.properties), define `javac.source=10` e `javac.target=10` e gera `dist/java-mvc-calculator.jar`. A classe principal é `br.com.bertassi.mvccalculator.runnable.Calculator`. Também é possível abrir a raiz como projeto Java no NetBeans.

## Verificação

`ant clean jar` compila e empacota a aplicação. Para conferir somente a compilação das fontes sem alterar os artefatos versionados, em Bash com JDK que aceite `--release 10`:

```bash
scratch_dir=$(mktemp -d)
find src -name '*.java' -print > "$scratch_dir/sources.txt"
javac --release 10 -encoding UTF-8 \
  -cp lib/absolutelayout/AbsoluteLayout.jar \
  -d "$scratch_dir/classes" @"$scratch_dir/sources.txt"
```

Esse comando verifica a compilação; a execução gráfica usa o fluxo Ant acima. O arquivo [TestCalculatorModel.java](src/br/com/bertassi/mvccalculator/test/TestCalculatorModel.java) contém exemplos comentados de chamadas ao modelo.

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
│   ├── controller/
│   ├── gui/                  # telas Swing, formulários e imagens
│   ├── model/
│   ├── runnable/             # ponto de entrada
│   └── test/                # exemplos de uso do modelo
├── lib/                      # bibliotecas do projeto NetBeans
├── nbproject/                # configuração e scripts Ant do NetBeans
└── build/                    # saída do build Ant
```

Exceções à organização por papel:

- `lib/` permanece na raiz porque `nbproject/project.xml` referencia `lib/nblibraries.properties`, que resolve os JARs locais do projeto.
- `nbproject/` permanece na raiz porque `build.xml` importa `nbproject/build-impl.xml` e o NetBeans usa essa estrutura para abrir o projeto.
- `build/` é a saída configurada por `build.dir=build`; preserva o caminho usado pelo Ant e pelo NetBeans.
- `manifest.mf` permanece na raiz por ser a entrada `manifest.file` do build Ant.
- Os exemplos em `src/.../test/` permanecem sob a raiz de fontes configurada por `src.dir=src`; a organização de testes da proposta Maven está descrita em `specs/`.

## Componentes

- [Calculator.java](src/br/com/bertassi/mvccalculator/runnable/Calculator.java): entrada da aplicação.
- [CalculatorModel.java](src/br/com/bertassi/mvccalculator/model/CalculatorModel.java): operações aritméticas.
- [CalculatorController.java](src/br/com/bertassi/mvccalculator/controller/CalculatorController.java): eventos, estado e atualização da interface.
- [NewCalculatorGUI.java](src/br/com/bertassi/mvccalculator/gui/NewCalculatorGUI.java): interface principal; [OldCalculatorGUI.java](src/br/com/bertassi/mvccalculator/gui/OldCalculatorGUI.java) é a interface alternativa preservada.
- [Proposta de arquitetura](specs/ARCHITECTURE_PROPOSAL.md): desenho da modernização para Maven e domínio independente de Swing.

## Licença

[GNU General Public License v3.0](LICENSE).
