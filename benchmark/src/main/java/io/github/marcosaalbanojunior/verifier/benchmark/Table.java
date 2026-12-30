package io.github.marcosaalbanojunior.verifier.benchmark;

import java.util.List;
import java.util.stream.Collectors;

/** Tabela de resultados em Markdown, com as categorias de armadilha numa ordem fixa. */
public final class Table {

    public static final List<String> TRAP_CATEGORIES =
            List.of("negacao", "tempo", "acao_oposta", "numero_data", "troca_termo", "outra");

    private Table() {}

    public static String header() {
        String categories = String.join(" | ", TRAP_CATEGORIES);
        String separator = TRAP_CATEGORIES.stream().map(c -> "---").collect(Collectors.joining("|"));
        return "| Verificador | Falsas aprovações | Paráfrases mantidas | " + categories + " |\n"
                + "|---|---|---|" + separator + "|";
    }

    public static String row(String verifierName, Score score) {
        String categories = TRAP_CATEGORIES.stream()
                .map(c -> score.falseApprovalsIn(c) + "/" + score.trapsIn(c))
                .collect(Collectors.joining(" | "));
        return "| " + verifierName + " | " + score.falseApprovals() + "/" + score.traps() + " | "
                + score.keptParaphrases() + "/" + score.paraphrases() + " | " + categories + " |";
    }
}
