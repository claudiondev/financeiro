# Contas fixas e financiamentos

## Quando os lançamentos são gerados

Não há rotina agendada (o servidor gratuito dorme): a consulta do mês corrente chama
`GeracaoContasFixasService`. Cada conta guarda em `gerado_ate` o último mês já gerado.

- Gera de `gerado_ate` + 1 até o mês corrente, no fuso de `APP_TIMEZONE`. Consultar outro mês
  não gera nada.
- Conta sem histórico começa no mês corrente: nada retroativo.
- **Apagado não volta**, porque o mês já foi contado.
- **Pausada:** ao reativar, os meses parados são pulados.
- **Edição** que passa a incluir o mês corrente (início, vencimento ou total) reabre esse mês.
- **Vencimento anterior à data de início não gera.**
- As contas do usuário são travadas no banco durante a geração (consultas simultâneas).

### Consequências aceitas

- Não dá para pagar adiantado.
- Financiamento que já começou não cria as parcelas antigas; o contador começa em 0.
- Apagar uma parcela de financiamento faz o app cobrar uma a mais no final.

Alternativas descartadas: marcar lançamento como cancelado (todas as somas teriam de ignorar) e
tabela de meses ignorados (não resolve meses sem abrir o app).

## SQL de produção (V18)

O Flyway está desligado em produção. Rodar no TiDB, com backup de `gastos` e `gastos_fixos`,
**antes** do deploy:

```sql
ALTER TABLE gastos_fixos ADD COLUMN gerado_ate DATE NULL;

-- Nada retroativo: as contas existentes passam a preencher lacunas só a partir de agora
UPDATE gastos_fixos
SET gerado_ate = DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 1 MONTH);
```

## Contas atrasadas de meses anteriores

- Etapa 1: listar o que já foi gerado e não foi pago, sem mudar o banco.
- Pagar uma conta atrasada conta no **mês do vencimento**: o app não guarda a data do pagamento.
- Fuso: ver [fuso.md](fuso.md).
