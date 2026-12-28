# API

Registro do comportamento de endpoints criados ou alterados.

## Consultas que geram contas fixas

`GET /gastos/filtrar`, `/gastos/relatorio`, `/gastos/resumo`, `/gastos/evolucao`, `/orcamentos` e
`/gastos-fixos` criam os lançamentos de contas fixas **somente do mês corrente** (fuso de
`APP_TIMEZONE`), incluindo os meses que ficaram sem gerar desde a última consulta. Pedir outro mês devolve apenas o que já existe.

## `GET /gastos-fixos/atrasadas`

Lançamentos não pagos com data anterior ao primeiro dia do mês atual (fuso de `APP_TIMEZONE`),
do mais antigo para o mais novo. Resposta: lista de `{ gastoId, gastoFixoId, descricao, categoria,
valor, dataVencimento }`. `gastoFixoId` é nulo se a conta fixa foi apagada. Não gera lançamentos.
Para pagar: `PATCH /gastos/{gastoId}/pagar`.

## Recuperação de senha

- `POST /auth/recuperar-senha` `{ email }`: responde sempre 200, com a mesma mensagem.
- `POST /auth/redefinir-senha` `{ email, codigo, novaSenha }`: 400 se o código não valer para a
  conta; 429 após muitas tentativas.

## `POST /auth/login`

429 após várias senhas erradas seguidas para o mesmo e-mail.
