# Padrões de projeto: um panorama

Padrão de projeto (*design pattern*) é uma solução conhecida para um problema que aparece de novo e de novo ao programar. Não é uma biblioteca para baixar: é uma ideia com nome, que ajuda a resolver o problema e a conversar sobre ele. Dizer "aqui cabe um Observer" economiza uma explicação de dez minutos.

Este projeto pratica um padrão específico, o MVC, explicado com o código da calculadora em [MVC_PATTERN.md](MVC_PATTERN.md). Esta página mostra o mapa mais amplo: de onde vêm os padrões, quais são os 23 clássicos, com um exemplo para cada um, e onde o MVC entra.

## A referência clássica

O livro que popularizou os padrões de projeto é *Design Patterns: Elements of Reusable Object-Oriented Software*, de 1994, publicado no Brasil como *Padrões de Projeto*. Os quatro autores, Erich Gamma, Richard Helm, Ralph Johnson e John Vlissides, ficaram conhecidos como **Gang of Four (GoF)**, a "gangue dos quatro". O livro reúne 23 padrões, separados em três famílias.

## Outras referências

- *Head First Design Patterns* (Freeman & Freeman): os mesmos padrões do GoF, explicados com desenhos e exemplos passo a passo. É a porta de entrada mais leve.
- *Patterns of Enterprise Application Architecture* (Martin Fowler, 2002): padrões para sistemas grandes, como divisão em camadas e acesso a banco de dados. É onde o MVC e seus parentes (MVP, MVVM) aparecem com mais detalhe.
- *Refactoring to Patterns* (Joshua Kerievsky, 2004): como chegar a um padrão melhorando aos poucos um código que já existe, em vez de planejar tudo desde o começo.

## Os 23 padrões do GoF

Cada padrão vem com o que ele resolve e um exemplo. Sempre que possível, o exemplo é de algo que já existe no Java.

### Criacionais: como criar objetos (5 padrões)

- **Abstract Factory:** cria uma família inteira de objetos que combinam entre si, sem que o resto do código saiba qual família está em uso.
  *Exemplo:* no Swing, o tema visual (*look and feel*) fabrica botões, menus e caixas de texto do mesmo estilo. Trocar o tema troca todas as peças de uma vez, e o código que monta a tela não muda.
- **Builder:** monta um objeto complicado em etapas, uma de cada vez, em vez de passar tudo num construtor com dez parâmetros.
  *Exemplo:* `HttpRequest.newBuilder().uri(endereco).header("Accept", "text/html").GET().build()` monta uma requisição peça por peça e só no fim entrega o objeto pronto.
- **Factory Method:** um método decide qual classe criar, e quem chama não precisa saber qual foi.
  *Exemplo:* `List.of(1, 2, 3)` devolve uma lista sem que o código precise escolher a classe concreta da lista.
- **Prototype:** cria um objeto novo copiando um que já existe, em vez de montá-lo do zero.
  *Exemplo:* num editor de slides, "duplicar slide" copia o slide pronto, com texto, cores e imagens, e só o que mudar é editado depois.
- **Singleton:** garante que exista um único objeto de uma classe e que todos usem esse mesmo.
  *Exemplo:* `Runtime.getRuntime()` sempre devolve o mesmo objeto, que representa a máquina virtual Java em execução. Não faria sentido existirem dois.

### Estruturais: como encaixar objetos (7 padrões)

- **Adapter:** faz uma peça com o formato errado encaixar onde se espera outro formato, como um adaptador de tomada.
  *Exemplo:* `Arrays.asList(vetor)` deixa um vetor comum ser usado onde o código espera uma `List`.
- **Bridge:** separa o "o quê" do "como", para que os dois possam mudar sem um arrastar o outro.
  *Exemplo:* o JDBC. O código conversa sempre com as mesmas interfaces (`Connection`, `Statement`), e o driver por trás pode ser de PostgreSQL, MySQL ou Oracle.
- **Composite:** trata um grupo de objetos do mesmo jeito que um objeto sozinho, formando uma árvore.
  *Exemplo:* no Swing, um painel pode conter botões e outros painéis, e "desenhar a tela" funciona igual para um botão ou para um painel cheio deles. A janela desta calculadora é montada assim.
- **Decorator:** acrescenta uma capacidade a um objeto embrulhando-o em outro, sem mudar a classe original.
  *Exemplo:* `new BufferedReader(new FileReader("dados.txt"))`. O `FileReader` lê o arquivo; o `BufferedReader` em volta acrescenta leitura linha a linha e mais velocidade.
- **Facade:** oferece uma porta de entrada simples para um conjunto complicado de peças.
  *Exemplo:* numa loja virtual, um método `finalizarCompra()` cuida de estoque, pagamento, nota fiscal e e-mail de confirmação. Quem chama não precisa conhecer nenhuma dessas partes.
- **Flyweight:** compartilha objetos idênticos em vez de criar milhares de cópias iguais.
  *Exemplo:* `Integer.valueOf(7)` devolve sempre o mesmo objeto para números pequenos, em vez de criar um novo a cada chamada.
- **Proxy:** coloca um intermediário no lugar do objeto verdadeiro, para controlar quando e como ele é usado.
  *Exemplo:* um álbum de fotos mostra uma miniatura cinza e só carrega a imagem pesada quando ela aparece na tela.

### Comportamentais: como os objetos conversam (11 padrões)

- **Chain of Responsibility:** passa um pedido por uma fila de objetos até algum deles resolver.
  *Exemplo:* o atendimento de uma empresa. O robô tenta resolver; se não consegue, passa para o atendente; se o atendente não consegue, passa para o supervisor.
- **Command:** transforma uma ação num objeto, que pode ser guardado, enfileirado ou desfeito.
  *Exemplo:* o "desfazer" de um editor de texto. Cada ação vira um objeto numa pilha e sabe se desfazer. Está entre os [desafios](CHALLENGES.md#6-desfazer-a-última-ação) deste projeto.
- **Interpreter:** representa as regras de uma linguagem pequena como objetos, capazes de avaliar frases dessa linguagem.
  *Exemplo:* uma expressão regular como `\d{3}-\d{4}` é uma minilinguagem; o Java a interpreta para conferir se um texto parece um telefone.
- **Iterator:** percorre os itens de uma coleção, um por um, sem expor como ela é guardada por dentro.
  *Exemplo:* o `for (String nome : nomes)` funciona igual numa lista, num conjunto ou numa fila, porque todos oferecem um `Iterator`.
- **Mediator:** em vez de vários objetos falarem todos com todos, todos falam com um intermediário.
  *Exemplo:* a torre de controle de um aeroporto. Os aviões não combinam entre si quem pousa primeiro; cada um fala só com a torre.
- **Memento:** tira uma "foto" do estado de um objeto para poder voltar a ela depois, sem expor os detalhes internos.
  *Exemplo:* o "salvar jogo" de um videogame. O jogo guarda o momento e permite voltar a ele, sem que o jogador veja como os dados são guardados.
- **Observer:** quando um objeto muda, todos os interessados são avisados automaticamente.
  *Exemplo:* uma assinatura de newsletter. Quem assina recebe cada edição nova sem precisar entrar no site para conferir. No Swing, `addActionListener` faz isso com cliques de botão.
- **State:** o objeto muda de comportamento conforme o estado em que está, como se trocasse de classe.
  *Exemplo:* um semáforo. O mesmo botão de pedestre tem efeitos diferentes se a luz está verde, amarela ou vermelha.
- **Strategy:** deixa trocar a maneira de fazer uma tarefa sem mudar quem a usa.
  *Exemplo:* `lista.sort(Comparator.comparing(Pessoa::getNome))` ordena por nome; trocando o `Comparator`, a mesma lista é ordenada por idade. Também está entre os [desafios](CHALLENGES.md#8-uma-classe-para-cada-operação).
- **Template Method:** define o roteiro de uma tarefa e deixa as subclasses preencherem alguns passos.
  *Exemplo:* uma receita de bolo com os passos fixos (misturar, assar, decorar). Cada tipo de bolo muda só o recheio e a cobertura.
- **Visitor:** acrescenta uma operação nova a vários tipos de objeto sem mexer nas classes deles.
  *Exemplo:* num carrinho de compras com livros, roupas e eletrônicos, um "calculador de imposto" visita cada item e aplica a regra de cada tipo. Para calcular o frete, basta criar outro visitante.

## Onde entra o MVC

O Model-View-Controller não está entre os 23. Ele é um **padrão de arquitetura**: organiza o sistema inteiro, enquanto os 23 do GoF resolvem problemas menores, entre algumas classes.

O próprio livro do GoF usa o MVC logo no primeiro capítulo, para mostrar vários padrões trabalhando juntos. Segundo os autores, o MVC combina pelo menos três padrões do catálogo:

- **Observer:** o Model avisa as telas sempre que muda.
- **Composite:** as telas são feitas de peças encaixadas, como um painel com botões e campos, todas tratadas do mesmo jeito.
- **Strategy:** a tela entrega a reação aos cliques a um Controller, que pode ser trocado por outro.

[MVC_PATTERN.md](MVC_PATTERN.md) mostra como cada um aparece neste projeto e como nem sempre apareceu.
