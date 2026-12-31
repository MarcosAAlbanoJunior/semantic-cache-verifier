package io.github.marcosaalbanojunior.verifier.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuração do starter.
 *
 * @param mode {@code shadow} só registra a decisão; {@code enforce} também a aplica
 * @param observation o que entra no registro de cada decisão
 */
@ConfigurationProperties("semantic-cache-verifier")
public record SemanticCacheVerifierProperties(@DefaultValue("shadow") Mode mode, @DefaultValue Observation observation) {

    /**
     * @param includeQuestions grava o texto das duas perguntas no span. O backend de traces passa a guardar
     *     perguntas de usuários
     */
    public record Observation(@DefaultValue("false") boolean includeQuestions) {}
}
