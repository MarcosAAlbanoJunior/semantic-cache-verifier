# ADR-0004: Limite de falsas aprovações para sair do modo sombra

- **Status:** Aceita
- **Data:** 2026-12-31

> Documento público. Não inclua dados sensíveis nem informações internas de empresas. Veja [`CONTRIBUTING.md`](../../CONTRIBUTING.md).

## Contexto

A etapa 3 do roadmap termina com cerca de 100 decisões reais revisadas, dentro de um limite de falsas aprovações que ainda não existe.

O benchmark mede outra coisa. Nele, as regras aprovam 89 de 645 armadilhas (14%) do conjunto cego lacrado, mas mais da metade dos pares são armadilhas escritas para enganar. Em uso real, a proporção de armadilhas entre os candidatos do cache é desconhecida. O que importa para quem usa é: das respostas que o verificador liberou, quantas estavam erradas?

## Decisão

- **Medida:** falsas aprovações divididas por aprovações revisadas.
- **Amostra:** 100 aprovações do modo sombra, sorteadas e revisadas por uma pessoa. Perguntas idênticas depois de normalizadas não contam, porque são acertos triviais.
- **Limite:** no máximo 2 falsas aprovações em 100.
- **Recusas:** revisar também 50 recusas sorteadas, para estimar as paráfrases perdidas. Esse número é informado, mas não reprova.
- **Reprovou:** a correção das regras vale só depois de uma amostra nova. Os pares da amostra reprovada não servem para medir de novo.

Com 100 aprovações, o limite superior da taxa real, com 95% de confiança unilateral, é:

| Falsas aprovações na amostra | Taxa real pode chegar a |
|---|---|
| 0 | 3,0% |
| 1 | 4,7% |
| 2 | 6,2% |

## Alternativas consideradas

- **Zero falsas aprovações:** mais seguro, mas um verificador com taxa real de 1% seria reprovado em 63% das amostras de 100.
- **Reaproveitar a medida do benchmark (falsas aprovações por armadilha):** exige saber quantas armadilhas havia no tráfego real, o que obriga a revisar também todas as recusas.
- **Amostra maior:** estreita a margem, mas o custo é revisão humana. Pode vir depois, com o verificador já em uso.

## Consequências

- O critério de saída da etapa 3 passa a ser verificável.
- O texto das perguntas precisa estar disponível para quem revisa, o que exige registro explícito e fora do repositório ([CONTRIBUTING.md](../../CONTRIBUTING.md)).
- O limite vale para o domínio da amostra. Outro domínio pede outra amostra.

## Quando revisar

Quando houver uma primeira amostra real, ou se um caso de uso não tolerar 2%.
