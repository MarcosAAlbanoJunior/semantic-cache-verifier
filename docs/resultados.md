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

## Conjunto cego (1.714 pares)

Para medir sem o viés de quem escreveu as regras, 8 agentes de IA escreveram pares sem acesso ao repositório, às regras ou aos vocabulários. Cada agente teve um segmento e um jeito de escrever diferentes:

- moda, com gíria e sem acento
- eletrônicos, com cliente técnico
- supermercado, com cliente com pressa
- farmácia, com cliente formal
- viagens
- banco digital
- assinaturas e telecom
- marketplace, com perguntas de comprador e de vendedor

Outros 8 agentes, também cegos, rotularam cada par de novo, com a ordem embaralhada e sem ver o rótulo original. Os 4 pares em que eles discordaram do escritor saíram. Os 30% de desenvolvimento (511 pares) estão em [`cego-desenvolvimento.jsonl`](../benchmark/dados/cego-desenvolvimento.jsonl), e os 70% lacrados ficam fora do repositório. Só números agregados e ids saem do lacrado.

O conjunto tem uma categoria nova, `outra`. Nela a resposta difere por escopo, por quem faz a ação, pelo caso específico contra o geral ou por uma condição extra.

### Lacrado (1.203 pares: 645 armadilhas, 558 paráfrases), primeira medida, antes do ajuste

| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo | acao_oposta | numero_data | troca_termo | outra |
|---|---|---|---|---|---|---|---|---|
| regras | 157/645 (24%) | 347/558 (62%) | 14/110 | 5/112 | 38/112 | 1/112 | 41/111 | 58/88 |
| kmemo 2.5.0 padrão (inglês) | 337/645 (52%) | 251/558 (45%) | 94/110 | 76/112 | 59/112 | 1/112 | 31/111 | 76/88 |
| kmemo 2.5.0 vocabulário pt | 290/645 (45%) | 382/558 (68%) | 70/110 | 59/112 | 48/112 | 2/112 | 35/111 | 76/88 |
| kmemo 2.5.0 vocabulário pt + short-questions | 278/645 (43%) | 382/558 (68%) | 70/110 | 58/112 | 47/112 | 2/112 | 27/111 | 74/88 |

### O que os números dizem

- O resultado do teste final pequeno (2/65) não se sustenta. Fora dos pares do mesmo autor, as regras deixam passar 24% das armadilhas.
- Mesmo assim, as regras deixam passar quase metade das falsas aprovações do melhor Kmemo (157 contra 278). O ganho vem de negação (14 contra 70), tempo (5 contra 58) e números, que os dois já resolvem bem.
- As regras perdem mais paráfrases: mantêm 62%, contra 68% do Kmemo. Pelo ADR-0002 a troca vale, mas cada paráfrase perdida é uma chamada a mais ao modelo.
- Os pontos fracos são `outra` (58/88), que nenhuma regra cobre, `troca_termo` (41/111), em que o Kmemo vai melhor (27), e `acao_oposta` (38/112). Pelo critério de saída da etapa 2, nenhum dos dois verificadores bate o outro nos dois números.
- O desempenho muda por perfil. Moda informal e supermercado têm mais falsas aprovações (31/80 e 24/81), e assinaturas e telecom perde mais paráfrases (33/69).

## Ajuste no desenvolvimento cego

As regras foram ajustadas só com os 511 pares de desenvolvimento do conjunto cego, onde os erros podem ser lidos. Para não ajustar demais, esses pares foram divididos por hash do id em 353 de ajuste, cujos erros foram lidos, e 158 de validação, dos quais só se viam os números. Cada mudança só entrou se não piorasse a validação.

O que mudou:

- **Paráfrases perdidas:**
  - A troca de termo deixou de tratar como nome próprio a palavra depois de ponto, "R$" e uma sigla que só aparece de um lado.
  - O tempo passou a reconhecer "noturno", "vencido", "véspera", "até que horas" e "a partir das", e deixou de ver momento em "na hora da compra" e "até hoje".
  - A negação passou a contar "n", "recusada", "negada" e "indevida", e a ignorar "se não for incômodo".
  - O número passou a entender "mil", "dúzia", "gigas", semana em dias e datas como "05/03" e "5 de março".
- **Armadilhas aprovadas:**
  - A ação oposta juntou num par só acrescentar (incluir, colocar, cadastrar, contratar, juntar) e retirar (tirar, apagar, cancelar, separar).
  - Três regras novas:
    - **direção:** "do plano A para o B" contra "do B para o A".
    - **condição acrescentada:** uma pergunta tem todas as palavras da outra e mais alguma que não é de ligação.
    - **troca pontual:** as perguntas são iguais palavra por palavra, menos um trecho de até duas palavras depois das duas primeiras.

| Regras | Falsas aprovações | Paráfrases mantidas |
|---|---|---|
| ajuste (353), antes | 53/174 | 124/179 |
| ajuste (353), depois | 22/174 | 155/179 |
| validação (158), antes | 26/97 | 38/61 |
| validação (158), depois | 10/97 | 46/61 |

### Lacrado, segunda medida, depois do ajuste

| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo | acao_oposta | numero_data | troca_termo | outra |
|---|---|---|---|---|---|---|---|---|
| regras, antes do ajuste | 157/645 (24%) | 347/558 (62%) | 14/110 | 5/112 | 38/112 | 1/112 | 41/111 | 58/88 |
| regras, depois do ajuste | **89/645 (14%)** | 376/558 (67%) | 11/110 | 3/112 | 24/112 | 0/112 | 10/111 | 41/88 |
| kmemo 2.5.0 vocabulário pt + short-questions | 278/645 (43%) | **382/558 (68%)** | 70/110 | 58/112 | 47/112 | 2/112 | 27/111 | 74/88 |

- As regras deixam passar menos de um terço das armadilhas que o melhor Kmemo deixa (89 contra 278) e ganham dele em todas as categorias.
- Nas paráfrases, ficaram 6 atrás do Kmemo (376 contra 382, 1 ponto percentual). O critério de saída da etapa 2, empatar ou superar nos dois números, quase fecha, mas não fecha.
- O lacrado foi medido duas vezes. A segunda medida é menos limpa que a primeira, porque saber o resultado da primeira guiou o que ajustar (as categorias, não os pares). A validação interna previa 10% de falsas aprovações e 75% de paráfrases; o lacrado deu 14% e 67%, o que mostra que ainda há algum ajuste ao estilo do desenvolvimento.
- O ponto fraco continua sendo `outra` (41/88): escopo, quem faz a ação e caso específico contra geral.
- O teste final pequeno do repositório não mudou nas armadilhas (0/65) e manteve 49/54 paráfrases.

## Limites destes números

- 311 dos 401 pares, incluindo os do teste final, foram escritos por um assistente de IA, que depois escreveu as regras e os vocabulários. O teste final não foi consultado durante o ajuste, mas tem o mesmo estilo e os mesmos termos do desenvolvimento, então a vantagem sobre o Kmemo está superestimada. O vocabulário do Kmemo, por outro lado, não foi ajustado a estes pares.
- Pares de outras pessoas (`origem: contribuicao`) ainda faltam e são o teste mais honesto. Quando chegarem, a tabela deve ser separada por origem.
- Novas medidas do lacrado gastam mais um pouco da validade dele. Antes de uma terceira, o melhor é escrever um conjunto cego novo.
- No dataset do repositório, todos os pares são do mesmo domínio e do mesmo estilo de escrita. No conjunto cego, escritores e revisores são o mesmo modelo de IA. A concordância entre eles (1.714 de 1.718 pares) mostra pares claros, mas não substitui revisão humana.
