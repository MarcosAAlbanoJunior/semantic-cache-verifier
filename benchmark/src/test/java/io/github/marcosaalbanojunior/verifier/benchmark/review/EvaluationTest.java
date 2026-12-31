package io.github.marcosaalbanojunior.verifier.benchmark.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.within;

import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class EvaluationTest {

    /** Os valores da tabela do ADR-0004. */
    @ParameterizedTest
    @CsvSource({"0, 0.030, true", "1, 0.047, true", "2, 0.062, true", "3, 0.076, false"})
    void appliesTheLimit(int falseApprovals, double upperBound, boolean passed) {
        Evaluation evaluation = evaluate(100, falseApprovals, 50, 5);

        assertThat(evaluation).isEqualTo(new Evaluation(100, falseApprovals, 50, 5));
        assertThat(evaluation.upperBound()).isCloseTo(upperBound, within(0.0005));
        assertThat(evaluation.passed()).isEqualTo(passed);
    }

    @Test
    void theUpperBoundIsOneWhenEverythingIsWrong() {
        assertThat(evaluate(100, 100, 0, 0).upperBound()).isEqualTo(1.0);
    }

    @Test
    void failsWhenTheReviewAndTheKeyDoNotMatch() {
        assertThatThrownBy(() -> Evaluation.of(Map.of("r001", true), Map.of("r002", true)))
                .isInstanceOf(ReviewException.class);
    }

    @Test
    void failsWhenTheKeyDoesNotHave100Approvals() {
        assertThatThrownBy(() -> evaluate(40, 0, 50, 0)).isInstanceOf(ReviewException.class);
    }

    private static Evaluation evaluate(int approvals, int falseApprovals, int rejections, int lost) {
        Map<String, Boolean> key = new LinkedHashMap<>();
        Map<String, Boolean> review = new LinkedHashMap<>();
        for (int i = 0; i < approvals; i++) {
            key.put("a" + i, true);
            review.put("a" + i, i >= falseApprovals);
        }
        for (int i = 0; i < rejections; i++) {
            key.put("r" + i, false);
            review.put("r" + i, i < lost);
        }
        return Evaluation.of(key, review);
    }
}
