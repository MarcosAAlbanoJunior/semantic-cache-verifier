package io.github.marcosaalbanojunior.verifier.benchmark.review;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** As decisões sorteadas para uma pessoa revisar, conforme o ADR-0004. */
record Sample(List<Item> items) {

    static final int APPROVALS = 100;
    static final int REJECTIONS = 50;

    /** O id segue a ordem embaralhada, para não dar pista da decisão. */
    record Item(String id, Decision decision) {}

    /**
     * Sorteia aprovações e recusas e embaralha tudo. Faltar recusa não impede: elas não reprovam.
     *
     * @param alreadyReviewed pares de amostras anteriores, que não servem para medir de novo
     */
    static Sample draw(List<Decision> decisions, Set<Decision.Pair> alreadyReviewed, long seed) {
        Random random = new Random(seed);
        List<Decision> approvals = candidates(decisions, alreadyReviewed, true);
        List<Decision> rejections = candidates(decisions, alreadyReviewed, false);
        if (approvals.size() < APPROVALS) {
            throw new ReviewException("só há " + approvals.size() + " aprovações com perguntas diferentes e ainda não"
                    + " revisadas, e a amostra precisa de " + APPROVALS + ". Colete mais decisões.");
        }
        Collections.shuffle(approvals, random);
        Collections.shuffle(rejections, random);
        List<Decision> drawn = new ArrayList<>(approvals.subList(0, APPROVALS));
        drawn.addAll(rejections.subList(0, Math.min(REJECTIONS, rejections.size())));
        Collections.shuffle(drawn, random);
        return new Sample(IntStream.range(0, drawn.size())
                .mapToObj(i -> new Item("r%03d".formatted(i + 1), drawn.get(i)))
                .toList());
    }

    /** Um par muito repetido no tráfego pode ser sorteado mais de uma vez: a medida é por decisão. */
    long distinctPairs() {
        return items.stream().map(item -> item.decision().pair()).distinct().count();
    }

    private static List<Decision> candidates(List<Decision> decisions, Set<Decision.Pair> alreadyReviewed,
            boolean approved) {
        return decisions.stream()
                .filter(d -> d.approved() == approved)
                .filter(d -> !d.pair().isIdentical() && !alreadyReviewed.contains(d.pair()))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
