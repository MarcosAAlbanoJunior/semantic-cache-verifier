package io.github.marcosaalbanojunior.verifier;

import java.util.Objects;

/**
 * Resultado de uma verificação: aprovada ou rejeitada, com a regra que decidiu e o motivo.
 *
 * @param approved se a resposta guardada pode ser reaproveitada
 * @param rule nome da regra que decidiu
 * @param reason explicação curta, sem repetir o texto das perguntas
 */
public record Verdict(boolean approved, String rule, String reason) {

    public Verdict {
        Objects.requireNonNull(rule, "rule");
        Objects.requireNonNull(reason, "reason");
    }

    public static Verdict approve(String rule, String reason) {
        return new Verdict(true, rule, reason);
    }

    public static Verdict reject(String rule, String reason) {
        return new Verdict(false, rule, reason);
    }
}
