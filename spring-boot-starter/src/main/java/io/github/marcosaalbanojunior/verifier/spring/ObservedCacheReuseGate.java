package io.github.marcosaalbanojunior.verifier.spring;

import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Gate em modo sombra: registra a decisão do verificador e sempre deixa usar a resposta guardada. */
final class ObservedCacheReuseGate implements CacheReuseGate {

    private static final Logger LOG = LoggerFactory.getLogger(ObservedCacheReuseGate.class);

    private final Verifier verifier;
    private final ObservationRegistry registry;

    ObservedCacheReuseGate(Verifier verifier, ObservationRegistry registry) {
        this.verifier = verifier;
        this.registry = registry;
    }

    @Override
    public boolean allows(String cached, String incoming) {
        Observation observation = Observation.createNotStarted(DecisionAttributes.NAME, registry)
                .lowCardinalityKeyValue(DecisionAttributes.MODE, "shadow")
                .start();
        try {
            Verdict verdict = verifier.verify(cached, incoming);
            record(observation, verdict.approved() ? "approved" : "rejected", verdict.rule());
        } catch (RuntimeException e) {
            // Só a classe: a mensagem da exceção pode conter o texto das perguntas.
            LOG.warn("O verificador falhou com {}", e.getClass().getName());
            record(observation, "error", "none");
        } finally {
            observation.stop();
        }
        return true;
    }

    private static void record(Observation observation, String outcome, String rule) {
        observation.lowCardinalityKeyValue(DecisionAttributes.OUTCOME, outcome)
                .lowCardinalityKeyValue(DecisionAttributes.RULE, rule);
    }
}
