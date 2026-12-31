package io.github.marcosaalbanojunior.verifier.spring;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import io.micrometer.observation.tck.TestObservationRegistry;
import io.micrometer.observation.tck.TestObservationRegistryAssert;
import org.junit.jupiter.api.Test;

class ObservedCacheReuseGateTest {

    private static final String CACHED = "Posso cancelar antes do envio?";
    private static final String INCOMING = "Posso cancelar depois do envio?";
    private static final Verifier APPROVES = (cached, incoming) -> Verdict.approve("sem-diferenca", "igual");
    private static final Verifier REJECTS = (cached, incoming) -> Verdict.reject("tempo", "momento diferente");
    private static final Verifier FAILS = (cached, incoming) -> {
        throw new IllegalStateException("falhou em: " + incoming);
    };

    private final TestObservationRegistry registry = TestObservationRegistry.create();

    @Test
    void shadowAllowsEvenWhenTheVerifierRejects() {
        assertThat(gate(REJECTS, Mode.SHADOW).allows(CACHED, INCOMING)).isTrue();

        assertDecision("rejected", "tempo", "shadow");
    }

    @Test
    void recordsAnApproval() {
        assertThat(gate(APPROVES, Mode.SHADOW).allows(CACHED, INCOMING)).isTrue();

        assertDecision("approved", "sem-diferenca", "shadow");
    }

    @Test
    void shadowAllowsWhenTheVerifierFailsAndDoesNotRecordTheMessage() {
        assertThat(gate(FAILS, Mode.SHADOW).allows(CACHED, INCOMING)).isTrue();

        assertDecision("error", "none", "shadow");
        TestObservationRegistryAssert.assertThat(registry).hasSingleObservationThat().doesNotHaveError();
    }

    @Test
    void enforceAppliesTheRejection() {
        assertThat(gate(REJECTS, Mode.ENFORCE).allows(CACHED, INCOMING)).isFalse();

        assertDecision("rejected", "tempo", "enforce");
    }

    @Test
    void enforceAppliesTheApproval() {
        assertThat(gate(APPROVES, Mode.ENFORCE).allows(CACHED, INCOMING)).isTrue();

        assertDecision("approved", "sem-diferenca", "enforce");
    }

    @Test
    void enforceRejectsWhenTheVerifierFails() {
        assertThat(gate(FAILS, Mode.ENFORCE).allows(CACHED, INCOMING)).isFalse();

        assertDecision("error", "none", "enforce");
    }

    @Test
    void questionsAreHighCardinalityAndOnlyRecordedWhenAsked() {
        new ObservedCacheReuseGate(REJECTS, registry, Mode.SHADOW, true).allows(CACHED, INCOMING);

        TestObservationRegistryAssert.assertThat(registry).hasSingleObservationThat()
                .hasHighCardinalityKeyValue("semantic.cache.verifier.question.cached", CACHED)
                .hasHighCardinalityKeyValue("semantic.cache.verifier.question.incoming", INCOMING);
    }

    private CacheReuseGate gate(Verifier verifier, Mode mode) {
        return new ObservedCacheReuseGate(verifier, registry, mode, false);
    }

    private void assertDecision(String outcome, String rule, String mode) {
        TestObservationRegistryAssert.assertThat(registry)
                .hasSingleObservationThat()
                .hasNameEqualTo("semantic.cache.verifier.decision")
                .hasBeenStarted()
                .hasBeenStopped()
                .hasOnlyKeys("semantic.cache.verifier.outcome", "semantic.cache.verifier.rule",
                        "semantic.cache.verifier.mode")
                .hasLowCardinalityKeyValue("semantic.cache.verifier.outcome", outcome)
                .hasLowCardinalityKeyValue("semantic.cache.verifier.rule", rule)
                .hasLowCardinalityKeyValue("semantic.cache.verifier.mode", mode);
    }

    @Test
    void aStackOverflowInTheVerifierIsAFailureLikeAnyOther() {
        Verifier overflows = (cached, incoming) -> {
            throw new StackOverflowError();
        };

        assertThat(gate(overflows, Mode.SHADOW).allows(CACHED, INCOMING)).isTrue();
        assertDecision("error", "none", "shadow");
    }
}
