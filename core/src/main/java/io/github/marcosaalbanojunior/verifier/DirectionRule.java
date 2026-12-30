package io.github.marcosaalbanojunior.verifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recusa quando as perguntas falam do mesmo movimento em sentidos opostos: "do plano pós-pago para o
 * Controle" e "do Controle para o pós-pago", "da poupança para a conta" e "da conta para a poupança".
 */
public final class DirectionRule implements Rule {

    private record Direction(Set<String> from, Set<String> to) {}

    private static final Pattern DIRECTION = Pattern.compile(
            "\\b(?:de|do|da|dos|das) ((?:[\\p{L}\\d-]+ ){0,1}[\\p{L}\\d-]+) (?:para|pro|pra|pros|pras) (?:o |a |os |as )?"
                    + "((?:[\\p{L}\\d-]+ ){0,1}[\\p{L}\\d-]+)\\b");
    private static final Set<String> FILLER = Set.of("o", "a", "os", "as", "meu", "minha", "um", "uma", "plano",
            "cartao", "conta", "frete");

    @Override
    public String name() {
        return "direcao";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        for (Direction a : directions(cached)) {
            for (Direction b : directions(incoming)) {
                if (overlaps(a.from(), b.to()) && overlaps(a.to(), b.from())) {
                    return Optional.of("as perguntas falam do mesmo movimento em sentidos opostos");
                }
            }
        }
        return Optional.empty();
    }

    static List<Direction> directions(Question question) {
        List<Direction> directions = new ArrayList<>();
        Matcher matcher = DIRECTION.matcher(question.normalized());
        while (matcher.find()) {
            directions.add(new Direction(words(matcher.group(1)), words(matcher.group(2))));
        }
        return directions;
    }

    /** As palavras do trecho, sem as genéricas: em "do plano Gold" o que importa é "gold". */
    private static Set<String> words(String part) {
        Set<String> words = new TreeSet<>(List.of(part.split(" ")));
        words.removeAll(FILLER);
        return words;
    }

    private static boolean overlaps(Set<String> x, Set<String> y) {
        return x.stream().anyMatch(y::contains);
    }
}
