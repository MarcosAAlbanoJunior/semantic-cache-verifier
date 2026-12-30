package io.github.marcosaalbanojunior.verifier;

import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Recusa quando só uma das perguntas é negativa: "podem" e "não podem", "com" e "sem". Palavras que já
 * negam contam como negação ("faltou" e "não veio", "esqueci" e "não lembro", "negada" e "não aprovada").
 */
public final class NegationRule implements Rule {

    private static final Set<String> MARKERS =
            Set.of("nao", "n", "nunca", "jamais", "sem", "nem", "nenhum", "nenhuma", "ninguem", "nada", "tampouco");
    /** "deixar de seguir", "paro de receber". */
    private static final Pattern STOP_DOING = Pattern.compile("\\b(deix|par)(o|a|ar|e|ei|ou) de\\b");
    /** Palavras que já trazem a negação. */
    private static final Pattern NEGATIVE_WORDS = Pattern.compile("\\b(?:recusad[oa]s?|negad[oa]s?"
            + "|indevid[oa]s?|indevidamente|livre de|isent[oa]s? de|impossivel|proibid[oa]s?)\\b");
    /** Fórmulas de cortesia com "não" que não negam a pergunta. */
    private static final Pattern POLITE = Pattern.compile("\\bse nao (for|fosse) (incomodo|pedir muito)\\b");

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
        String text = POLITE.matcher(question.normalized()).replaceAll(" ");
        return Question.of(text).tokens().stream().anyMatch(MARKERS::contains)
                || STOP_DOING.matcher(text).find()
                || NEGATIVE_WORDS.matcher(text).find();
    }
}
