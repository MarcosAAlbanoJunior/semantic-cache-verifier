package io.github.marcosaalbanojunior.verifier.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.marcosaalbanojunior.verifier.Verdict;
import java.util.List;
import org.junit.jupiter.api.Test;

class TableTest {

    @Test
    void rendersOneMarkdownRowPerVerifierWithTheFixedCategoryColumns() {
        List<Pair> pairs = List.of(
                new Pair("neg-001", "x", "não x", false, "negacao", "mantenedor"),
                new Pair("tem-001", "antes", "depois", false, "tempo", "mantenedor"),
                new Pair("par-001", "y", "y?", true, "parafrase", "mantenedor"));
        Score score = Score.of((c, i) -> Verdict.approve("teste", "sempre"), pairs);

        String row = Table.row("sempre-aprova", score);

        assertThat(Table.header()).startsWith("| Verificador | Falsas aprovações | Paráfrases mantidas | negacao | tempo |");
        assertThat(row).isEqualTo("| sempre-aprova | 2/2 | 1/1 | 1/1 | 1/1 | 0/0 | 0/0 | 0/0 | 0/0 |");
    }
}
