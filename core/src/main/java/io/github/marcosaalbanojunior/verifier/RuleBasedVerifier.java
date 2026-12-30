package io.github.marcosaalbanojunior.verifier;

import java.util.List;
import java.util.Optional;

/**
 * Verificador determinístico: aplica as regras em ordem e a primeira que recusar decide. Se nenhuma
 * recusar, aprova. Pelo ADR-0002, cada regra prefere recusar na dúvida.
 */
public final class RuleBasedVerifier implements Verifier {

    /** Nome da "regra" de uma aprovação: nenhuma regra viu diferença. */
    public static final String NO_DIFFERENCE = "sem-diferenca";

    private final List<Rule> rules;

    public RuleBasedVerifier(List<Rule> rules) {
        this.rules = List.copyOf(rules);
    }

    /** As regras para português do Brasil, na ordem em que rodam. */
    public static RuleBasedVerifier portuguese() {
        return new RuleBasedVerifier(List.of(new NegationRule(), new TemporalRule(), new OppositeActionRule(),
                new DirectionRule(), new NumberRule(), new TermSwapRule(), new ExtraConditionRule(),
                new SingleSwapRule()));
    }

    @Override
    public Verdict verify(String cached, String incoming) {
        Question a = Question.of(cached);
        Question b = Question.of(incoming);
        for (Rule rule : rules) {
            Optional<String> reason = rule.reject(a, b);
            if (reason.isPresent()) {
                return Verdict.reject(rule.name(), reason.get());
            }
        }
        return Verdict.approve(NO_DIFFERENCE, "nenhuma regra viu diferença");
    }

    public List<Rule> rules() {
        return rules;
    }
}
