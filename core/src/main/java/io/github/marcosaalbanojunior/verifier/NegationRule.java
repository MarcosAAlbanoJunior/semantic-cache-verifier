package io.github.marcosaalbanojunior.verifier;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/** Recusa quando só uma das perguntas é negativa: "podem" e "não podem", "com" e "sem". */
public final class NegationRule implements Rule {

    private static final Set<String> MARKERS =
            Set.of("nao", "nunca", "jamais", "sem", "nem", "nenhum", "nenhuma", "ninguem", "nada", "tampouco");
    /** "deixar de seguir", "paro de receber". */
    private static final Pattern STOP_DOING = Pattern.compile("\\b(deix|par)(o|a|ar|e|ei|ou) de\\b");

    @Override
    public String name() {
        return "negacao";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        if (isNegative(cached) != isNegative(incoming)) {
            return Optional.of("só uma das perguntas é negativa");
        }
        return Optional.empty();
    }

    static boolean isNegative(Question question) {
        return question.tokens().stream().anyMatch(MARKERS::contains)
                || STOP_DOING.matcher(question.normalized()).find();
    }
}
