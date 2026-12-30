package io.github.marcosaalbanojunior.verifier;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Recusa quando uma pergunta pede uma ação e a outra, a ação oposta: ativar e cancelar, adicionar e
 * remover, mais barato e mais caro. Cobre também o prefixo "des": bloquear e desbloquear.
 */
public final class OppositeActionRule implements Rule {

    private record Opposites(Pattern one, Pattern other) {
        static Opposites of(String one, String other) {
            return new Opposites(Pattern.compile("\\b(?:" + one + ")\\b"), Pattern.compile("\\b(?:" + other + ")\\b"));
        }
    }

    private static final List<Opposites> OPPOSITES = List.of(
            Opposites.of("abr(ir|e|o|em|a)", "fech(ar|a|o|am|e)|encerr\\w*"),
            Opposites.of("aceit\\w*", "recus\\w*"),
            Opposites.of("aprov\\w*", "reprov\\w*|recus\\w*"),
            Opposites.of("adicion(ar|o|a|e|ei)|inclu(ir|o|a|i|e)|coloc(ar|o|a|e)|cadastr(ar|o|a|e)|salv(ar|o|a|e)"
                            + "|assin(ar|o|e)|contrat(ar|o|e)|ativ(ar|o|e)|inscrev(er|o|a)|junt(ar|e|ei|amos)"
                            + "|acrescent\\w*",
                    "remov\\w*|exclu\\w*|tir(ar|o|a|e)|retir(ar|o|a|e)|apag\\w*|cancel\\w*|desativ\\w*"
                            + "|descadastr\\w*|separ(ar|o|a|e)|esvazi\\w*|limp\\w*"),
            Opposites.of("aument\\w*", "diminu\\w*|reduz\\w*"),
            Opposites.of("entr(ar|o|a)", "sa(ir|io|i|ia)"),
            Opposites.of("login", "logout"),
            Opposites.of("compr(ar|o)", "vend(er|o)"),
            Opposites.of("mais", "menos"),
            Opposites.of("maior(es)?|maxim[oa]s?", "menor(es)?|minim[oa]s?"),
            Opposites.of("barat[oa]s?", "car[oa]s?"),
            Opposites.of("rapid[oa]s?", "lent[oa]s?"),
            Opposites.of("ocult\\w*|escond\\w*", "mostr\\w*|exib\\w*"),
            Opposites.of("paus\\w*|suspend\\w*", "retom\\w*|reativ\\w*"),
            Opposites.of("import\\w*", "export\\w*"),
            Opposites.of("inici\\w*|comec\\w*", "interromp\\w*"),
            Opposites.of("antecip\\w*", "adi(ar|o|e)"),
            Opposites.of("ganh\\w*", "perd\\w*|gast\\w*"),
            Opposites.of("upgrade", "downgrade"),
            Opposites.of("nacion\\w*|domestic\\w*", "internacion\\w*"),
            Opposites.of("gross[oa]s?", "fin[oa]s?"),
            Opposites.of("grandes?", "pequen[oa]s?"),
            Opposites.of("silencios[oa]s?", "barulhent[oa]s?"),
            Opposites.of("envi(ar|o|e)", "receb\\w*"),
            Opposites.of("sub(ir|o|a)", "baix(ar|o|a)"));

    /** Palavras que começam com "des" sem ser o oposto de nada. */
    private static final Set<String> NOT_A_PREFIX = Set.of("desconto", "descontos", "desde", "descricao", "desejo", "desistir");

    @Override
    public String name() {
        return "acao-oposta";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        for (Opposites pair : OPPOSITES) {
            if (opposed(pair, cached, incoming) || opposed(pair, incoming, cached)) {
                return Optional.of("as perguntas pedem ações opostas");
            }
        }
        if (prefixed(cached, incoming) || prefixed(incoming, cached)) {
            return Optional.of("uma pergunta pede o oposto da outra (prefixo des-)");
        }
        return Optional.empty();
    }

    private static boolean opposed(Opposites pair, Question a, Question b) {
        String ta = a.normalized();
        String tb = b.normalized();
        return pair.one().matcher(ta).find() && !pair.other().matcher(ta).find()
                && pair.other().matcher(tb).find() && !pair.one().matcher(tb).find();
    }

    /** "desbloquear" numa e "bloquear" na outra ("desabilitar" e "habilitar"), sem a forma com "des" nas duas. */
    private static boolean prefixed(Question a, Question b) {
        for (String token : a.tokens()) {
            if (token.startsWith("des") && token.length() >= 7 && !NOT_A_PREFIX.contains(token)) {
                String stem = token.substring(3);
                for (String base : List.of(stem, "h" + stem)) {
                    if (b.contains(base) && !b.contains(token) && !a.contains(base)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
