package io.github.marcosaalbanojunior.verifier.spring;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcosaalbanojunior.verifier.RuleBasedVerifier;
import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.observation.tck.TestObservationRegistry;
import io.micrometer.observation.tck.TestObservationRegistryAssert;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.context.annotation.ImportCandidates;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class SemanticCacheVerifierAutoConfigurationTest {

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(SemanticCacheVerifierAutoConfiguration.class));

    @Test
    void isRegisteredForSpringBootToFind() {
        assertThat(ImportCandidates.load(AutoConfiguration.class, getClass().getClassLoader()))
                .contains(SemanticCacheVerifierAutoConfiguration.class.getName());
    }

    @Test
    void registersTheVerifierAndAGateThatWorksWithoutObservationRegistry() {
        runner.run(context -> {
            assertThat(context).hasSingleBean(CacheReuseGate.class);
            assertThat(context.getBean(Verifier.class)).isInstanceOf(RuleBasedVerifier.class);
            assertThat(context.getBean(CacheReuseGate.class)
                    .allows("Posso cancelar antes do envio?", "Posso cancelar depois do envio?")).isTrue();
        });
    }

    @Test
    void usesTheApplicationObservationRegistry() {
        TestObservationRegistry registry = TestObservationRegistry.create();
        runner.withBean(ObservationRegistry.class, () -> registry).run(context -> {
            context.getBean(CacheReuseGate.class).allows("a", "a");

            TestObservationRegistryAssert.assertThat(registry).hasSingleObservationThat()
                    .hasNameEqualTo("semantic.cache.verifier.decision");
        });
    }

    @Test
    void backsOffWhenTheApplicationHasItsOwnBeans() {
        Verifier verifier = (cached, incoming) -> Verdict.reject("minha", "sempre");
        CacheReuseGate gate = (cached, incoming) -> false;
        runner.withBean(Verifier.class, () -> verifier).withBean(CacheReuseGate.class, () -> gate).run(context -> {
            assertThat(context.getBean(Verifier.class)).isSameAs(verifier);
            assertThat(context.getBean(CacheReuseGate.class)).isSameAs(gate);
        });
    }

    @Test
    void enforceComesFromConfiguration() {
        runner.withPropertyValues("semantic-cache-verifier.mode=enforce").run(context ->
                assertThat(context.getBean(CacheReuseGate.class)
                        .allows("Posso cancelar antes do envio?", "Posso cancelar depois do envio?")).isFalse());
    }

    @Test
    void anInvalidModeStopsTheApplication() {
        runner.withPropertyValues("semantic-cache-verifier.mode=talvez").run(context ->
                assertThat(context).hasFailed());
    }

    @Test
    void includeQuestionsComesFromConfiguration() {
        TestObservationRegistry registry = TestObservationRegistry.create();
        runner.withBean(ObservationRegistry.class, () -> registry)
                .withPropertyValues("semantic-cache-verifier.observation.include-questions=true")
                .run(context -> {
                    context.getBean(CacheReuseGate.class).allows("guardada", "nova");

                    TestObservationRegistryAssert.assertThat(registry).hasSingleObservationThat()
                            .hasHighCardinalityKeyValue("semantic.cache.verifier.question.cached", "guardada")
                            .hasHighCardinalityKeyValue("semantic.cache.verifier.question.incoming", "nova");
                });
    }
}
