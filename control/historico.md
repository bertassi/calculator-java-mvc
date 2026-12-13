# Histórico

Do mais recente para o mais antigo, uma linha por dia.

| Data | Commit | O que mudou | Como foi conferido | Divergências |
|---|---|---|---|---|
| 2026-12-13 | `b62583b`, `ceb6df7`, `28369e8` | Separação MVC concluída (contrato `CalculatorView`, controller sem Swing); ponto decimal, tecla % e dígito depois de "0" corrigidos; tela antiga, `.form`, imagens sem uso e cabeçalhos apagados; nomes, formatação e comentários do código revisados; documentação didática reescrita em texto neutro, com desafios, exemplos de padrões e guia de contribuição; plano de migração já executado apagado; STATUS sem pendências | build e 41 testes verdes; tela real testada; revisão de coerência sem achados | nenhuma |
| 2026-12-12 | `105ea4a`, `511c373`, `0ef6391` | Divisão por zero e nomes corrigidos; plano de modernização decidido; migração para Maven, Java 21 e domínio testável com JUnit 5 | 24 testes verdes e build Maven ok | nenhuma |
| 2026-11-26 | `874e2f5` | `.gitignore` criado; arquivos compilados fora do Git | recursos de `build/` têm cópia em `src/` | nenhuma |
| 2026-11-23 | `874e2f5` | fontes do STATUS corrigidas | TODO.md conferido | nenhuma |
| 2026-11-21 | `874e2f5` | `control/STATUS.md` adotado; proposta movida para `specs/` | compilação com JDK 21; links válidos | ordem de modernização e nomes do domínio diferiam entre TODO e proposta (resolvido em 2026-12-12) |
