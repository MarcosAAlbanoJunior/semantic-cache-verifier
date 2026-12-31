package io.github.marcosaalbanojunior.verifier.benchmark.review;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Comandos {@code sortear} e {@code avaliar} do {@code revisao.sh}. Sai com 1 se a amostra reprova e 2 em erro. */
public final class ReviewMain {

    private static final String USAGE = """
            uso: revisao.sh sortear <traces.jsonl> <pasta de saída> <semente> [pasta de amostra anterior...]
                 revisao.sh avaliar <pasta>""";

    private ReviewMain() {}

    public static void main(String[] args) {
        System.exit(run(args));
    }

    private static int run(String[] args) {
        try {
            if (args.length >= 4 && args[0].equals("sortear")) {
                return draw(Path.of(args[1]), Path.of(args[2]), Long.parseLong(args[3]),
                        Arrays.stream(args).skip(4).map(Path::of).toList());
            }
            if (args.length == 2 && args[0].equals("avaliar")) {
                return evaluate(Path.of(args[1]));
            }
            System.err.println(USAGE);
        } catch (NumberFormatException e) {
            System.err.println("a semente precisa ser um número inteiro\n" + USAGE);
        } catch (ReviewException e) {
            System.err.println("erro: " + e.getMessage());
        } catch (IOException e) {
            System.err.println("erro: não consegui ler " + args[1]);
        }
        return 2;
    }

    private static int draw(Path traces, Path folder, long seed, List<Path> previous) throws IOException {
        ReviewFiles.refuseGitRepository(traces, "o arquivo de traces");
        Set<Decision.Pair> alreadyReviewed = new HashSet<>();
        previous.forEach(sample -> alreadyReviewed.addAll(ReviewFiles.readPairs(sample)));
        DecisionSpans.Read read;
        try (Reader reader = Files.newBufferedReader(traces)) {
            read = DecisionSpans.read(reader);
        }
        System.out.printf("Lidas %d decisões com texto.%n", read.decisions().size());
        if (read.withoutText() > 0) {
            System.out.printf("Atenção: %d decisões sem o texto das perguntas ficaram de fora. A amostra pode não "
                    + "representar todo o tráfego.%n", read.withoutText());
        }
        if (read.errors() > 0) {
            System.out.printf("Atenção: o verificador falhou %d vezes. Essas decisões ficaram de fora.%n", read.errors());
        }
        Sample sample = Sample.draw(read.decisions(), alreadyReviewed, seed);
        ReviewFiles.write(folder, sample);
        System.out.println(sample.items().size() + " decisões (" + sample.distinctPairs() + " pares distintos) em " + folder.resolve(ReviewFiles.REVIEW)
                + ". Troque cada null por true (a resposta guardada serve para a pergunta nova) ou false, sem abrir o "
                + ReviewFiles.KEY + ".");
        return 0;
    }

    private static int evaluate(Path folder) {
        Evaluation result = Evaluation.of(ReviewFiles.readKey(folder), ReviewFiles.readReview(folder));
        System.out.printf(Locale.of("pt", "BR"), """
                Falsas aprovações: %d/%d (limite: %d). A taxa real pode chegar a %.1f%%, com 95%% de confiança.
                Paráfrases perdidas: %d/%d recusas (não reprova).
                Resultado: %s
                """, result.falseApprovals(), result.approvals(), Evaluation.MAX_FALSE_APPROVALS,
                100 * result.upperBound(), result.lostParaphrases(), result.rejections(),
                result.passed() ? "aprovada" : "reprovada");
        return result.passed() ? 0 : 1;
    }
}
