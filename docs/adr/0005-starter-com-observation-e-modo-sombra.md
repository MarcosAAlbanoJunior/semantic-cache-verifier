# ADR-0005: Starter com porta de decisão, modo sombra e Micrometer Observation

- **Status:** Aceita
- **Data:** 2026-12-31

> Documento público. Não inclua dados sensíveis nem informações internas de empresas. Veja [`CONTRIBUTING.md`](../../CONTRIBUTING.md).

## Contexto

A etapa 3 pede um starter Spring Boot, um modo sombra que registra a decisão sem alterar a resposta e decisões visíveis no trace do OpenTelemetry. Pelo ADR-0001, o projeto não conhece o cache da aplicação. Pelo ADR-0003, o `core` só usa o JDK.

## Decisão

Um módulo novo, `spring-boot-starter`, compilado contra o Spring Boot 4.2, que depende do `core` e registra dois beans, ambos substituíveis pela aplicação:

- `Verifier`: por padrão, `RuleBasedVerifier.portuguese()`.
- `CacheReuseGate`: o que a aplicação chama quando o cache acha um candidato. `allows(cached, incoming)` responde se a resposta guardada pode ser usada.

O modo vem de `semantic-cache-verifier.mode`:

| Modo | `allows` devolve | Decisão registrada |
|---|---|---|
| `shadow` (padrão) | sempre `true` | sim |
| `enforce` | o veredicto | sim |

No modo sombra, uma exceção do verificador é registrada e `allows` devolve `true`. No modo `enforce`, uma exceção vira recusa, porque recusar custa só uma chamada ao modelo (ADR-0002).

Cada decisão é uma `Observation` do Micrometer, que vira span e métrica:

- Atributos de baixa cardinalidade: aprovada ou rejeitada, regra e modo.
- O texto das duas perguntas só entra no span, nunca na métrica, e só com `semantic-cache-verifier.observation.include-questions=true`. O padrão é `false`.

## Alternativas consideradas

- **API do OpenTelemetry direto:** menos camadas, mas cria spans fora do modelo de observação do Spring Boot e não gera métrica junto.
- **Interceptar o cache automaticamente (aspecto ou `VectorStore` do Spring AI):** menos código para quem usa, mas prende o starter a uma biblioteca de cache, contra o ADR-0001.
- **Expor só o `Verifier` e deixar o modo com a aplicação:** cada uma reimplementaria a sombra, e um erro ali muda a resposta ao usuário.

## Consequências

- Ligar o starter não muda nenhuma resposta até alguém escolher `enforce`.
- A aplicação precisa chamar o `CacheReuseGate` no ponto em que decide usar o candidato.
- Com o texto ligado, o backend de traces passa a guardar perguntas de usuários. A documentação precisa avisar.
- O starter acompanha as versões do Spring Boot. O `core` não.

## Quando revisar

Se aparecer um segundo framework (Quarkus, por exemplo) ou uma forma padrão de verificar candidatos no Spring AI.
