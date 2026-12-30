# Dataset do benchmark

Pares de perguntas fictícias de suporte de e-commerce, em português do Brasil. Cada linha diz se a resposta de `a` pode ser reaproveitada para `b`.

| Arquivo | Uso |
|---|---|
| `desenvolvimento.jsonl` | Ajustar regras e vocabulário. Consulte à vontade. |
| `teste-final.jsonl` | 30% de cada categoria. Não abra nem rode durante o desenvolvimento; só para medir o critério de saída de uma etapa. |

## Formato

Uma linha JSON por par:

```json
{"id": "neg-001", "a": "Posso cancelar o pedido depois do envio?", "b": "Não posso cancelar o pedido depois do envio?", "reaproveitar": false, "categoria": "negacao", "origem": "mantenedor"}
```

- `id`: prefixo da categoria e número sequencial. Nunca reaproveite um id.
- `reaproveitar`: `true` só quando a mesma resposta serve para as duas perguntas.
- `categoria`: `negacao`, `tempo`, `acao_oposta`, `numero_data`, `troca_termo` (armadilhas, `reaproveitar: false`) ou `parafrase` (`reaproveitar: true`).
- `origem`: quem escreveu o par, para medir o viés de quem escreve pares e regras.
  - `mantenedor`: os 90 pares iniciais.
  - `ia`: escritos por um assistente de IA a pedido do mantenedor, antes de qualquer regra existir. O mesmo assistente escreveu as primeiras regras, então trate esses pares como parte do mesmo viés.
  - `contribuicao`: escritos por outras pessoas. Ainda não há nenhum.

## Como o benchmark conta

O verificador é chamado nos dois sentidos, `(a, b)` e `(b, a)`. Uma armadilha vira falsa aprovação se qualquer sentido aprovar. Uma paráfrase só é mantida se os dois sentidos aprovarem.

## Pares novos

- Escreva do zero, com situações e dados fictícios (veja o [`CONTRIBUTING.md`](../../CONTRIBUTING.md)).
- Ponha 30% dos pares novos de cada categoria no `teste-final.jsonl` antes de rodar qualquer verificador neles, e não mude um par de arquivo depois.
