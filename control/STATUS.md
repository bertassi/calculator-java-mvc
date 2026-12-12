# Status

## Plano de modernização (decidido em 2026-12-12)

Decisão do Eduardo, registrada antes de executar qualquer migração:

- **Alcance desta rodada:** migrar o build de Ant/NetBeans para Maven, subir o alvo de Java 10 para Java 21 (LTS), e extrair o núcleo de cálculo (`domain/CalculatorEngine`, sem Swing) com testes JUnit 5. Resolve T-005, T-006, T-007, T-008, T-009, T-010, T-011, T-013, T-014, T-015, T-016, T-017, T-019, T-022, T-023 em conjunto.
- **Fora desta rodada:** trocar Swing por JavaFX. Fica para uma fase futura separada, só depois de Maven e o núcleo estarem estáveis — decisão explícita do Eduardo, não é só a recomendação antiga da proposta.
- **Nomes do domínio:** usar os nomes da proposta (`domain/CalculatorEngine`, `domain/CalculatorState`, `domain/Operation`), não os do TODO antigo (`core/CalculatorEngine`, `CalculatorDisplayState`). Resolve a divergência registrada antes em "A conferir".
- **Ordem de execução escolhida:** Maven primeiro (estrutura `src/main/java` e `src/test/java`, Maven Wrapper) → mover fontes e recursos para o layout Maven, sem mudar comportamento → extrair `domain/CalculatorEngine` com testes JUnit cobrindo os cenários de T-014 → adaptar `controller` para depender do `domain`, não mais direto de `CalculatorModel` → limpar logs e `ButtonID`/`OperationID` como enum → remover Ant/NetBeans e artefatos gerados → atualizar README com os novos comandos. Essa ordem resolve a divergência registrada antes em "A conferir": prioriza ter o build novo funcionando antes de tocar na lógica, para poder validar cada passo compilando e rodando o `jar`/`mvnw package`.
- **Depois da migração:** escrever uma página de história da arquitetura (por que o projeto começou em Swing/Ant/NetBeans, que problema isso trazia, o que foi corrigido, por que modernizar) com diagramas verticais, e uma documentação separada de instalação/execução/testes/como contribuir. Essa etapa só começa depois que a migração for um fato consumado — a história não pode ser escrita antes do que ela descreve.

## Tarefas abertas

| id | título | estado | depende de | indispensável | evidência |
|---|---|---|---|---|---|
| T-005 | Extrair uma maquina de estado/servico de calculadora independente da UI. | TODO | | | |
| T-006 | Transformar `ButtonID` e `OperationID` em `enum`. | TODO | | | |
| T-007 | Reduzir o papel do controller para coordenacao. | TODO | | | |
| T-008 | Fazer o controller depender de uma interface de view enxuta. | TODO | | | |
| T-009 | Remover dependencia direta de `NewCalculatorGUI` no controller. | TODO | | | |
| T-010 | Migrar de Ant/NetBeans para Maven, reorganizar fontes/recursos/testes, definir Java LTS, incluir Maven Wrapper e comandos para VS Code e atualizar README após validá-los. | TODO | | | |
| T-015 | Testar a maquina de estado sem Swing. | TODO | | | |
| T-016 | Adicionar um comando simples de verificacao. | TODO | | | |
| T-017 | Remover `main` duplicado da view. | TODO | | | |
| T-018 | Evitar chamar `setVisible(true)` dentro do construtor da view. | TODO | | | |
| T-019 | Substituir listeners repetitivos por mapeamento declarativo. | TODO | | | |
| T-021 | Padronizar carregamento de imagens. | TODO | | | |
| T-022 | Padronizar idioma dos identificadores. | TODO | | | |
| T-023 | Remover logs `System.out.println` de fluxo normal. | TODO | | | |
| T-024 | Aplicar formatacao consistente. | TODO | | | |
| T-025 | Revisar comentarios antigos e gerados. | TODO | | | |

## Verificações pendentes

- T-013 — Verificar se `AbsoluteLayout.jar` é necessário e eliminar a dependência se dispensável; a tela parece usar principalmente `GroupLayout`, mas o classpath ainda declara Absolute Layout. — fonte: `TODO.md` no commit `ac3f078`; `lib/absolutelayout/AbsoluteLayout.jar`.
- T-020 — Revisar `OldCalculatorGUI`: remover se obsoleto ou mover para documentação/arquivo histórico fora do build. — fonte: `TODO.md` no commit `ac3f078`; `src/br/com/bertassi/mvccalculator/gui/OldCalculatorGUI.java`.
- V-001 — Validar `ant clean jar`, `ant run`, compatibilidade com JDK atual e interface gráfica. Em 2026-11-21, Ant ausente (código 127); compilação complementar das 11 fontes com JDK 21.0.13.1 e `javac --release 10` passou, sem validar empacotamento nem UI. — fonte: `README.md` no commit `ac3f078`, seções Como Executar e Pendências; verificação de 2026-11-21.

## Débitos técnicos

- T-011 — Remover artefatos gerados versionados (`build/` e `dist/`, se existir) e ajustar `.gitignore` para build e arquivos locais de IDE. — fonte: `TODO.md` no commit `ac3f078`; `build/`.
- T-014 — Criar testes reais com JUnit 5 no lugar dos exemplos comentados; cobrir operações básicas, divisão por zero, sinal, decimal, clear, repetição de igual e limite de caracteres. — fonte: `TODO.md` no commit `ac3f078`; `src/br/com/bertassi/mvccalculator/test/TestCalculatorModel.java`.
- D-001 — Rever configurações locais do NetBeans versionadas: `user.properties.file` aponta para uma instalação Windows. Coordenar com T-012. — fonte: `README.md` no commit `ac3f078`, Limitações Conhecidas; `nbproject/private/private.properties`.

## Bloqueios

- B-001 — Ant não está instalado neste ambiente: impede V-001 pelo fluxo oficial. `ant clean jar` retornou `ant: command not found` (127) em 2026-11-21; configurar a ferramenta local conforme a sequência do TODO anterior. Não impede a compilação complementar com `javac` — fonte: execução de `ant clean jar` na visita de 2026-11-21.

## Decisões em aberto

- T-004 — Definir a semântica de porcentagem: `Percentage(a)` sempre retorna `a / 100`; decidir o comportamento em contexto de operação e testar `200 + 10%`, `200 - 10%`, `200 * 10%`, `200 / 10%`. — fonte: `TODO.md` no commit `ac3f078`; `src/br/com/bertassi/mvccalculator/model/CalculatorModel.java`.
- T-012 — Decidir o destino de `nbproject/`, `build.xml`, `manifest.mf` e `lib/nblibraries.properties`: manter até validar Maven, depois remover ou documentar como legado; revisar também `nbproject/private/` e seu caminho Windows. — fonte: `TODO.md` no commit `ac3f078`; `nbproject/`, `build.xml`, `manifest.mf`, `lib/nblibraries.properties`.
