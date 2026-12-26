# Contas fixas e financiamentos

## Quando o lançamento do mês é gerado

Não há rotina agendada (o servidor gratuito dorme): as consultas chamam
`GeracaoContasFixasService`. Regras:

- **Só o mês corrente gera**, no fuso de `APP_TIMEZONE`. Um mês passado viraria atraso de conta
  talvez já paga; um futuro consumiria parcelas antes da hora.
- **Vencimento anterior à data de início não gera.**
- **Requisições simultâneas:** as contas do usuário são travadas no banco durante a geração.
  Antes, a segunda tentava gravar o mesmo lançamento e a resposta era erro 500.

### Consequências aceitas

- Não dá para pagar adiantado.
- Mês em que o app não foi aberto fica sem lançamento.
- Financiamento que já começou não cria as parcelas antigas; o contador começa em 0.
- Lançamento apagado no mês corrente ainda volta.
- Nas últimas horas do mês, telas que ainda usam o fuso do servidor podem ficar sem a geração.

Meses não abertos e lançamento apagado ficam para a etapa 2; o fuso, para a issue própria.

## Contas atrasadas de meses anteriores

- Etapa 1: listar o que já foi gerado e não foi pago, sem mudar o banco.
- Meses em que o app não foi aberto continuam de fora. Gerá-los exige guardar o que foi apagado
  ou pausado, para não reaparecer como atraso (etapa 2, junto com a issue 6).
- Pagar uma conta atrasada conta no **mês do vencimento**: o app não guarda a data do pagamento.
- Fuso configurável por `APP_TIMEZONE` (padrão `America/Recife`), usado só no código novo.
