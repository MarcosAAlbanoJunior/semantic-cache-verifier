package io.github.marcosaalbanojunior.verifier.spring;

import io.github.marcosaalbanojunior.verifier.RuleBasedVerifier;
import io.github.marcosaalbanojunior.verifier.Verifier;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/** Registra o {@link Verifier} em português e o {@link CacheReuseGate}. A aplicação pode trocar os dois. */
@AutoConfiguration
@EnableConfigurationProperties(SemanticCacheVerifierProperties.class)
public class SemanticCacheVerifierAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    Verifier semanticCacheVerifier() {
        return RuleBasedVerifier.portuguese();
    }

    @Bean
    @ConditionalOnMissingBean
    CacheReuseGate cacheReuseGate(Verifier verifier, ObjectProvider<ObservationRegistry> registry,
            SemanticCacheVerifierProperties properties) {
        return new ObservedCacheReuseGate(verifier, registry.getIfAvailable(() -> ObservationRegistry.NOOP),
                properties.mode(), properties.observation().includeQuestions());
    }
}
