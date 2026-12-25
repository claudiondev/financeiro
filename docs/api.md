# API

Registro do comportamento de endpoints criados ou alterados.

## Consultas que geram contas fixas

`GET /gastos/filtrar`, `GET /gastos/relatorio` e `GET /orcamentos`, quando recebem `mes` e `ano`,
criam os lançamentos de contas fixas daquele mês **somente se ele não for futuro**. Para um mês
futuro, devolvem apenas o que já existe.
