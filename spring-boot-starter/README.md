# Starter Spring Boot

Liga o verificador a uma aplicação Spring Boot 4.2 com Java 25. O desenho e os motivos estão no [ADR-0005](../docs/adr/0005-starter-com-observation-e-modo-sombra.md).

A versão 0.1.0 está no [JitPack](https://jitpack.io), que compila a partir da tag. Ela ainda não está no Maven Central.

```xml
<repositories>
    <repository>
        <id>jitpack</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.MarcosAAlbanoJunior.semantic-cache-verifier</groupId>
    <artifactId>semantic-cache-verifier-spring-boot-starter</artifactId>
    <version>v0.1.0</version>
</dependency>
```

Chame o `CacheReuseGate` no ponto em que a aplicação decide usar o candidato que o cache achou:

```java
if (gate.allows(candidate.question(), question)) {
    return candidate.answer();
}
```

## Configuração

| Propriedade | Padrão | Efeito |
|---|---|---|
| `semantic-cache-verifier.mode` | `shadow` | `shadow` registra a decisão e não muda nenhuma resposta. `enforce` também a aplica, e recusa se o verificador falhar. |
| `semantic-cache-verifier.observation.include-questions` | `false` | Grava o texto das duas perguntas no span. |

> **Atenção:** com `include-questions=true`, o backend de traces passa a guardar perguntas de usuários, que podem conter dados pessoais. Ligue só pelo tempo da revisão e onde esse armazenamento for permitido.

Para trocar as regras ou o gate, declare o seu próprio bean `Verifier` ou `CacheReuseGate`.

## Revisar antes de ligar o `enforce`

O [ADR-0004](../docs/adr/0004-limite-de-falsas-aprovacoes.md) pede no máximo 2 falsas aprovações em 100 aprovações reais, revisadas por uma pessoa.

1. Rode em `shadow` com `include-questions=true` e exporte os traces com o file exporter do OpenTelemetry Collector, em JSON. A aplicação precisa gravar todos os spans: `management.tracing.sampling.probability=1.0`.
2. Na raiz deste repositório, rode `./revisao.sh sortear <traces.jsonl> <pasta> <semente>`. Os traces e a pasta precisam ficar fora de qualquer repositório Git.
3. Preencha `revisao.jsonl` com `true` ou `false`, sem abrir o `gabarito.jsonl`.
4. Rode `./revisao.sh avaliar <pasta>`.
5. Se reprovar, corrija as regras, publique a correção e colete num arquivo de traces novo, só com decisões da versão corrigida. No novo `sortear`, passe a pasta da amostra reprovada depois da semente, para os pares dela não entrarem de novo.

Em `shadow`, a aplicação continua usando a resposta guardada mesmo quando o verificador a recusaria.

## O que é registrado

Cada decisão é uma `Observation` do Micrometer chamada `semantic.cache.verifier.decision`. Ela vira span e métrica se a aplicação tiver tracing e métricas configurados.

| Atributo | Valores | Onde |
|---|---|---|
| `semantic.cache.verifier.outcome` | `approved`, `rejected` ou `error` | span e métrica |
| `semantic.cache.verifier.rule` | regra que decidiu, ou `none` em caso de erro | span e métrica |
| `semantic.cache.verifier.mode` | `shadow` ou `enforce` | span e métrica |
| `semantic.cache.verifier.question.cached` | pergunta guardada | só span, se ligado |
| `semantic.cache.verifier.question.incoming` | pergunta nova | só span, se ligado |
