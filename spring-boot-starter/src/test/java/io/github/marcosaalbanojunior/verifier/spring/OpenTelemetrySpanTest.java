package io.github.marcosaalbanojunior.verifier.spring;

import static org.assertj.core.api.Assertions.assertThat;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import io.opentelemetry.api.common.AttributeKey;
import io.opentelemetry.sdk.testing.exporter.InMemorySpanExporter;
import io.opentelemetry.sdk.trace.SdkTracerProvider;
import io.opentelemetry.sdk.trace.data.SpanData;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Bean;

/** Uma aplicação Spring Boot com o starter e o OpenTelemetry, com os spans exportados para a memória. */
class OpenTelemetrySpanTest {

    private static final String CACHED = "Posso cancelar antes do envio?";
    private static final String INCOMING = "Posso cancelar depois do envio?";

    @Test
    void theDecisionIsAChildSpanWithoutTheQuestions() {
        List<SpanData> spans = spansOfOneDecision();

        SpanData parent = named(spans, "chat");
        SpanData decision = named(spans, "semantic.cache.verifier.decision");
        assertThat(decision.getParentSpanId()).isEqualTo(parent.getSpanId());
        assertThat(attributes(decision))
                .containsEntry("semantic.cache.verifier.outcome", "rejected")
                .containsEntry("semantic.cache.verifier.rule", "tempo")
                .containsEntry("semantic.cache.verifier.mode", "shadow");
        assertThat(decision.toString()).doesNotContain(CACHED, INCOMING);
    }

    @Test
    void theQuestionsAreInTheSpanWhenAsked() {
        List<SpanData> spans = spansOfOneDecision("--semantic-cache-verifier.observation.include-questions=true");

        assertThat(attributes(named(spans, "semantic.cache.verifier.decision")))
                .containsEntry("semantic.cache.verifier.question.cached", CACHED)
                .containsEntry("semantic.cache.verifier.question.incoming", INCOMING);
    }

    private static List<SpanData> spansOfOneDecision(String... args) {
        try (ConfigurableApplicationContext context = new SpringApplicationBuilder(Application.class)
                .web(WebApplicationType.NONE)
                .properties("management.tracing.sampling.probability=1.0",
                        "management.otlp.metrics.export.enabled=false")
                .run(args)) {
            CacheReuseGate gate = context.getBean(CacheReuseGate.class);
            Observation.createNotStarted("chat", context.getBean(ObservationRegistry.class))
                    .observe(() -> assertThat(gate.allows(CACHED, INCOMING)).isTrue());
            context.getBean(SdkTracerProvider.class).forceFlush().join(5, TimeUnit.SECONDS);
            return context.getBean(InMemorySpanExporter.class).getFinishedSpanItems();
        }
    }

    private static SpanData named(List<SpanData> spans, String name) {
        return spans.stream().filter(span -> span.getName().equals(name)).findFirst()
                .orElseThrow(() -> new AssertionError("sem o span " + name + " em " + spans));
    }

    private static Map<String, String> attributes(SpanData span) {
        return span.getAttributes().asMap().entrySet().stream()
                .collect(Collectors.toMap(e -> ((AttributeKey<?>) e.getKey()).getKey(), e -> e.getValue().toString()));
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class Application {

        @Bean
        InMemorySpanExporter spanExporter() {
            return InMemorySpanExporter.create();
        }
    }
}
