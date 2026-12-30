# Resultados do benchmark

Gerados com `./benchmark.sh` (desenvolvimento) e `./benchmark.sh --teste-final`. Como contar e o que é cada categoria: [`benchmark/dados/README.md`](../benchmark/dados/README.md).

## Linha de base: Kmemo 2.5.0

A porta Python do Kmemo dá os mesmos veredictos da biblioteca Kotlin. O vocabulário português é o rascunho de [`benchmark/kmemo`](../benchmark/kmemo), sem ajuste ao dataset ampliado.

### Teste final (119 pares: 65 armadilhas, 54 paráfrases)

| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo | acao_oposta | numero_data | troca_termo |
|---|---|---|---|---|---|---|---|
| kmemo 2.5.0 padrão (inglês) | 24/65 | 44/54 | 10/13 | 8/13 | 4/13 | 0/13 | 2/13 |
| kmemo 2.5.0 vocabulário pt | 23/65 | 50/54 | 2/13 | 6/13 | 7/13 | 0/13 | 8/13 |
| kmemo 2.5.0 vocabulário pt + short-questions | 13/65 | 49/54 | 1/13 | 4/13 | 6/13 | 0/13 | 2/13 |

### Desenvolvimento (282 pares: 157 armadilhas, 125 paráfrases)

| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo | acao_oposta | numero_data | troca_termo |
|---|---|---|---|---|---|---|---|
| sem verificação | 157/157 | 125/125 | 31/31 | 31/31 | 32/32 | 31/31 | 32/32 |
| kmemo 2.5.0 padrão (inglês) | 65/157 | 108/125 | 25/31 | 20/31 | 8/32 | 0/31 | 12/32 |
| kmemo 2.5.0 vocabulário pt | 50/157 | 119/125 | 1/31 | 12/31 | 15/32 | 0/31 | 22/32 |
| kmemo 2.5.0 vocabulário pt + short-questions | 34/157 | 118/125 | 1/31 | 10/31 | 15/32 | 0/31 | 8/32 |

## Meta da etapa 2

Empatar ou superar a melhor configuração do Kmemo com vocabulário português no teste final: **no máximo 13/65 falsas aprovações e pelo menos 49/54 paráfrases mantidas**. Pelo ADR-0002, falsas aprovações pesam mais: se só uma das duas metas for batida, tem que ser essa.

## Limites destes números

- 311 dos 401 pares foram escritos por um assistente de IA, que depois escreveu as regras. Pares de outras pessoas (`origem: contribuicao`) ainda faltam e são o teste mais honesto.
- Todos os pares são do mesmo domínio e do mesmo estilo de escrita.
