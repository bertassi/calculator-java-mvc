# Design patterns: panorama

Este projeto existe, em parte, como exercício de um design pattern específico: o MVC (veja [MVC_PATTERN.md](MVC_PATTERN.md) para como ele se aplica a este código). Esta página dá o contexto mais amplo — de onde vêm os "design patterns" como vocabulário, quais são os clássicos do catálogo mais citado e onde o MVC se encaixa (ou não) nesse catálogo.

## A referência clássica

O livro que consagrou o termo "design pattern" na programação orientada a objetos é *Design Patterns: Elements of Reusable Object-Oriented Software* (no Brasil, *Padrões de Projeto*), publicado em 1994 por Erich Gamma, Richard Helm, Ralph Johnson e John Vlissides — conhecidos como **Gang of Four (GoF)**. O livro cataloga 23 padrões recorrentes observados em software orientado a objetos, organizados em três famílias por propósito.

## Outras referências

- *Head First Design Patterns* (Freeman & Freeman) — a mesma base do GoF, com uma abordagem mais visual e exemplos passo a passo.
- *Patterns of Enterprise Application Architecture* (Martin Fowler, 2002) — padrões arquiteturais para sistemas corporativos (camadas, acesso a dados, concorrência), em um nível acima dos padrões de objeto do GoF. É onde discussões como MVC e suas variações (MVP, MVVM) costumam aparecer com mais detalhe.
- *Refactoring to Patterns* (Joshua Kerievsky, 2004) — conecta refatoração de código existente à introdução gradual de padrões do GoF, em vez de aplicá-los desde o design inicial.

## Os 23 padrões do GoF

### Creational (Criacionais — 5 padrões)

Focam na criação flexível e desacoplada de objetos.

- **Abstract Factory** — cria famílias de objetos relacionados sem especificar suas classes concretas.
- **Builder** — separa a construção de um objeto complexo da sua representação final.
- **Factory Method** — define uma interface para criar um objeto, deixando as subclasses decidirem qual classe instanciar.
- **Prototype** — cria novos objetos copiando uma instância existente (protótipo).
- **Singleton** — garante que uma classe tenha apenas uma instância e fornece um ponto global de acesso a ela.

### Structural (Estruturais — 7 padrões)

Tratam da composição de classes e objetos para formar estruturas maiores.

- **Adapter** — converte a interface de uma classe em outra esperada pelos clientes, permitindo que interfaces incompatíveis trabalhem juntas.
- **Bridge** — desacopla uma abstração da sua implementação para que ambas possam variar de forma independente.
- **Composite** — compõe objetos em estruturas de árvore para representar hierarquias parte-todo.
- **Decorator** — adiciona responsabilidades extras a um objeto dinamicamente, sem alterar sua estrutura.
- **Facade** — fornece uma interface unificada e simplificada para um conjunto de interfaces em um subsistema.
- **Flyweight** — usa compartilhamento para suportar grandes quantidades de objetos granulares de forma eficiente.
- **Proxy** — fornece um substituto ou representante de outro objeto para controlar o acesso a ele.

### Behavioral (Comportamentais — 11 padrões)

Lidam com algoritmos e a atribuição de responsabilidades entre objetos.

- **Chain of Responsibility** — evita acoplar o remetente de uma requisição ao seu destinatário, passando a solicitação por uma cadeia de objetos.
- **Command** — encapsula uma solicitação como um objeto, permitindo parametrizar clientes, enfileirar pedidos e desfazer operações.
- **Interpreter** — define uma representação gramatical para uma linguagem e um interpretador para avaliar sentenças nessa linguagem.
- **Iterator** — fornece uma maneira de acessar sequencialmente os elementos de um objeto agregado sem expor sua representação interna.
- **Mediator** — define um objeto que encapsula como um conjunto de objetos interage, promovendo o baixo acoplamento.
- **Memento** — captura e externaliza o estado interno de um objeto para que ele possa ser restaurado posteriormente sem violar o encapsulamento.
- **Observer** — define uma dependência um-para-muitos para que, quando um objeto mudar de estado, todos os seus dependentes sejam notificados.
- **State** — permite que um objeto altere seu comportamento quando seu estado interno muda, parecendo mudar de classe.
- **Strategy** — define uma família de algoritmos, encapsula cada um deles e os torna intercambiáveis.
- **Template Method** — define o esqueleto de um algoritmo em uma operação, postergando alguns passos para as subclasses.
- **Visitor** — representa uma operação a ser executada nos elementos de uma estrutura de objetos sem mudar as classes desses elementos.

## Onde entra o MVC

O Model-View-Controller não está nessa lista de 23. Ele é considerado um **padrão arquitetural**, não um padrão de projeto no mesmo nível de granularidade dos padrões acima — arquitetural porque organiza a estrutura de um sistema inteiro, enquanto os 23 do GoF resolvem problemas pontuais de design entre classes e objetos.

Curiosamente, o próprio livro do GoF cita o MVC já no Capítulo 1 (Introdução), para ilustrar como vários padrões de projeto trabalham juntos para compor algo maior. Segundo os autores, o MVC combina pelo menos três padrões do catálogo:

- **Observer** — o Model notifica automaticamente as Views sempre que seu estado muda.
- **Composite** — as Views podem ser aninhadas (um painel que contém botões e campos) e tratadas de forma uniforme.
- **Strategy** — a View delega a lógica de resposta às interações do usuário a um Controller intercambiável.

Veja [MVC_PATTERN.md](MVC_PATTERN.md) para como essa composição aparece (e como nem sempre apareceu) neste projeto.
