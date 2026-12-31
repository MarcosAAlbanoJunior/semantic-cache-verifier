# Como contribuir

Este repositório é open source e público. Tudo o que entra em código, testes, documentação, issues, pull requests e histórico do Git pode ser lido e copiado por qualquer pessoa.

Ao contribuir, você concorda em licenciar sua contribuição sob a [Apache License 2.0](LICENSE).

## O que nunca entra no repositório

- Dados pessoais reais: nome, CPF, e-mail, telefone, endereço, número de pedido ou de conta
- Credenciais: senhas, tokens, chaves de API, certificados e arquivos `.env`
- Código, dados, documentos, nomes de sistemas ou regras internas de empregadores e clientes
- Conversas, logs ou perguntas reais de usuários, mesmo com os nomes removidos

## Exemplos e dataset

- Escreva os pares de perguntas do zero, com situações fictícias.
- Quando precisar de um dado, use um valor claramente inventado, como `pedido 12345` ou `cliente@example.com`.
- Só use dados de terceiros se a licença permitir, e registre a origem e a licença.

## Logs e traces

- Por padrão, registre a decisão, a regra e a latência, nunca o texto das perguntas.
- Registrar o texto deve ser uma opção explícita, desligada por padrão.
- Resultados do modo sombra ficam fora do repositório. Publique apenas números agregados.

## Antes do commit

- [ ] Revisei o diff completo
- [ ] Não há dados pessoais, credenciais nem informação interna de empresa
- [ ] Os exemplos são fictícios

## Se algo sensível for publicado

1. Revogue ou troque a credencial imediatamente.
2. Avise o mantenedor em particular, sem repetir o dado em uma issue pública.
3. Remova o dado também do histórico do Git. Apagar o arquivo em um novo commit não basta.
