# Como contribuir

1. Ler [control/STATUS.md](control/STATUS.md) para saber o que está em aberto e o que já foi decidido, para não reabrir uma decisão sem querer.
2. Rodar `./mvnw test` antes de começar, para ter certeza de que tudo funciona.
3. Mudança nas contas vem com teste novo ou ajustado em `CalculatorEngineTest.java`. O Model existe justamente para ser testado sem tela.
4. Mudança de arquitetura ou de escopo tem o motivo registrado em `control/STATUS.md`, não só na mensagem do commit.
5. Rodar `./mvnw clean package` antes de enviar a mudança, para garantir que o `.jar` sai com todos os testes passando.
6. Descrever no pedido de mudança o que mudou e como foi testado.

Para quem procura por onde começar, os [desafios](specs/CHALLENGES.md) trazem oito ideias de melhoria, cada uma com o motivo e os passos.
