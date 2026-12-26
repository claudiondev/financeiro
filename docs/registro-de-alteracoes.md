# Registro de alterações

A mais nova em cima.

| Data | O que mudou | Branch / PR | Situação |
|---|---|---|---|
| 25/12/2026 | Endpoint de contas atrasadas de meses anteriores (#5, etapa 1); variável `APP_TIMEZONE` | `fix/contas-atrasadas` | Commit local, aguardando push |
| 25/12/2026 | Contas fixas não são mais geradas para meses futuros nem antes da data de início (#3) | `fix/contas-fixas-mes-futuro` | Em produção |

## Verificação

**25/12/2026, #5 etapa 1**
- Verificado: testes de fuso na virada do mês e de integração (dono e pagamento).
- Não verificado: produção.
- Publicação: backend antes do front; sem migration.

**25/12/2026, #3**
- Verificado: os 3 testes novos falhavam antes e passam depois; 159 testes, 1 falha anterior a esta mudança (`MetaEconomiaServiceTest`, data fixa).
- Não verificado: comportamento pelo navegador no localhost e em produção.
- Publicação: só backend, sem migration.
