package io.github.marcosaalbanojunior.verifier.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Confere a forma do dataset, sem olhar o que os verificadores fazem com ele. */
class DatasetTest {

    private static final Path DATA = Path.of("dados");
    private static final Set<String> CATEGORIES =
            Set.of("negacao", "tempo", "acao_oposta", "numero_data", "troca_termo", "parafrase");

    private final List<Pair> development = PairsFile.read(DATA.resolve("desenvolvimento.jsonl"));
    private final List<Pair> finalTest = PairsFile.read(DATA.resolve("teste-final.jsonl"));
    private final List<Pair> blind = PairsFile.read(DATA.resolve("cego-desenvolvimento.jsonl"));

    @Test
    void idsAreUniqueAcrossAllFiles() {
        List<Pair> all = new ArrayList<>(development);
        all.addAll(finalTest);
        all.addAll(blind);

        assertThat(all).extracting(Pair::id).doesNotHaveDuplicates();
    }

    @Test
    void onlyParaphrasesAreReusable() {
        List<Pair> all = new ArrayList<>(development);
        all.addAll(finalTest);

        assertThat(all).allSatisfy(pair -> {
            assertThat(pair.category()).isIn(CATEGORIES);
            assertThat(pair.reuse()).isEqualTo(pair.category().equals("parafrase"));
            assertThat(pair.origin()).isIn("mantenedor", "contribuicao", "ia");
        });
    }

    @Test
    void blindPairsAreMarkedAsSuch() {
        assertThat(blind).hasSize(511).allSatisfy(pair -> {
            assertThat(pair.origin()).isEqualTo("ia-cega");
            assertThat(pair.profile()).isNotEmpty();
            assertThat(pair.reuse()).isEqualTo(pair.category().equals("parafrase"));
        });
    }

    @Test
    void finalTestHoldsAboutThirtyPercentOfEachCategory() {
        Map<String, Long> dev = countByCategory(development);
        Map<String, Long> test = countByCategory(finalTest);

        for (String category : CATEGORIES) {
            double share = (double) test.getOrDefault(category, 0L)
                    / (test.getOrDefault(category, 0L) + dev.getOrDefault(category, 0L));
            assertThat(share).as(category).isBetween(0.25, 0.35);
        }
    }

    private static Map<String, Long> countByCategory(List<Pair> pairs) {
        return pairs.stream().collect(Collectors.groupingBy(Pair::category, Collectors.counting()));
    }
}
