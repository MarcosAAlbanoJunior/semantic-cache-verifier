package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermSwapRuleTest {

    private final Rule rule = new TermSwapRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Qual o prazo de entrega para São Paulo? | Qual o prazo de entrega para Salvador?",
            "Como pagar o pedido com Pix? | Como pagar o pedido com boleto?",
            "Como pagar com cartão de débito? | Como pagar com cartão de crédito?",
            "Tem o sofá na cor cinza? | Tem o sofá na cor bege?",
            "Tem a camiseta no tamanho M? | Tem a camiseta no tamanho G?",
            "Como alterar o e-mail da conta? | Como alterar o telefone da conta?",
            "Qual a garantia do celular? | Qual a garantia do fone?",
            "Qual o prazo para trocar um tênis? | Qual o prazo para devolver um tênis?",
            "Como falar com o vendedor? | Como falar com o fabricante?",
            "Como devolver um produto comprado no site? | Como devolver um produto comprado na loja física?"
    })
    void rejectsASwappedTerm(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "qual o prazo de entrega pra sao paulo | Qual o prazo de entrega para São Paulo?",
            "Aceitam cartão de débito? | Dá para pagar no débito?",
            "Vocês têm aplicativo? | Existe app da loja?",
            "Os preços do site valem na loja? | O preço da loja física é o mesmo do site?",
            "Vocês vendem para empresas? | Dá para comprar como pessoa jurídica?",
            "Posso trocar o tamanho da camiseta? | É possível trocar a camiseta por outro tamanho?",
            "Qual o valor do frete? | Quanto custa o frete?"
    })
    void keepsTheSameTerms(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
