-- Último mês já gerado de cada conta fixa (primeiro dia do mês)
ALTER TABLE gastos_fixos ADD COLUMN gerado_ate DATE NULL;

-- Nada retroativo: as contas existentes passam a preencher lacunas só a partir de agora
UPDATE gastos_fixos
SET gerado_ate = DATE_SUB(DATE_FORMAT(CURDATE(), '%Y-%m-01'), INTERVAL 1 MONTH);
