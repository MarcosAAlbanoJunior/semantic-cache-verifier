package io.github.marcosaalbanojunior.verifier.benchmark;

import io.github.marcosaalbanojunior.verifier.RuleBasedVerifier;
import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Imprime a tabela de resultados. Sem argumentos, usa o conjunto de desenvolvimento.
 *
 * <ul>
 *   <li>{@code --teste-final}: usa o conjunto de teste final, só para medir critério de saída.
 *   <li>{@code --erros}: lista os pares errados de cada verificador, em vez da tabela.
 *   <li>{@code --sem-cabecalho}: omite o cabeçalho, para juntar com outras linhas.
 *   <li>{@code --dados <pasta>}: pasta dos arquivos JSONL (padrão {@code benchmark/dados}).
 * </ul>
 */
public final class Main {

    private Main() {}

    static Map<String, Verifier> verifiers() {
        Map<String, Verifier> verifiers = new LinkedHashMap<>();
        verifiers.put("sem verificação", (cached, incoming) -> Verdict.approve("sem-verificacao", "aprova tudo"));
        verifiers.put("regras", RuleBasedVerifier.portuguese());
        return verifiers;
    }

    public static void main(String[] args) {
        List<String> options = List.of(args);
        Path data = Path.of("benchmark", "dados");
        int dataIndex = options.indexOf("--dados");
        if (dataIndex >= 0) {
            data = Path.of(options.get(dataIndex + 1));
        }
        String file = options.contains("--teste-final") ? "teste-final.jsonl" : "desenvolvimento.jsonl";
        List<Pair> pairs = PairsFile.read(data.resolve(file));

        if (!options.contains("--sem-cabecalho") && !options.contains("--erros")) {
            System.out.println(Table.header());
        }
        verifiers().forEach((name, verifier) -> {
            Score score = Score.of(verifier, pairs);
            if (options.contains("--erros")) {
                System.out.println("## " + name);
                score.falseApprovalPairs().forEach(p -> System.out.println("falsa aprovação " + p.id() + ": " + p.a() + " | " + p.b()));
                score.lostParaphrasePairs().forEach(p -> System.out.println("paráfrase perdida " + p.id() + ": " + p.a() + " | " + p.b()));
            } else {
                System.out.println(Table.row(name, score));
            }
        });
    }
}
