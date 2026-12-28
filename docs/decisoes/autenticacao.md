# Autenticação

## Recuperação de senha

- O código vale 15 minutos, é ligado à conta e é guardado como hash.
- Há limite de pedidos e de tentativas por conta, além do limite por IP.
- Os limites ficam em memória e zeram quando o servidor reinicia.
- O front ainda não tem tela para este fluxo, e o envio de e-mail em produção depende de trocar
  o SMTP por uma API.
