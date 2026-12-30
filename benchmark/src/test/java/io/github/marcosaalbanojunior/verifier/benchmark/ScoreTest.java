package io.github.marcosaalbanojunior.verifier.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import java.util.List;
import org.junit.jupiter.api.Test;

class ScoreTest {

    private static final Pair TRAP = new Pair("neg-001", "com etiqueta", "sem etiqueta", false, "negacao", "mantenedor");
    private static final Pair PARAPHRASE = new Pair("par-001", "quanto custa o frete", "qual o valor do frete", true, "parafrase", "mantenedor");

    @Test
    void trapApprovedInOneDirectionCountsAsFalseApproval() {
        Verifier approvesOnlyForward = (cached, incoming) -> cached.equals(TRAP.a())
                ? Verdict.approve("teste", "ida") : Verdict.reject("teste", "volta");

        Score score = Score.of(approvesOnlyForward, List.of(TRAP));

        assertThat(score.falseApprovals()).isEqualTo(1);
        assertThat(score.traps()).isEqualTo(1);
        assertThat(score.falseApprovalsIn("negacao")).isEqualTo(1);
    }

    @Test
    void paraphraseIsKeptOnlyWhenBothDirectionsApprove() {
        Verifier approvesOnlyForward = (cached, incoming) -> cached.equals(PARAPHRASE.a())
                ? Verdict.approve("teste", "ida") : Verdict.reject("teste", "volta");
        Verifier approvesAll = (cached, incoming) -> Verdict.approve("teste", "sempre");

        assertThat(Score.of(approvesOnlyForward, List.of(PARAPHRASE)).keptParaphrases()).isZero();
        assertThat(Score.of(approvesAll, List.of(PARAPHRASE)).keptParaphrases()).isEqualTo(1);
        assertThat(Score.of(approvesAll, List.of(PARAPHRASE)).paraphrases()).isEqualTo(1);
    }

    @Test
    void categoryWithoutErrorsReportsZeroOfItsTotal() {
        Verifier rejectsAll = (cached, incoming) -> Verdict.reject("teste", "nunca");

        Score score = Score.of(rejectsAll, List.of(TRAP, PARAPHRASE));

        assertThat(score.falseApprovalsIn("negacao")).isZero();
        assertThat(score.trapsIn("negacao")).isEqualTo(1);
        assertThat(score.trapsIn("tempo")).isZero();
    }
}
