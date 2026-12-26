# Fuso horário

- Toda regra que depende de "hoje" usa o `Clock` configurado por `APP_TIMEZONE` (padrão
  `America/Recife`). O servidor roda em UTC.
- Horários de login, token, recuperação de senha e limites de uso continuam no relógio do
  servidor: são comparados entre si, e mudar só uma parte quebraria a revogação de sessão.
- O fuso vale para todos os usuários; fuso por usuário exigiria banco e tela.
