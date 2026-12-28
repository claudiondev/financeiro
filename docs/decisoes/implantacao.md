# Implantação

## Tempo de inicialização

O plano gratuito tem pouca CPU, e o Render desiste do deploy se o app demora a abrir a porta.

- O `Dockerfile` extrai o jar e grava um cache de classes (CDS) com um ensaio de inicialização,
  usando valores falsos e sem acessar banco.
- JVM com coletor simples e compilação só de primeiro nível: sobe mais rápido, com menor
  desempenho máximo, o que não pesa no uso atual.
- A validação das tabelas continua ligada: ela impede publicar sem o SQL necessário.
- Medição local com 0,15 CPU e 512 MB: de 133 s para 36 s.

Descartados por ora: carregamento tardio de componentes, desligar a validação e manter o
servidor acordado. Se não bastar: serviço na região do banco (muda o endereço da API) ou plano pago.
