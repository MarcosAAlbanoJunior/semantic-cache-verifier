package io.github.marcosaalbanojunior.verifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recusa quando os números, as datas ou as unidades mudam: 7 e 30 dias, R$ 100 e R$ 200, 5 dias e 5
 * semanas, janeiro e fevereiro, primeiro e segundo pedido. "12 vezes", "12 parcelas" e "12x" são o
 * mesmo número.
 */
public final class NumberRule implements Rule {

    private static final Pattern NUMBER = Pattern.compile("(\\d+(?:[.,]\\d+)*)(\\p{L}+|%)?");
    private static final Pattern THOUSANDS = Pattern.compile("\\d{1,3}(\\.\\d{3})+");
    private static final Pattern CODE = Pattern.compile("\\p{L}+\\d+\\p{L}*");

    private static final Map<String, String> WORDS = Map.ofEntries(
            Map.entry("dois", "2"), Map.entry("duas", "2"), Map.entry("tres", "3"), Map.entry("quatro", "4"),
            Map.entry("cinco", "5"), Map.entry("seis", "6"), Map.entry("sete", "7"), Map.entry("oito", "8"),
            Map.entry("nove", "9"), Map.entry("dez", "10"), Map.entry("onze", "11"), Map.entry("doze", "12"),
            Map.entry("quinze", "15"), Map.entry("vinte", "20"), Map.entry("trinta", "30"),
            Map.entry("quarenta", "40"), Map.entry("cinquenta", "50"), Map.entry("cem", "100"));
    /** "um" e "uma" só contam como número antes de uma unidade ("um ano"), senão são artigo. */
    private static final Set<String> ONE = Set.of("um", "uma");
    private static final Map<String, String> ORDINALS = Map.ofEntries(
            Map.entry("primeiro", "1"), Map.entry("primeira", "1"), Map.entry("segundo", "2"),
            Map.entry("segunda", "2"), Map.entry("terceiro", "3"), Map.entry("terceira", "3"),
            Map.entry("quarto", "4"), Map.entry("quarta", "4"), Map.entry("quinto", "5"), Map.entry("quinta", "5"));
    private static final List<String> MONTHS = List.of("janeiro", "fevereiro", "marco", "abril", "maio", "junho",
            "julho", "agosto", "setembro", "outubro", "novembro", "dezembro");
    private static final Map<String, String> UNITS = Map.ofEntries(
            Map.entry("dia", "dia"), Map.entry("dias", "dia"), Map.entry("semana", "semana"),
            Map.entry("semanas", "semana"), Map.entry("mes", "mes"), Map.entry("meses", "mes"),
            Map.entry("ano", "ano"), Map.entry("anos", "ano"), Map.entry("hora", "hora"), Map.entry("horas", "hora"),
            Map.entry("h", "hora"), Map.entry("minuto", "minuto"), Map.entry("minutos", "minuto"),
            Map.entry("min", "minuto"), Map.entry("vez", "vez"), Map.entry("vezes", "vez"), Map.entry("x", "vez"),
            Map.entry("parcela", "vez"), Map.entry("parcelas", "vez"), Map.entry("kg", "kg"),
            Map.entry("quilo", "kg"), Map.entry("quilos", "kg"), Map.entry("g", "g"), Map.entry("gramas", "g"),
            Map.entry("l", "litro"), Map.entry("litro", "litro"), Map.entry("litros", "litro"),
            Map.entry("polegada", "polegada"), Map.entry("polegadas", "polegada"), Map.entry("cm", "cm"),
            Map.entry("mm", "mm"), Map.entry("m", "metro"), Map.entry("metro", "metro"), Map.entry("metros", "metro"),
            Map.entry("gb", "gb"), Map.entry("tb", "tb"), Map.entry("mb", "mb"), Map.entry("w", "w"),
            Map.entry("v", "v"), Map.entry("%", "%"), Map.entry("reais", "brl"), Map.entry("real", "brl"),
            Map.entry("unidade", "unidade"), Map.entry("unidades", "unidade"));

    @Override
    public String name() {
        return "numero";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        Set<String> a = numbers(cached);
        Set<String> b = numbers(incoming);
        if (!values(a).equals(values(b)) || conflictingUnits(a, b)) {
            return Optional.of("as perguntas têm números, datas ou unidades diferentes");
        }
        return Optional.empty();
    }

    /** Cada número como "valor:unidade" (unidade vazia se não houver), datas como "mes:N" e ordinais como "ordinal:N". */
    static Set<String> numbers(Question question) {
        Set<String> numbers = new TreeSet<>();
        List<String> tokens = question.tokens();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            String next = i + 1 < tokens.size() ? tokens.get(i + 1) : "";
            String previous = i > 0 ? tokens.get(i - 1) : "";
            Matcher number = NUMBER.matcher(token);
            if (number.matches()) {
                String unit = number.group(2) != null ? UNITS.getOrDefault(number.group(2), number.group(2))
                        : previous.equals("r$") ? "brl"
                        : UNITS.getOrDefault(next, "");
                numbers.add(value(number.group(1)) + ":" + unit);
            } else if (WORDS.containsKey(token)) {
                numbers.add(WORDS.get(token) + ":" + UNITS.getOrDefault(next, ""));
            } else if (ONE.contains(token) && UNITS.containsKey(next)) {
                numbers.add("1:" + UNITS.get(next));
            } else if (ORDINALS.containsKey(token)) {
                numbers.add("ordinal:" + ORDINALS.get(token));
            } else if (MONTHS.contains(token)) {
                numbers.add("mes:" + (MONTHS.indexOf(token) + 1));
            } else if (token.equals("dobro")) {
                numbers.add("2:vez");
            } else if (CODE.matcher(token).matches()) {
                numbers.add("codigo:" + token);
            }
        }
        return numbers;
    }

    private static String value(String digits) {
        String plain = THOUSANDS.matcher(digits).matches() ? digits.replace(".", "") : digits.replace(",", ".");
        try {
            return new BigDecimal(plain).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException e) {
            return digits;
        }
    }

    private static Set<String> values(Set<String> numbers) {
        Set<String> values = new TreeSet<>();
        numbers.forEach(n -> values.add(n.substring(0, n.indexOf(':'))));
        return values;
    }

    /** O mesmo valor com unidades diferentes nas duas perguntas: "5 dias" e "5 semanas". */
    private static boolean conflictingUnits(Set<String> a, Set<String> b) {
        for (String x : a) {
            for (String y : b) {
                String[] px = x.split(":", 2);
                String[] py = y.split(":", 2);
                if (px[0].equals(py[0]) && !px[1].isEmpty() && !py[1].isEmpty() && !px[1].equals(py[1])
                        && !a.contains(y) && !b.contains(x)) {
                    return true;
                }
            }
        }
        return false;
    }
}
