package io.github.marcosaalbanojunior.verifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recusa quando um termo foi trocado por outro do mesmo tipo: São Paulo e Salvador, Pix e boleto,
 * celular e fone, vendedor e fabricante.
 *
 * <ul>
 *   <li>Nomes próprios (palavra com maiúscula fora do início): cada um precisa aparecer nas duas
 *       perguntas.
 *   <li>Termos do domínio, em classes: só recusa quando cada pergunta tem um termo da classe que a
 *       outra não tem. Citar um termo a mais ("cartão de débito" e "débito") não é troca.
 * </ul>
 */
public final class TermSwapRule implements Rule {

    private record Term(Pattern pattern, String value) {}

    private static final Map<String, List<Term>> CLASSES = new LinkedHashMap<>();
    /** Nome próprio: maiúscula seguida de ao menos uma minúscula ("Salvador", "TelaMax"). Siglas como TV e CNPJ ficam de fora. */
    private static final Pattern PROPER_NOUN = Pattern.compile("\\p{Lu}\\p{L}*\\p{Ll}\\p{L}*(-\\p{L}+)*");
    /** Sigla: duas ou mais maiúsculas, sem minúscula. */
    private static final Pattern ACRONYM = Pattern.compile("\\p{Lu}{2,}");

    static {
        term("pagamento", "pix", "pix");
        term("pagamento", "boleto", "boleto");
        term("pagamento", "credito", "credito");
        term("pagamento", "debito", "debito");
        term("pagamento", "cartao|cartoes", "cartao");
        term("pagamento", "dinheiro|especie", "dinheiro");
        term("pagamento", "vale-compra", "vale-compra");
        term("pagamento", "vale-presente", "vale-presente");
        term("pagamento", "vale-refeicao", "vale-refeicao");
        term("pagamento", "carteira digital", "carteira-digital");

        for (String color : List.of("pret", "branc", "vermelh", "amarel", "rox")) {
            term("cor", color + "[oa]s?", color);
        }
        for (String color : List.of("azul", "cinza", "bege", "verde", "rosa", "marrom", "dourado", "prata")) {
            term("cor", color, color);
        }
        term("tamanho", "tamanho (pp|p|m|g|gg|xg)", null);

        for (String field : List.of("nome", "cpf", "e-mail", "email", "telefone", "celular de contato", "senha",
                "chat", "whatsapp", "sms")) {
            term("contato", field, field.equals("email") ? "e-mail" : field);
        }
        term("endereco", "endereco de (cobranca|entrega)", null);

        for (String who : List.of("vendedor", "fabricante", "entregador", "porteiro", "vizinho", "atendente",
                "transportadora")) {
            term("pessoa", who + "(es|s)?", who);
        }

        for (String product : List.of("celular", "fone", "sofa", "notebook", "tablet", "geladeira", "tenis",
                "camiseta", "colchao", "cama", "perfume", "cosmetico", "eletronico", "roupa", "tv", "monitor",
                "liquidificador", "ventilador", "cadeira", "bolsa", "movel", "meia", "cafe", "fogao")) {
            term("produto", product + "(s|es)?", product);
        }
        term("produto", "maquina de lavar", "maquina-de-lavar");
        term("produto", "(?<!dados )moveis", "movel");
        term("produto", "eletronicos", "eletronico");

        term("material", "couro", "couro");
        term("material", "tecido", "tecido");

        term("canal", "site", "site");
        term("canal", "loja fisica|loja|lojas", "loja");
        term("canal", "aplicativo|app", "aplicativo");
        term("canal", "armario inteligente", "armario");
        term("canal", "agencia", "agencia");
        term("canal", "shopping", "shopping");
        term("canal", "centro", "centro");

        term("pos-venda", "troc\\w*", "troca");
        term("pos-venda", "devol\\w*", "devolucao");
        term("pos-venda", "reenvi\\w*", "reenvio");

        term("cliente", "pessoa juridica|empresas?|cnpj", "pessoa-juridica");
        term("cliente", "pessoa fisica", "pessoa-fisica");
        term("cliente", "estrangeir[oa]s?", "estrangeiro");

        term("nota", "nota fiscal de (servico|produto)", null);
        term("reembolso", "reembolso d[oa] (frete|produto)", null);
        term("motivo", "(troca|devolucao) (de|por) (tamanho|defeito|cor|modelo)", null);
        term("motivo", "por outr[oa] (cor|modelo|tamanho)", null);
    }

    /** {@code value} nulo: o valor é o último grupo da expressão ("tamanho m" vale "m"). */
    private static void term(String type, String regex, String value) {
        CLASSES.computeIfAbsent(type, k -> new ArrayList<>())
                .add(new Term(Pattern.compile("\\b(?:" + regex + ")\\b"), value));
    }

    @Override
    public String name() {
        return "troca-de-termo";
    }

    @Override
    public Optional<String> reject(Question cached, Question incoming) {
        if (!incoming.tokens().containsAll(properNouns(cached)) || !cached.tokens().containsAll(properNouns(incoming))) {
            return Optional.of("um nome próprio aparece em só uma das perguntas");
        }
        Set<String> acronymsA = acronyms(cached);
        Set<String> acronymsB = acronyms(incoming);
        if (!acronymsA.isEmpty() && !acronymsB.isEmpty() && !acronymsA.containsAll(acronymsB)
                && !acronymsB.containsAll(acronymsA)) {
            return Optional.of("uma sigla foi trocada por outra");
        }
        for (Map.Entry<String, List<Term>> type : CLASSES.entrySet()) {
            Set<String> a = values(type.getValue(), cached);
            Set<String> b = values(type.getValue(), incoming);
            dropGeneric(a, b);
            dropGeneric(b, a);
            if (!a.isEmpty() && !b.isEmpty() && !b.containsAll(a) && !a.containsAll(b)) {
                return Optional.of("um termo do tipo " + type.getKey() + " foi trocado");
            }
        }
        return Optional.empty();
    }

    /** "cartão" é genérico diante de "crédito" ou "débito": "parcelada no cartão" e "no crédito" não é troca. */
    private static void dropGeneric(Set<String> values, Set<String> other) {
        if (other.contains("credito") || other.contains("debito")) {
            values.remove("cartao");
        }
    }

    /** Palavras com maiúscula fora do início de uma frase. Siglas, números (110V) e "R$" não contam. */
    static Set<String> properNouns(Question question) {
        Set<String> nouns = new TreeSet<>();
        List<String> cased = question.casedTokens();
        for (int i = 0; i < cased.size(); i++) {
            if (!question.startsSentence(i) && PROPER_NOUN.matcher(cased.get(i)).matches()) {
                nouns.add(question.tokens().get(i));
            }
        }
        return nouns;
    }

    /**
     * Siglas da pergunta. Só contam como troca quando cada pergunta tem uma que a outra não tem: uma
     * sigla sozinha costuma ser só outro jeito de dizer ("SAC" e "atendimento", "TV" e "televisão").
     */
    static Set<String> acronyms(Question question) {
        Set<String> acronyms = new TreeSet<>();
        List<String> cased = question.casedTokens();
        for (int i = 0; i < cased.size(); i++) {
            if (ACRONYM.matcher(cased.get(i)).matches()) {
                acronyms.add(question.tokens().get(i));
            }
        }
        return acronyms;
    }

    private static Set<String> values(List<Term> terms, Question question) {
        Set<String> values = new TreeSet<>();
        String text = question.normalized();
        for (Term term : terms) {
            Matcher matcher = term.pattern().matcher(text);
            while (matcher.find()) {
                values.add(term.value() != null ? term.value() : matcher.group(matcher.groupCount()));
            }
            text = matcher.replaceAll(" ");
        }
        return values;
    }
}
