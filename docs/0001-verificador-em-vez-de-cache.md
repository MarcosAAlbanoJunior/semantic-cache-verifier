# ADR-0001: Construir um verificador, não um cache semântico

- **Status:** Proposta
- **Data:** 2026-12-29

> Documento público. Não inclua dados sensíveis nem informações internas de empresas. Veja [`CONTRIBUTING.md`](../../CONTRIBUTING.md).

## Contexto

Um cache semântico reaproveita respostas de perguntas parecidas. Perguntas muito parecidas podem exigir respostas diferentes: "Posso cancelar antes do envio?" e "Posso cancelar depois do envio?".

Já existem caches semânticos para a JVM. O Kmemo, por exemplo, traz armazenamento, integrações e regras contra acertos falsos, mas não tem vocabulário para português na versão avaliada (2.5.0).

## Decisão

O projeto entrega apenas a verificação: recebe duas perguntas e devolve aprovada ou rejeitada, com o motivo. Armazenamento, embeddings e busca ficam com a aplicação.

## Alternativas consideradas

- **Cache completo:** repetiria o que já existe e aumentaria muito o escopo.
- **Só contribuir com um vocabulário para o Kmemo:** resolve parte do problema com menos esforço. Continua sendo o plano B se as regras próprias não o superarem.

## Consequências

- Pode ser usado com qualquer cache.
- O núcleo fica pequeno e testável sem infraestrutura.
- Quem usa precisa conectar o verificador ao próprio cache.
- O projeto não controla a qualidade dos candidatos que recebe.

## Quando revisar

Se, ao fim da etapa 2 do roadmap, as regras não empatarem com o Kmemo usando vocabulário português.
