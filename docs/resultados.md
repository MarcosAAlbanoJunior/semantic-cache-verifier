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

## Etapa 2: regras em Java

`RuleBasedVerifier.portuguese()`, com as regras de negação, tempo, ação oposta, números e troca de termo, nessa ordem. A primeira que recusa decide, e o `Verdict` traz o nome da regra e o motivo.

### Teste final, rodado uma vez ao fim da etapa

| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo | acao_oposta | numero_data | troca_termo |
|---|---|---|---|---|---|---|---|
| regras | 2/65 | 50/54 | 1/13 | 0/13 | 0/13 | 0/13 | 1/13 |
| kmemo 2.5.0 vocabulário pt + short-questions | 13/65 | 49/54 | 1/13 | 4/13 | 6/13 | 0/13 | 2/13 |

A meta foi batida nos dois números. Os erros do teste final não foram lidos, para não virarem ajuste: são `tro-005` e `neg-031` (falsas aprovações) e `par-040`, `par-089`, `par-106` e `par-139` (paráfrases perdidas).

### Desenvolvimento

| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo | acao_oposta | numero_data | troca_termo |
|---|---|---|---|---|---|---|---|
| regras | 0/157 | 120/125 | 0/31 | 0/31 | 0/32 | 0/31 | 0/32 |

O 0/157 mostra que as listas foram ajustadas a este conjunto. Ele não serve como estimativa.

### O que ficou fora da lista do roadmap

A etapa 2 listava negação, tempo, ação oposta e números. Sem uma regra para `troca_termo` (Pix e boleto, celular e fone), essa categoria ficava em 32/32 no desenvolvimento e a meta não fechava. Por isso entrou a regra de troca de termo, com nomes próprios e classes de termos de e-commerce. Ela é a regra mais presa ao domínio e a que mais vai precisar de manutenção.

## Limites destes números

- 311 dos 401 pares, incluindo os do teste final, foram escritos por um assistente de IA, que depois escreveu as regras e os vocabulários. O teste final não foi consultado durante o ajuste, mas tem o mesmo estilo e os mesmos termos do desenvolvimento, então a vantagem sobre o Kmemo está superestimada. O vocabulário do Kmemo, por outro lado, não foi ajustado a estes pares.
- Pares de outras pessoas (`origem: contribuicao`) ainda faltam e são o teste mais honesto. Quando chegarem, a tabela deve ser separada por origem.
- Todos os pares são do mesmo domínio e do mesmo estilo de escrita.
