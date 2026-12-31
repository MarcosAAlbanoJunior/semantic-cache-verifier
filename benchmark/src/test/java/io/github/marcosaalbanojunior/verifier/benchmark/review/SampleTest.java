package io.github.marcosaalbanojunior.verifier.benchmark.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class SampleTest {

    @Test
    void draws100ApprovalsAnd50Rejections() {
        Sample sample = Sample.draw(decisions(300, 200), Set.of(), 7);

        assertThat(sample.items()).hasSize(150).extracting(Sample.Item::id).doesNotHaveDuplicates();
        assertThat(sample.items()).extracting(Sample.Item::decision).doesNotHaveDuplicates()
                .filteredOn(Decision::approved).hasSize(100);
    }

    @Test
    void theSameSeedDrawsTheSameSample() {
        List<Decision> decisions = decisions(300, 200);

        assertThat(Sample.draw(decisions, Set.of(), 7)).isEqualTo(Sample.draw(decisions, Set.of(), 7))
                .isNotEqualTo(Sample.draw(decisions, Set.of(), 8));
    }

    @Test
    void theOrderDoesNotRevealTheDecision() {
        List<Boolean> order = Sample.draw(decisions(300, 200), Set.of(), 7).items().stream()
                .map(item -> item.decision().approved()).toList();

        assertThat(order.subList(0, 75)).contains(true, false);
        assertThat(order.subList(75, 150)).contains(true, false);
    }

    @Test
    void leavesOutQuestionsThatAreIdenticalOnceNormalized() {
        List<Decision> decisions = decisions(100, 50);
        decisions.add(new Decision("Qual é o prazo?", "qual e o prazo", true, "sem-diferenca"));

        assertThat(Sample.draw(decisions, Set.of(), 7).items()).extracting(item -> item.decision().cached())
                .doesNotContain("Qual é o prazo?");
    }

    @Test
    void failsWithFewerThan100Approvals() {
        assertThatThrownBy(() -> Sample.draw(decisions(99, 200), Set.of(), 7))
                .isInstanceOf(ReviewException.class).hasMessageContaining("99").hasMessageContaining("100");
    }

    @Test
    void acceptsFewerRejectionsBecauseTheyDoNotDecide() {
        assertThat(Sample.draw(decisions(100, 3), Set.of(), 7).items()).hasSize(103);
    }

    private static List<Decision> decisions(int approvals, int rejections) {
        List<Decision> decisions = new ArrayList<>();
        for (int i = 0; i < approvals; i++) {
            decisions.add(new Decision("aprovada " + i, "nova " + i, true, "sem-diferenca"));
        }
        for (int i = 0; i < rejections; i++) {
            decisions.add(new Decision("recusada " + i, "nova " + i, false, "tempo"));
        }
        return decisions;
    }

    @Test
    void leavesOutPairsOfPreviousSamples() {
        Set<Decision.Pair> reviewed = Set.of(new Decision("APROVADA 0?", "nova 0", true, "").pair());

        assertThat(Sample.draw(decisions(101, 0), reviewed, 7).items())
                .extracting(item -> item.decision().cached()).hasSize(100).doesNotContain("aprovada 0");
        assertThatThrownBy(() -> Sample.draw(decisions(100, 0), reviewed, 7)).isInstanceOf(ReviewException.class);
    }

    @Test
    void countsDistinctPairs() {
        List<Decision> decisions = decisions(1, 0);
        decisions.addAll(Collections.nCopies(99, new Decision("popular", "nova", true, "sem-diferenca")));

        assertThat(Sample.draw(decisions, Set.of(), 7).distinctPairs()).isEqualTo(2);
    }
}
