# ADR-0002: Regras primeiro, modelo local só com ganho medido

- **Status:** Proposta
- **Data:** 2026-12-29

> Documento público. Não inclua dados sensíveis nem informações internas de empresas. Veja [`CONTRIBUTING.md`](../../CONTRIBUTING.md).

## Contexto

Aprovar um par errado entrega uma resposta errada ao usuário. Rejeitar um par correto custa apenas uma chamada a mais ao modelo externo. Por isso, a precisão das aprovações vem antes do recall.

Um teste inicial com o Kmemo 2.5.0, em 50 armadilhas e 40 paráfrases em português, deu:

| Configuração | Falsas aprovações | Paráfrases mantidas |
|---|---|---|
| Padrão (inglês) | 13/50 | 34/40 |
| Vocabulário português | 12/50 | 39/40 |
| Vocabulário português + `short-questions` | 6/50 | 38/40 |

A amostra é pequena, e os pares e o vocabulário têm a mesma origem. Os números servem para orientar, não para comprovar.

## Decisão

Começar só com regras determinísticas. Na dúvida, rejeitar. Um modelo local só entra se cortar pelo menos metade das falsas aprovações restantes, com perda pequena de paráfrases, e será um módulo opcional.

## Alternativas consideradas

- **Modelo local desde o início:** soma memória por pod e latência antes de sabermos se é necessário.
- **LLM externa como juíza:** tem custo e latência por verificação, o que reduz o ganho do cache.
- **Só limiar de similaridade:** pares como "antes" e "depois" podem ficar tão próximos quanto paráfrases legítimas.

## Consequências

- O núcleo é leve e explica cada rejeição.
- As listas de palavras exigem manutenção.
- Regras não cobrem relações fora do vocabulário, como "ativar" e "cancelar" uma assinatura.

## Quando revisar

Na etapa 4 do roadmap, com os erros restantes do benchmark ampliado.
