package io.github.marcosaalbanojunior.verifier.benchmark.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.github.marcosaalbanojunior.verifier.spring.DecisionAttributes;
import java.io.StringReader;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

class DecisionSpansTest {

    @Test
    void readsTheNamesTheStarterWrites() {
        assertThat(DecisionSpans.NAME).isEqualTo(DecisionAttributes.NAME);
        assertThat(DecisionSpans.OUTCOME).isEqualTo(DecisionAttributes.OUTCOME);
        assertThat(DecisionSpans.RULE).isEqualTo(DecisionAttributes.RULE);
        assertThat(DecisionSpans.MODE).isEqualTo(DecisionAttributes.MODE);
        assertThat(DecisionSpans.CACHED).isEqualTo(DecisionAttributes.CACHED_QUESTION);
        assertThat(DecisionSpans.INCOMING).isEqualTo(DecisionAttributes.INCOMING_QUESTION);
    }

    @Test
    void keepsOnlyShadowDecisionsAndSkipsErrorsAndOtherSpans() {
        String input = export(span(DecisionAttributes.NAME, "approved", "sem-diferenca", "shadow", "a", "b"),
                span("http.server.requests", "approved", "sem-diferenca", "shadow", "x", "y"),
                span(DecisionAttributes.NAME, "error", "none", "shadow", "x", "y"))
                + "\n\n" + export(span(DecisionAttributes.NAME, "rejected", "tempo", "shadow", "c", "d"),
                span(DecisionAttributes.NAME, "approved", "sem-diferenca", "enforce", "x", "y"));

        DecisionSpans.Read read = DecisionSpans.read(new StringReader(input));
        assertThat(read.decisions()).containsExactly(
                new Decision("a", "b", true, "sem-diferenca"), new Decision("c", "d", false, "tempo"));
        assertThat(read.errors()).isEqualTo(1);
    }

    @Test
    void ignoresLinesOfOtherSignals() {
        assertThat(DecisionSpans.read(new StringReader("{\"resourceMetrics\":[]}\n"
                + export(span(DecisionAttributes.NAME, "approved", "sem-diferenca", "shadow", "a", "b")))).decisions()).hasSize(1);
    }

    @Test
    void failsWhenNoDecisionHasTheQuestions() {
        String input = export(span(DecisionAttributes.NAME, "approved", "sem-diferenca", "shadow", null, null));

        assertThatThrownBy(() -> DecisionSpans.read(new StringReader(input)))
                .isInstanceOf(ReviewException.class).hasMessageContaining("include-questions");
    }

    private static String export(String... spans) {
        return "{\"resourceSpans\":[{\"scopeSpans\":[{\"spans\":[" + String.join(",", spans) + "]}]}]}";
    }

    private static String span(String name, String outcome, String rule, String mode, String cached, String incoming) {
        List<String> attributes = Stream.of(
                        new String[] {DecisionAttributes.OUTCOME, outcome}, new String[] {DecisionAttributes.RULE, rule},
                        new String[] {DecisionAttributes.MODE, mode},
                        new String[] {DecisionAttributes.CACHED_QUESTION, cached},
                        new String[] {DecisionAttributes.INCOMING_QUESTION, incoming})
                .filter(a -> a[1] != null)
                .map(a -> "{\"key\":\"%s\",\"value\":{\"stringValue\":\"%s\"}}".formatted(a[0], a[1]))
                .toList();
        return "{\"name\":\"%s\",\"attributes\":[%s]}".formatted(name,
                attributes.stream().collect(Collectors.joining(",")));
    }

    @Test
    void aSpanExportedTwiceCountsOnce() {
        String span = span(DecisionAttributes.NAME, "approved", "sem-diferenca", "shadow", "a", "b");
        String first = span.replaceFirst("\\{", "{\"traceId\":\"t\",\"spanId\":\"1\",");
        String second = span.replaceFirst("\\{", "{\"traceId\":\"t\",\"spanId\":\"2\",");

        assertThat(DecisionSpans.read(new StringReader(export(first, second) + "\n" + export(first))).decisions())
                .hasSize(2);
    }

    @Test
    void countsTheDecisionsWithoutTheQuestions() {
        String input = export(span(DecisionAttributes.NAME, "approved", "sem-diferenca", "shadow", null, null),
                span(DecisionAttributes.NAME, "approved", "sem-diferenca", "shadow", "a", "b"));

        assertThat(DecisionSpans.read(new StringReader(input)).withoutText()).isEqualTo(1);
    }
}
