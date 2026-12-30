package io.github.marcosaalbanojunior.verifier;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Recusa quando as perguntas são iguais palavra por palavra, menos um trecho curto no meio ou no fim:
 * "entregam em hospital?" e "entregam em hotel?", "internet por fibra" e "internet via rádio". Quem
 * reescreve uma pergunta com o mesmo sentido costuma mexer em mais coisa; quem troca uma palavra só
 * costuma trocar o assunto. O começo da pergunta fica de fora ("Como alterar" e "Como mudo"), assim como
 * trechos feitos só de palavras de enquadramento ("tem", "vem com", "está").
 */
public final class SingleSwapRule implements Rule {

    /** Tamanho máximo do trecho trocado, em palavras, em cada pergunta. */
    private static final int MAX_SPAN = 2;
    /** Palavras do começo que ficam de fora: costumam ser o verbo da pergunta. */
    private static final int SKIP_START = 2;
    private static final int MIN_WORDS = 3;

    private static final Map<String, String> SPELLING = Map.of("pra", "para", "pro", "para", "ta", "esta", "tah",
            "esta", "vcs", "voces", "vc", "voce", "q", "que", "pq", "porque", "n", "nao");
    private static final Set<String> FRAME = Set.of("como", "onde", "qual", "quais", "quero", "queria", "posso",
            "consigo", "da", "tem", "vem", "com", "esta", "estao", "ficou", "chegou", "foi", "e", "sao", "ja",
            "tao", "muito", "vai", "voces", "aceitam", "aceita", "existe", "ha");

    @Override
    public String name() {
        return "troca-pontual";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        List<String> a = spelled(cached);
        List<String> b = spelled(incoming);
        if (a.size() < MIN_WORDS || b.size() < MIN_WORDS) {
            return Optional.empty();
        }
        int prefix = 0;
        while (prefix < a.size() && prefix < b.size() && a.get(prefix).equals(b.get(prefix))) {
            prefix++;
        }
        int suffix = 0;
        while (suffix < a.size() - prefix && suffix < b.size() - prefix
                && a.get(a.size() - 1 - suffix).equals(b.get(b.size() - 1 - suffix))) {
            suffix++;
        }
        List<String> spanA = a.subList(prefix, a.size() - suffix);
        List<String> spanB = b.subList(prefix, b.size() - suffix);
        if (prefix >= SKIP_START && !spanA.isEmpty() && !spanB.isEmpty() && spanA.size() <= MAX_SPAN
                && spanB.size() <= MAX_SPAN && hasContent(spanA) && hasContent(spanB)) {
            return Optional.of("as perguntas só diferem por um termo trocado");
        }
        return Optional.empty();
    }

    private static List<String> spelled(Question question) {
        return question.tokens().stream().map(t -> SPELLING.getOrDefault(t, t)).toList();
    }

    private static boolean hasContent(List<String> span) {
        Set<String> words = new HashSet<>(span);
        words.removeAll(FRAME);
        return !words.isEmpty();
    }
}
