# API

Registro do comportamento de endpoints criados ou alterados.

## Consultas que geram contas fixas

`GET /gastos/filtrar`, `GET /gastos/relatorio` e `GET /orcamentos`, quando recebem `mes` e `ano`,
criam os lançamentos de contas fixas daquele mês **somente se ele não for futuro**. Para um mês
futuro, devolvem apenas o que já existe.

## `GET /gastos-fixos/atrasadas`

Lançamentos não pagos com data anterior ao primeiro dia do mês atual (fuso de `APP_TIMEZONE`),
do mais antigo para o mais novo. Resposta: lista de `{ gastoId, gastoFixoId, descricao, categoria,
valor, dataVencimento }`. `gastoFixoId` é nulo se a conta fixa foi apagada. Não gera lançamentos.
Para pagar: `PATCH /gastos/{gastoId}/pagar`.
