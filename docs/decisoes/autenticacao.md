# Autenticação

## Recuperação de senha

- O código vale 15 minutos, é ligado à conta e é guardado como hash.
- Há limite de pedidos e de tentativas por conta, além do limite por IP.
- Os limites ficam em memória e zeram quando o servidor reinicia.
- O front ainda não tem tela para este fluxo, e o envio de e-mail em produção depende de trocar
  o SMTP por uma API.

## Login

- Há limite de senhas erradas por conta; um login correto zera a contagem. Consequência aceita:
  alguém pode bloquear temporariamente o login de outra pessoa.
- O limite por IP usa o cabeçalho `CF-Connecting-IP`, porque a API fica atrás do Cloudflare.
  Se a hospedagem mudar, revisar.
