package io.github.marcosaalbanojunior.verifier.benchmark;

import io.github.marcosaalbanojunior.verifier.Verifier;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Contagem de um verificador num conjunto de pares. O verificador é chamado nos dois sentidos: uma
 * armadilha é falsa aprovação se qualquer sentido aprovar; uma paráfrase só é mantida se os dois
 * aprovarem.
 */
public final class Score {

    private final Map<String, Integer> trapsByCategory = new HashMap<>();
    private final Map<String, Integer> falseApprovalsByCategory = new HashMap<>();
    private final List<Pair> falseApprovals = new java.util.ArrayList<>();
    private final List<Pair> lostParaphrases = new java.util.ArrayList<>();
    private int paraphrases;
    private int keptParaphrases;

    private Score() {}

    public static Score of(Verifier verifier, List<Pair> pairs) {
        Score score = new Score();
        for (Pair pair : pairs) {
            boolean forward = verifier.verify(pair.a(), pair.b()).approved();
            boolean backward = verifier.verify(pair.b(), pair.a()).approved();
            if (pair.reuse()) {
                score.paraphrases++;
                if (forward && backward) {
                    score.keptParaphrases++;
                } else {
                    score.lostParaphrases.add(pair);
                }
            } else {
                score.trapsByCategory.merge(pair.category(), 1, Integer::sum);
                if (forward || backward) {
                    score.falseApprovalsByCategory.merge(pair.category(), 1, Integer::sum);
                    score.falseApprovals.add(pair);
                }
            }
        }
        return score;
    }

    public int traps() {
        return trapsByCategory.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int falseApprovals() {
        return falseApprovals.size();
    }

    public int trapsIn(String category) {
        return trapsByCategory.getOrDefault(category, 0);
    }

    public int falseApprovalsIn(String category) {
        return falseApprovalsByCategory.getOrDefault(category, 0);
    }

    public int paraphrases() {
        return paraphrases;
    }

    public int keptParaphrases() {
        return keptParaphrases;
    }

    /** Armadilhas aprovadas, para quem ajusta as regras ler os erros. */
    public List<Pair> falseApprovalPairs() {
        return List.copyOf(falseApprovals);
    }

    /** Paráfrases rejeitadas em algum sentido. */
    public List<Pair> lostParaphrasePairs() {
        return List.copyOf(lostParaphrases);
    }
}
