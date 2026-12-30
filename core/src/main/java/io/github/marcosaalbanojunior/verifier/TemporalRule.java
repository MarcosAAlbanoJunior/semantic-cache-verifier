package io.github.marcosaalbanojunior.verifier;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recusa quando as perguntas falam de momentos diferentes: antes e depois, hoje e amanhã, manhã e
 * noite, sábado e domingo. Expressões equivalentes viram o mesmo momento ("após" e "depois", "fim de
 * semana" e "sábado e domingo").
 */
public final class TemporalRule implements Rule {

    /** Expressão (sobre o texto normalizado) e os momentos que ela indica. A ordem importa: a mais longa vem antes. */
    private static final Map<Pattern, List<String>> EXPRESSIONS = new LinkedHashMap<>();

    static {
        add("(fim|fins) de semana", "sabado", "domingo");
        add("dias? de semana|dias? ute?is|durante a semana", "dia-util");
        add("(mes|ano|semana|natal|pedido|fatura) passad[oa]|antig[oa]s?", "passado");
        add("(este|esta|neste|nesta|deste|desta) (mes|ano|semana|natal|fatura)|(mes|ano|ciclo|fatura) atual|atualmente", "atual");
        add("proxim[oa]s?|que vem|seguinte", "proximo");
        add("ultim[oa]s?", "ultimo");
        add("na hora (de|da|do|em que|que)|nas? horas? (de|da|do)|ate (hoje|agora)", new String[0]);
        add("antes do (prazo|vencimento)|antecip\\w*|adiant\\w*", "adiantado");
        add("ate que horas?|ate as|ate o horario|horario limite", "ate");
        add("a partir (das|da hora|de que horas?|do horario)", "a-partir");
        add("na hora|na mesma hora|imediatamente|no ato", "imediato");
        add("durante o dia|diurn[oa]s?", "dia");
        add("de manha|pela manha|da manha|manhas?", "manha");
        add("(a|de|da|pela) tarde", "tarde");
        add("noites?|noturn[oa]s?", "noite");
        add("madrugadas?", "madrugada");
        add("segunda-feira", "segunda");
        add("tercas?(-feira)?", "terca");
        add("quarta-feira", "quarta");
        add("quinta-feira", "quinta");
        add("sextas?(-feira)?", "sexta");
        add("sabados?", "sabado");
        add("domingos?", "domingo");
        add("vesperas?", "vespera");
        add("feriados?", "feriado");
        add("antes", "antes");
        add("depois|apos", "depois");
        add("durante", "durante");
        add("fora d[oe] (periodo|horario|epoca|prazo)", "fora");
        add("hoje|hj", "hoje");
        add("ontem", "ontem");
        add("amanha", "amanha");
        add("(?<!\\be )agora", "agora");
        add("inicio|comeco", "inicio");
        add("fim|final", "fim");
        add("atras\\w+|vencid[oa]s?|passou do (vencimento|prazo)", "atrasado");
    }

    private static void add(String regex, String... moments) {
        EXPRESSIONS.put(Pattern.compile("\\b(?:" + regex + ")\\b"), List.of(moments));
    }

    @Override
    public String name() {
        return "tempo";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        if (!moments(cached).equals(moments(incoming))) {
            return Optional.of("as perguntas falam de momentos diferentes");
        }
        return Optional.empty();
    }

    /** Os momentos citados na pergunta. Cada trecho do texto conta para uma expressão só. */
    static Set<String> moments(Question question) {
        Set<String> moments = new TreeSet<>();
        String text = question.normalized();
        for (Map.Entry<Pattern, List<String>> expression : EXPRESSIONS.entrySet()) {
            Matcher matcher = expression.getKey().matcher(text);
            if (matcher.find()) {
                moments.addAll(expression.getValue());
                text = matcher.replaceAll(" ");
            }
        }
        return moments;
    }
}
