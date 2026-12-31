package io.github.marcosaalbanojunior.verifier;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Uma pergunta já separada em palavras. As palavras de {@link #tokens()} estão em minúsculas e sem
 * acento, para "não" e "nao" contarem igual; {@link #casedTokens()} guarda a grafia original.
 */
public final class Question {

    private static final Pattern TOKEN = Pattern.compile(
            "[rR]\\$|\\d+(?:[.,]\\d+)*+(?:\\p{L}+|%)?|\\p{L}+(?:-\\p{L}+)*+");
    private static final Pattern SENTENCE_END = Pattern.compile("[.?!;:]");
    private static final Pattern ACCENTS = Pattern.compile("\\p{M}");

    private final String text;
    private final List<String> casedTokens;
    private final List<String> tokens;
    private final List<Boolean> sentenceStarts;
    private final String normalized;

    private Question(String text) {
        this.text = text;
        List<String> cased = new ArrayList<>();
        List<String> plain = new ArrayList<>();
        List<Boolean> starts = new ArrayList<>();
        Matcher matcher = TOKEN.matcher(text);
        int previousEnd = -1;
        while (matcher.find()) {
            String token = matcher.group();
            cased.add(token);
            plain.add(fold(token));
            starts.add(previousEnd < 0 || SENTENCE_END.matcher(text.substring(previousEnd, matcher.start())).find());
            previousEnd = matcher.end();
        }
        this.sentenceStarts = List.copyOf(starts);
        this.casedTokens = List.copyOf(cased);
        this.tokens = List.copyOf(plain);
        this.normalized = String.join(" ", plain);
    }

    public static Question of(String text) {
        return new Question(text == null ? "" : text);
    }

    /** Minúsculas e sem acento. */
    static String fold(String word) {
        String decomposed = Normalizer.normalize(word.toLowerCase(Locale.ROOT), Normalizer.Form.NFD);
        return ACCENTS.matcher(decomposed).replaceAll("");
    }

    public String text() {
        return text;
    }

    public List<String> tokens() {
        return tokens;
    }

    public List<String> casedTokens() {
        return casedTokens;
    }

    /** Se a palavra de índice {@code i} abre a pergunta ou uma frase (vem depois de ponto, interrogação etc.). */
    public boolean startsSentence(int i) {
        return sentenceStarts.get(i);
    }

    /** As palavras de {@link #tokens()} separadas por um espaço, para buscar expressões. */
    public String normalized() {
        return normalized;
    }

    public boolean contains(String token) {
        return tokens.contains(token);
    }
}
