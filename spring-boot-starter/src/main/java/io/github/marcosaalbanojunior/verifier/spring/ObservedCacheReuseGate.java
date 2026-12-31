package io.github.marcosaalbanojunior.verifier.spring;

import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Registra a decisão do verificador e a aplica só no modo {@link Mode#ENFORCE}. */
final class ObservedCacheReuseGate implements CacheReuseGate {

    private static final Logger LOG = LoggerFactory.getLogger(ObservedCacheReuseGate.class);

    private final Verifier verifier;
    private final ObservationRegistry registry;
    private final Mode mode;
    private final boolean includeQuestions;

    ObservedCacheReuseGate(Verifier verifier, ObservationRegistry registry, Mode mode, boolean includeQuestions) {
        this.verifier = verifier;
        this.registry = registry;
        this.mode = mode;
        this.includeQuestions = includeQuestions;
    }

    @Override
    public boolean allows(String cached, String incoming) {
        Observation observation = Observation.createNotStarted(DecisionAttributes.NAME, registry)
                .lowCardinalityKeyValue(DecisionAttributes.MODE, mode.name().toLowerCase(Locale.ROOT))
                .start();
        if (includeQuestions) {
            observation.highCardinalityKeyValue(DecisionAttributes.CACHED_QUESTION, String.valueOf(cached))
                    .highCardinalityKeyValue(DecisionAttributes.INCOMING_QUESTION, String.valueOf(incoming));
        }
        boolean approved = false;
        try {
            Verdict verdict = verifier.verify(cached, incoming);
            approved = verdict.approved();
            record(observation, approved ? "approved" : "rejected", verdict.rule());
        } catch (RuntimeException | StackOverflowError e) {
            // Só a classe: a mensagem da exceção pode conter o texto das perguntas.
            LOG.warn("O verificador falhou com {}", e.getClass().getName());
            record(observation, "error", "none");
        } finally {
            observation.stop();
        }
        return mode == Mode.SHADOW || approved;
    }

    private static void record(Observation observation, String outcome, String rule) {
        observation.lowCardinalityKeyValue(DecisionAttributes.OUTCOME, outcome)
                .lowCardinalityKeyValue(DecisionAttributes.RULE, rule);
    }
}
