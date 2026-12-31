package io.github.marcosaalbanojunior.verifier.benchmark.review;

import java.io.BufferedReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Lê as decisões do modo sombra de um arquivo OTLP JSON com uma exportação por linha, o formato do file
 * exporter do OpenTelemetry Collector. Os nomes são os que o starter grava.
 */
final class DecisionSpans {

    static final String NAME = "semantic.cache.verifier.decision";
    static final String OUTCOME = "semantic.cache.verifier.outcome";
    static final String RULE = "semantic.cache.verifier.rule";
    static final String MODE = "semantic.cache.verifier.mode";
    static final String CACHED = "semantic.cache.verifier.question.cached";
    static final String INCOMING = "semantic.cache.verifier.question.incoming";

    private static final ObjectMapper JSON = JsonMapper.builder().build();

    private DecisionSpans() {}

    /**
     * @param decisions decisões com o texto das perguntas
     * @param withoutText decisões descartadas por não terem o texto
     * @param errors vezes em que o verificador falhou
     */
    record Read(List<Decision> decisions, int withoutText, int errors) {}

    /** Lê só o modo sombra. Um span exportado mais de uma vez conta uma vez. */
    static Read read(Reader reader) {
        List<Decision> decisions = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        int withoutText = 0;
        int errors = 0;
        int number = 0;
        for (String line : (Iterable<String>) new BufferedReader(reader).lines()::iterator) {
            number++;
            if (line.isBlank()) {
                continue;
            }
            for (JsonNode span : spans(line, number)) {
                Map<String, String> attributes = attributes(span);
                String outcome = attributes.getOrDefault(OUTCOME, "");
                if (!NAME.equals(span.path("name").asString("")) || !"shadow".equals(attributes.get(MODE))
                        || isRepeated(span, seen)) {
                    continue;
                }
                if (!outcome.equals("approved") && !outcome.equals("rejected")) {
                    errors++;
                    continue;
                }
                if (!attributes.containsKey(CACHED) || !attributes.containsKey(INCOMING)) {
                    withoutText++;
                    continue;
                }
                decisions.add(new Decision(attributes.get(CACHED), attributes.get(INCOMING),
                        outcome.equals("approved"), attributes.getOrDefault(RULE, "")));
            }
        }
        if (decisions.isEmpty() && withoutText > 0) {
            throw new ReviewException(withoutText + " decisões, todas sem o texto das perguntas. Colete com "
                    + "semantic-cache-verifier.observation.include-questions=true.");
        }
        return new Read(decisions, withoutText, errors);
    }

    private static boolean isRepeated(JsonNode span, Set<String> seen) {
        String spanId = span.path("spanId").asString("");
        return !spanId.isEmpty() && !seen.add(span.path("traceId").asString("") + "/" + spanId);
    }

    private static List<JsonNode> spans(String line, int number) {
        try {
            List<JsonNode> spans = new ArrayList<>();
            for (JsonNode resource : JSON.readTree(line).path("resourceSpans")) {
                for (JsonNode scope : resource.path("scopeSpans")) {
                    scope.path("spans").forEach(spans::add);
                }
            }
            return spans;
        } catch (JacksonException e) {
            throw new ReviewException("a linha " + number + " do arquivo de traces não é JSON");
        }
    }

    private static Map<String, String> attributes(JsonNode span) {
        Map<String, String> attributes = new HashMap<>();
        for (JsonNode attribute : span.path("attributes")) {
            JsonNode value = attribute.path("value").path("stringValue");
            if (value.isString()) {
                attributes.put(attribute.path("key").asString(""), value.asString());
            }
        }
        return attributes;
    }
}
