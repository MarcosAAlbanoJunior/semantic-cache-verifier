package io.github.marcosaalbanojunior.verifier.benchmark;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** Lê os pares de um arquivo JSONL do dataset. */
public final class PairsFile {

    private static final ObjectMapper JSON = JsonMapper.builder().build();

    private PairsFile() {}

    public static List<Pair> read(Path path) {
        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return read(reader);
        } catch (IOException e) {
            throw new UncheckedIOException("não consegui ler " + path, e);
        }
    }

    static List<Pair> read(Reader reader) {
        List<Pair> pairs = new ArrayList<>();
        new BufferedReader(reader).lines().filter(line -> !line.isBlank()).forEach(line -> {
            JsonNode node = JSON.readTree(line);
            pairs.add(new Pair(
                    node.required("id").asString(),
                    node.required("a").asString(),
                    node.required("b").asString(),
                    node.required("reaproveitar").asBoolean(),
                    node.required("categoria").asString(),
                    node.required("origem").asString(),
                    node.has("perfil") ? node.get("perfil").asString() : ""));
        });
        return pairs;
    }
}
