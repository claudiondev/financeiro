# Registro de alterações

A mais nova em cima.

| Data | O que mudou | Branch / PR | Situação |
|---|---|---|---|
| 28/12/2026 | Inicialização mais rápida no Docker (#16) | `chore/inicializacao-mais-rapida` | PR aberto, aguardando merge |
| 28/12/2026 | Proteção no login | `fix/protecao-login` | Em produção |
| 28/12/2026 | Proteções na recuperação de senha (#8); `redefinir-senha` passa a exigir o e-mail | `fix/redefinicao-senha` | Em produção |
| 28/12/2026 | Contas fixas lembram até onde geraram: preenche meses perdidos e não recria apagados (#5, #6); migration V18 | `feat/controle-geracao` | Em produção |
| 26/12/2026 | Regras de data no fuso do Brasil (#7) e teste que dependia da data (#13) | `fix/fuso-recife` | Em produção |
| 26/12/2026 | Só o mês corrente gera contas fixas; corrige erro 500 em consultas simultâneas | `fix/geracao-mes-corrente` | Em produção |
| 25/12/2026 | Endpoint de contas atrasadas de meses anteriores (#5, etapa 1); variável `APP_TIMEZONE` | `fix/contas-atrasadas` | Em produção |
| 25/12/2026 | Contas fixas não são mais geradas para meses futuros nem antes da data de início (#3) | `fix/contas-fixas-mes-futuro` | Em produção |

## Verificação

**28/12/2026, #16**
- Verificado: imagem construída e testada com CPU limitada contra MySQL local; endpoints principais responderam 200.
- Não verificado: tempo no Render e contra o TiDB.
- Publicação: só backend, sem migration.

**28/12/2026, login em produção**
- Limite por conta e por IP confirmados.

**28/12/2026, login**
- Verificado: testes unitários.
- Não verificado: produção.
- Publicação: só backend, sem migration.

**28/12/2026, #8**
- Verificado: testes unitários e de integração.
- Não verificado: produção, inclusive o IP do visitante atrás do proxy.
- Publicação: só backend, sem migration.

**28/12/2026, #5 e #6**
- Verificado: testes unitários e de concorrência; V18 aplicada em MySQL 8; apagar, lacuna e pausa pela API local.
- Não verificado: TiDB e produção.
- Publicação: **SQL da V18 no TiDB antes do merge**.

**26/12/2026, fuso**
- Verificado: testes com o relógio em 31/12 às 22h e suíte completa.
- Não verificado: produção.
- Publicação: só backend, sem migration.

**26/12/2026, geração do mês corrente**
- Verificado: testes unitários e de concorrência; 160 consultas simultâneas contra MySQL 8 sem erro (antes: 13 erros em 80).
- Não verificado: TiDB (produção).
- Publicação: só backend, sem migration.

**25/12/2026, #5 etapa 1**
- Verificado: testes de fuso na virada do mês e de integração (dono e pagamento).
- Não verificado: produção.
- Publicação: backend antes do front; sem migration.

**25/12/2026, #3**
- Verificado: os 3 testes novos falhavam antes e passam depois; 159 testes, 1 falha anterior a esta mudança (`MetaEconomiaServiceTest`, data fixa).
- Não verificado: comportamento pelo navegador no localhost e em produção.
- Publicação: só backend, sem migration.
