package io.github.marcosaalbanojunior.verifier;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Recusa quando uma pergunta é a outra com palavras a mais: "tem estacionamento?" e "tem estacionamento
 * gratuito para clientes?", "aceita vale-alimentação?" e "aceita vale-alimentação para bebida?". A
 * palavra a mais costuma ser uma condição que muda a resposta. Palavras de ligação e de cortesia a mais
 * não contam.
 */
public final class ExtraConditionRule implements Rule {

    private static final Set<String> FILLER = Set.of("a", "o", "as", "os", "um", "uma", "uns", "umas", "de", "do",
            "da", "dos", "das", "no", "na", "nos", "nas", "em", "e", "ou", "que", "se", "pra", "pro", "para", "por",
            "com", "ao", "aos", "meu", "minha", "meus", "minhas", "seu", "sua", "voces", "vcs", "voce", "vc", "eu",
            "me", "isso", "esse", "essa", "este", "esta", "ja", "so", "ai", "la", "aqui", "favor", "gostaria",
            "queria", "saber", "oi", "ola", "bom", "boa", "dia", "tarde", "noite", "obrigado", "obrigada",
            "prezados", "senhores", "gentileza", "pfv", "pf", "ne", "entao", "tipo", "mesmo", "ainda", "tambem",
            "agora", "hoje", "algum", "alguma", "como", "qual", "quais", "eh");

    @Override
    public String name() {
        return "condicao-extra";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        Set<String> a = new HashSet<>(cached.tokens());
        Set<String> b = new HashSet<>(incoming.tokens());
        if (hasExtraWords(a, b) || hasExtraWords(b, a)) {
            return Optional.of("uma pergunta acrescenta uma condição à outra");
        }
        return Optional.empty();
    }

    /** {@code longer} tem todas as palavras de {@code shorter} e ao menos uma a mais que não é de ligação. */
    private static boolean hasExtraWords(Set<String> shorter, Set<String> longer) {
        if (shorter.isEmpty() || !longer.containsAll(shorter)) {
            return false;
        }
        Set<String> extra = new HashSet<>(longer);
        extra.removeAll(shorter);
        extra.removeAll(FILLER);
        return !extra.isEmpty();
    }
}
