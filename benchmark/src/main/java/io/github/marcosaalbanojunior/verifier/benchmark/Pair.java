package io.github.marcosaalbanojunior.verifier.benchmark;

/** Um par do dataset: se a resposta de {@code a} pode ser reaproveitada para {@code b}. */
public record Pair(String id, String a, String b, boolean reuse, String category, String origin, String profile) {

    /** Par sem perfil de quem escreveu. */
    public Pair(String id, String a, String b, boolean reuse, String category, String origin) {
        this(id, a, b, reuse, category, origin, "");
    }
}
