# Contas fixas e financiamentos

## Quando o lançamento do mês é gerado

O lançamento é criado quando o mês é consultado (não há rotina agendada, porque o servidor
gratuito dorme). Regras:

- **Mês futuro não gera nada.** Antes, apenas olhar um mês à frente criava cobranças e consumia
  parcelas de financiamentos.
- **Vencimento anterior à data de início não gera.** Uma conta que começa no dia 25, com
  vencimento no dia 10, tem o primeiro lançamento no mês seguinte.

### Consequências aceitas

- Não dá para pagar adiantado: a conta de um mês só aparece quando ele começa.
- No mês em que a conta não gera, o card em Contas Fixas pode mostrar "Pendente" sem botão de pagar.

### Alternativas consideradas

- Liberar o mês seguinte: permite adiantar, mas olhar o próximo mês ainda consumiria parcela.
- Mostrar o futuro como previsão, sem salvar: desejável, fica para a tela do mês.
- Rotina agendada no dia 1: não é confiável com o servidor dormindo.

### Fora desta mudança

- Lançamentos criados indevidamente antes da correção continuam no banco.
- O "mês corrente" ainda usa o fuso do servidor; o `Clock` configurado é uma issue própria.

## Contas atrasadas de meses anteriores

- Etapa 1: listar o que já foi gerado e não foi pago, sem mudar o banco.
- Meses em que o app não foi aberto continuam de fora. Gerá-los exige guardar o que foi apagado
  ou pausado, para não reaparecer como atraso (etapa 2, junto com a issue 6).
- Pagar uma conta atrasada conta no **mês do vencimento**: o app não guarda a data do pagamento.
- Fuso configurável por `APP_TIMEZONE` (padrão `America/Recife`), usado só no código novo.
