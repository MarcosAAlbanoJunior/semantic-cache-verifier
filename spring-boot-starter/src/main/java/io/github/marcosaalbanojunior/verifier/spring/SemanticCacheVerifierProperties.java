package io.github.marcosaalbanojunior.verifier.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/**
 * Configuração do starter.
 *
 * @param mode {@code shadow} só registra a decisão; {@code enforce} também a aplica
 */
@ConfigurationProperties("semantic-cache-verifier")
public record SemanticCacheVerifierProperties(@DefaultValue("shadow") Mode mode) {}
