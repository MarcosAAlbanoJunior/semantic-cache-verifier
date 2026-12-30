package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;

class VerdictTest {

    @Test
    void approvalCarriesTheRuleThatDecided() {
        Verdict verdict = Verdict.approve("sem-diferenca", "nenhuma regra encontrou diferença");

        assertThat(verdict.approved()).isTrue();
        assertThat(verdict.rule()).isEqualTo("sem-diferenca");
    }

    @Test
    void rejectionCarriesTheRuleThatDecided() {
        Verdict verdict = Verdict.reject("negacao", "só uma das perguntas está negada");

        assertThat(verdict.approved()).isFalse();
        assertThat(verdict.reason()).isEqualTo("só uma das perguntas está negada");
    }

    @Test
    void ruleIsRequired() {
        assertThatNullPointerException().isThrownBy(() -> Verdict.reject(null, "motivo"));
    }
}
