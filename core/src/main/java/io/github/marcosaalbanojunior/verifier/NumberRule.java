package io.github.marcosaalbanojunior.verifier;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recusa quando os números, as datas ou as unidades mudam: 7 e 30 dias, R$ 100 e R$ 200, 5 dias e 5
 * semanas, janeiro e fevereiro, primeiro e segundo pedido. "12 vezes", "12 parcelas" e "12x" são o
 * mesmo número, como "R$ 5.000" e "cinco mil reais", "7 dias" e "uma semana", "05/03" e "5 de março".
 * Conta repetições: "2 camisetas no leva 3 paga 2" e "3 camisetas no leva 3 paga 2" diferem.
 */
public final class NumberRule implements Rule {

    private static final Pattern NUMBER = Pattern.compile("(\\d+(?:[.,]\\d+)*)(\\p{L}+|%)?");
    private static final Pattern THOUSANDS = Pattern.compile("\\d{1,3}(\\.\\d{3})+");
    private static final Pattern CODE = Pattern.compile("\\p{L}+\\d+\\p{L}*");
    private static final Pattern DATE = Pattern.compile("\\b(\\d{1,2})/(\\d{1,2})(?:/\\d{2,4})?\\b");

    private static final Map<String, String> WORDS = Map.ofEntries(
            Map.entry("dois", "2"), Map.entry("duas", "2"), Map.entry("tres", "3"), Map.entry("quatro", "4"),
            Map.entry("cinco", "5"), Map.entry("seis", "6"), Map.entry("sete", "7"), Map.entry("oito", "8"),
            Map.entry("nove", "9"), Map.entry("dez", "10"), Map.entry("onze", "11"), Map.entry("doze", "12"),
            Map.entry("quinze", "15"), Map.entry("vinte", "20"), Map.entry("trinta", "30"),
            Map.entry("quarenta", "40"), Map.entry("cinquenta", "50"), Map.entry("cem", "100"),
            Map.entry("treze", "13"), Map.entry("catorze", "14"), Map.entry("quatorze", "14"),
            Map.entry("dezesseis", "16"), Map.entry("dezessete", "17"), Map.entry("dezoito", "18"),
            Map.entry("dezenove", "19"), Map.entry("sessenta", "60"), Map.entry("setenta", "70"),
            Map.entry("oitenta", "80"), Map.entry("noventa", "90"), Map.entry("duzentos", "200"),
            Map.entry("trezentos", "300"), Map.entry("quinhentos", "500"), Map.entry("mil", "1000"),
            Map.entry("duzia", "12"), Map.entry("duzias", "12"));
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
            Map.entry("unidade", "unidade"), Map.entry("unidades", "unidade"), Map.entry("unid", "unidade"),
            Map.entry("giga", "gb"), Map.entry("gigas", "gb"), Map.entry("tera", "tb"), Map.entry("teras", "tb"),
            Map.entry("mega", "mb"), Map.entry("megas", "mb"));

    @Override
    public String name() {
        return "numero";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        List<String> a = numbers(cached);
        List<String> b = numbers(incoming);
        if (!values(a).equals(values(b)) || conflictingUnits(a, b)) {
            return Optional.of("as perguntas têm números, datas ou unidades diferentes");
        }
        return Optional.empty();
    }

    /**
     * Cada número como "valor:unidade" (unidade vazia se não houver), datas como "data:D/M" ou "mes:N"
     * e ordinais como "ordinal:N", em ordem e com repetições.
     */
    static List<String> numbers(Question question) {
        List<String> numbers = new ArrayList<>();
        Matcher date = DATE.matcher(question.text());
        while (date.find()) {
            numbers.add("data:" + value(date.group(1)) + "/" + value(date.group(2)));
        }
        List<String> tokens = Question.of(DATE.matcher(question.text()).replaceAll(" ")).tokens();
        for (int i = 0; i < tokens.size(); i++) {
            String token = tokens.get(i);
            String previous = i > 0 ? tokens.get(i - 1) : "";
            String value = null;
            String unit = "";
            Matcher number = NUMBER.matcher(token);
            if (number.matches()) {
                value = value(number.group(1));
                unit = number.group(2) != null ? UNITS.getOrDefault(number.group(2), number.group(2))
                        : previous.equals("r$") ? "brl" : "";
            } else if (WORDS.containsKey(token)) {
                value = WORDS.get(token);
            } else if (ONE.contains(token) && i + 1 < tokens.size()
                    && (UNITS.containsKey(tokens.get(i + 1)) || tokens.get(i + 1).startsWith("duzia"))) {
                continue;
            }
            if (value != null) {
                if (i + 1 < tokens.size() && tokens.get(i + 1).equals("mil") && !token.equals("mil")) {
                    continue;
                }
                if (token.equals("mil") && plain(previous) != null) {
                    value = plain(previous).multiply(BigDecimal.valueOf(1000)).toPlainString();
                }
                String next = i + 1 < tokens.size() ? tokens.get(i + 1) : "";
                if (unit.isEmpty()) {
                    unit = UNITS.getOrDefault(next, "");
                    if (!unit.isEmpty() && i + 3 < tokens.size() && unit.equals("brl") && tokens.get(i + 2).equals("e")
                            && cents(tokens.get(i + 3)) != null) {
                        value = new BigDecimal(value).add(cents(tokens.get(i + 3))).stripTrailingZeros().toPlainString();
                        i += 3;
                    }
                }
                if (i + 2 < tokens.size() && next.equals("de") && MONTHS.contains(tokens.get(i + 2))) {
                    numbers.add("data:" + value + "/" + (MONTHS.indexOf(tokens.get(i + 2)) + 1));
                    i += 2;
                    continue;
                }
                if (unit.equals("semana")) {
                    value = new BigDecimal(value).multiply(BigDecimal.valueOf(7)).toPlainString();
                    unit = "dia";
                }
                numbers.add(value + ":" + unit);
            } else if (ONE.contains(previous) && UNITS.containsKey(token)) {
                String unit1 = UNITS.get(token);
                numbers.add(unit1.equals("semana") ? "7:dia" : "1:" + unit1);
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
        Collections.sort(numbers);
        return numbers;
    }

    /** O valor de "cinco" ou "5", ou nulo se a palavra não for número. */
    private static BigDecimal plain(String token) {
        if (WORDS.containsKey(token)) {
            return new BigDecimal(WORDS.get(token));
        }
        Matcher number = NUMBER.matcher(token);
        return number.matches() && number.group(2) == null ? new BigDecimal(value(number.group(1))) : null;
    }

    /** "cinquenta" em "cinco reais e cinquenta": os centavos, ou nulo se não for número. */
    private static BigDecimal cents(String token) {
        String digits = WORDS.containsKey(token) ? WORDS.get(token) : token.matches("\\d{1,2}") ? token : null;
        return digits == null ? null : new BigDecimal(digits).movePointLeft(2);
    }

    private static String value(String digits) {
        String plain = THOUSANDS.matcher(digits).matches() ? digits.replace(".", "") : digits.replace(",", ".");
        try {
            return new BigDecimal(plain).stripTrailingZeros().toPlainString();
        } catch (NumberFormatException e) {
            return digits;
        }
    }

    private static List<String> values(List<String> numbers) {
        return numbers.stream().map(n -> n.substring(0, n.indexOf(':'))).sorted().toList();
    }

    /** O mesmo valor com unidades diferentes nas duas perguntas: "5 dias" e "5 semanas". */
    private static boolean conflictingUnits(List<String> a, List<String> b) {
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
