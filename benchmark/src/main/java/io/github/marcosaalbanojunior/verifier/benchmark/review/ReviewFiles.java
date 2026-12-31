package io.github.marcosaalbanojunior.verifier.benchmark.review;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

/**
 * Os dois arquivos de uma amostra: {@code revisao.jsonl}, que a pessoa preenche sem ver a decisão, e
 * {@code gabarito.jsonl}, com a decisão do verificador.
 */
final class ReviewFiles {

    static final String REVIEW = "revisao.jsonl";
    static final String KEY = "gabarito.jsonl";

    private static final ObjectMapper JSON = JsonMapper.builder().build();

    private ReviewFiles() {}

    static void write(Path folder, Sample sample) {
        List<String> review = new ArrayList<>();
        List<String> key = new ArrayList<>();
        for (Sample.Item item : sample.items()) {
            ObjectNode question = JSON.createObjectNode();
            question.put("id", item.id()).put("guardada", item.decision().cached())
                    .put("nova", item.decision().incoming()).putNull("reaproveitar");
            review.add(JSON.writeValueAsString(question));
            ObjectNode decision = JSON.createObjectNode();
            decision.put("id", item.id()).put("aprovada", item.decision().approved())
                    .put("regra", item.decision().rule());
            key.add(JSON.writeValueAsString(decision));
        }
        try {
            refuseGitRepository(folder, "a pasta de saída");
            for (String name : List.of(REVIEW, KEY)) {
                if (Files.exists(folder.resolve(name))) {
                    throw new ReviewException(folder.resolve(name) + " já existe. Use outra pasta.");
                }
            }
            Files.createDirectories(folder);
            Files.write(folder.resolve(REVIEW), review, StandardOpenOption.CREATE_NEW);
            Files.write(folder.resolve(KEY), key, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("não consegui gravar em " + folder, e);
        }
    }

    /** Decisão do verificador por id. */
    static Map<String, Boolean> readKey(Path folder) {
        return read(folder.resolve(KEY), "aprovada");
    }

    /** Resposta de quem revisou por id. Falta de resposta é erro. */
    static Map<String, Boolean> readReview(Path folder) {
        return read(folder.resolve(REVIEW), "reaproveitar");
    }

    /** Pares de uma amostra anterior. */
    static Set<Decision.Pair> readPairs(Path folder) {
        Path file = folder.resolve(REVIEW);
        try {
            return Files.readAllLines(file).stream().filter(line -> !line.isBlank()).map(JSON::readTree)
                    .map(node -> new Decision(node.required("guardada").asString(), node.required("nova").asString(),
                            true, "").pair())
                    .collect(Collectors.toSet());
        } catch (JacksonException e) {
            throw new ReviewException(file + " não é um arquivo de revisão");
        } catch (IOException e) {
            throw new ReviewException("não consegui ler " + file);
        }
    }

    private static Map<String, Boolean> read(Path file, String field) {
        Map<String, Boolean> answers = new LinkedHashMap<>();
        List<String> missing = new ArrayList<>();
        try {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) {
                    continue;
                }
                JsonNode node = JSON.readTree(line);
                String id = node.path("id").asString("");
                JsonNode answer = node.path(field);
                if (!answer.isBoolean()) {
                    missing.add(id);
                } else if (answers.put(id, answer.booleanValue()) != null) {
                    throw new ReviewException("id repetido em " + file.getFileName() + ": " + id);
                }
            }
        } catch (JacksonException e) {
            throw new ReviewException(file.getFileName() + " tem uma linha que não é JSON");
        } catch (IOException e) {
            throw new ReviewException("não consegui ler " + file);
        }
        if (!missing.isEmpty()) {
            throw new ReviewException("faltam " + missing.size() + " respostas true ou false em \"" + field + "\" de "
                    + file.getFileName() + ", a começar por " + missing.getFirst());
        }
        return answers;
    }

    /** Perguntas reais nunca entram num repositório (CONTRIBUTING.md). */
    static void refuseGitRepository(Path path, String what) throws IOException {
        Path existing = path.toAbsolutePath().normalize();
        while (!Files.exists(existing)) {
            existing = existing.getParent();
        }
        for (Path parent = existing.toRealPath(); parent != null; parent = parent.getParent()) {
            if (Files.exists(parent.resolve(".git"))) {
                throw new ReviewException(what + " fica dentro de um repositório Git. Perguntas reais ficam fora: "
                        + "use outro lugar.");
            }
        }
    }
}
