package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class RuleBasedVerifierTest {

    private static Rule rejecting(String name) {
        return new Rule() {
            @Override
            public String name() {
                return name;
            }

            @Override
            public Optional<String> reject(Question cached, Question incoming) {
                return Optional.of("motivo de " + name);
            }
        };
    }

    private static final Rule ABSTAINS = new Rule() {
        @Override
        public String name() {
            return "abstem";
        }

        @Override
        public Optional<String> reject(Question cached, Question incoming) {
            return Optional.empty();
        }
    };

    @Test
    void approvesWhenNoRuleRejects() {
        Verdict verdict = new RuleBasedVerifier(List.of(ABSTAINS)).verify("a", "b");

        assertThat(verdict.approved()).isTrue();
        assertThat(verdict.rule()).isEqualTo(RuleBasedVerifier.NO_DIFFERENCE);
    }

    @Test
    void firstRejectingRuleDecides() {
        Verdict verdict = new RuleBasedVerifier(List.of(ABSTAINS, rejecting("primeira"), rejecting("segunda")))
                .verify("a", "b");

        assertThat(verdict.approved()).isFalse();
        assertThat(verdict.rule()).isEqualTo("primeira");
        assertThat(verdict.reason()).isEqualTo("motivo de primeira");
    }

    @Test
    void portugueseVerifierRejectsANegatedVariant() {
        Verdict verdict = RuleBasedVerifier.portuguese()
                .verify("Quais itens podem ser devolvidos?", "Quais itens não podem ser devolvidos?");

        assertThat(verdict.approved()).isFalse();
        assertThat(verdict.rule()).isEqualTo("negacao");
    }

    @Test
    void rejectsQuestionsThatAreTooLong() {
        String limit = "a".repeat(RuleBasedVerifier.MAX_LENGTH);

        assertThat(RuleBasedVerifier.portuguese().verify(limit, limit).approved()).isTrue();
        assertThat(RuleBasedVerifier.portuguese().verify(limit + "a", "a").rule()).isEqualTo("tamanho");
        assertThat(RuleBasedVerifier.portuguese().verify("a", limit + "a").rule()).isEqualTo("tamanho");
    }
}
