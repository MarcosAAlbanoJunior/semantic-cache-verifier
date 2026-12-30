package io.github.marcosaalbanojunior.verifier.benchmark;

import io.github.marcosaalbanojunior.verifier.RuleBasedVerifier;
import io.github.marcosaalbanojunior.verifier.Verdict;
import io.github.marcosaalbanojunior.verifier.Verifier;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Imprime a tabela de resultados. Sem argumentos, usa o conjunto de desenvolvimento.
 *
 * <ul>
 *   <li>{@code --teste-final}: usa o conjunto de teste final, só para medir critério de saída.
 *   <li>{@code --erros}: lista os pares errados de cada verificador, em vez da tabela. No teste final, só os ids.
 *   <li>{@code --sem-cabecalho}: omite o cabeçalho, para juntar com outras linhas.
 *   <li>{@code --dados <pasta>}: pasta dos arquivos JSONL (padrão {@code benchmark/dados}).
 *   <li>{@code --arquivo <jsonl>}: mede um arquivo qualquer. Se o nome tiver "lacrado", {@code --erros} só mostra ids.
 *   <li>{@code --por-perfil}: uma linha por perfil de quem escreveu os pares.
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
        if (options.contains("--dados")) {
            data = Path.of(options.get(options.indexOf("--dados") + 1));
        }
        Path file = data.resolve(options.contains("--teste-final") ? "teste-final.jsonl" : "desenvolvimento.jsonl");
        if (options.contains("--arquivo")) {
            file = Path.of(options.get(options.indexOf("--arquivo") + 1));
        }
        List<Pair> pairs = PairsFile.read(file);
        boolean sealed = options.contains("--teste-final") || file.getFileName().toString().contains("lacrado");

        if (!options.contains("--sem-cabecalho") && !options.contains("--erros")) {
            System.out.println(Table.header());
        }
        verifiers().forEach((name, verifier) -> {
            if (options.contains("--erros")) {
                Score score = Score.of(verifier, pairs);
                System.out.println("## " + name);
                score.falseApprovalPairs().forEach(p -> System.out.println("falsa aprovação " + describe(p, sealed)));
                score.lostParaphrasePairs().forEach(p -> System.out.println("paráfrase perdida " + describe(p, sealed)
                        + (sealed ? "" : rejection(verifier, p))));
            } else if (options.contains("--por-perfil")) {
                new TreeMap<>(pairs.stream().collect(Collectors.groupingBy(Pair::profile))).forEach((profile, group) ->
                        System.out.println(Table.row(name + " · " + (profile.isEmpty() ? "sem perfil" : profile),
                                Score.of(verifier, group))));
            } else {
                System.out.println(Table.row(name, Score.of(verifier, pairs)));
            }
        });
    }

    /** A regra que rejeitou a paráfrase, no primeiro sentido em que rejeitou. */
    private static String rejection(Verifier verifier, Pair pair) {
        Verdict verdict = verifier.verify(pair.a(), pair.b());
        if (verdict.approved()) {
            verdict = verifier.verify(pair.b(), pair.a());
        }
        return verdict.approved() ? "" : " [" + verdict.rule() + ": " + verdict.reason() + "]";
    }

    /** Num conjunto lacrado, só o id: ler os pares errados viraria ajuste. */
    private static String describe(Pair pair, boolean sealed) {
        return sealed ? pair.id() : pair.id() + ": " + pair.a() + " | " + pair.b();
    }
}
