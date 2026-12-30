package io.github.marcosaalbanojunior.verifier.benchmark;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.StringReader;
import java.util.List;
import org.junit.jupiter.api.Test;

class PairsFileTest {

    @Test
    void readsOnePairPerLineAndSkipsBlankLines() {
        String jsonl = """
                {"id": "neg-001", "a": "Posso?", "b": "Não posso?", "reaproveitar": false, "categoria": "negacao", "origem": "mantenedor"}

                {"id": "par-001", "a": "Qual o frete?", "b": "Quanto custa o frete?", "reaproveitar": true, "categoria": "parafrase", "origem": "contribuicao", "perfil": "banco"}
                """;

        List<Pair> pairs = PairsFile.read(new StringReader(jsonl));

        assertThat(pairs).containsExactly(
                new Pair("neg-001", "Posso?", "Não posso?", false, "negacao", "mantenedor"),
                new Pair("par-001", "Qual o frete?", "Quanto custa o frete?", true, "parafrase", "contribuicao", "banco"));
    }
}
