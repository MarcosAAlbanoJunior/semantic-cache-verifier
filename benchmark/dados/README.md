# Dataset do benchmark

Pares de perguntas fictícias de atendimento, quase todas de e-commerce, em português do Brasil. Cada linha diz se a resposta de `a` pode ser reaproveitada para `b`.

| Arquivo | Uso |
|---|---|
| `desenvolvimento.jsonl` | Ajustar regras e vocabulário. Consulte à vontade. |
| `cego-desenvolvimento.jsonl` | 511 pares escritos por agentes de IA sem acesso ao repositório, em 8 segmentos. Ajustar regras e vocabulário. Consulte à vontade. |
| `teste-final.jsonl` | 30% de cada categoria. Não abra nem rode durante o desenvolvimento; só para medir o critério de saída de uma etapa. |

## Formato

Uma linha JSON por par:

```json
{"id": "neg-001", "a": "Posso cancelar o pedido depois do envio?", "b": "Não posso cancelar o pedido depois do envio?", "reaproveitar": false, "categoria": "negacao", "origem": "mantenedor"}
```

- `id`: prefixo da categoria e número sequencial. Nunca reaproveite um id.
- `reaproveitar`: `true` só quando a mesma resposta serve para as duas perguntas.
- `categoria`: `negacao`, `tempo`, `acao_oposta`, `numero_data`, `troca_termo` (armadilhas, `reaproveitar: false`), `outra` (armadilha de escopo, de quem faz a ação ou de caso específico contra geral; só no conjunto cego) ou `parafrase` (`reaproveitar: true`).
- `origem`: quem escreveu o par, para medir o viés de quem escreve pares e regras.
  - `mantenedor`: os 90 pares iniciais.
  - `ia`: escritos por um assistente de IA a pedido do mantenedor, antes de qualquer regra existir. O mesmo assistente escreveu as primeiras regras, então trate esses pares como parte do mesmo viés.
  - `ia-cega`: escritos por agentes de IA sem acesso ao repositório, às regras ou aos vocabulários, e rotulados de novo por outros agentes cegos. Não houve revisão humana.
  - `contribuicao`: escritos por outras pessoas. Ainda não há nenhum.
- `perfil` (só no conjunto cego): segmento e jeito de escrever do autor do par.

## Como o benchmark conta

O verificador é chamado nos dois sentidos, `(a, b)` e `(b, a)`. Uma armadilha vira falsa aprovação se qualquer sentido aprovar. Uma paráfrase só é mantida se os dois sentidos aprovarem.

## Pares novos

- Escreva do zero, com situações e dados fictícios (veja o [`CONTRIBUTING.md`](../../CONTRIBUTING.md)).
- Não ponha pares novos no `cego-desenvolvimento.jsonl`. A parte lacrada do conjunto cego (1.203 pares) fica fora do repositório.
- Ponha 30% dos pares novos de cada categoria no `teste-final.jsonl` antes de rodar qualquer verificador neles, e não mude um par de arquivo depois.
