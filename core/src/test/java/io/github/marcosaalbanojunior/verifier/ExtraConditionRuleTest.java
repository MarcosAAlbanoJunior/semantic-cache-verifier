package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ExtraConditionRuleTest {

    private final Rule rule = new ExtraConditionRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "A loja do centro tem estacionamento? | A loja do centro tem estacionamento gratuito para clientes?",
            "aceita vale alimentacao? | aceita vale alimentacao pra comprar bebida alcoolica?",
            "Qual a garantia do celular X? | Qual a garantia do celular X recondicionado?",
            "Quais formas de pagamento vocês aceitam? | Quais formas de pagamento vocês aceitam no CNPJ?"
    })
    void rejectsAnAddedCondition(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Qual o prazo de entrega? | Oi, gostaria de saber qual o prazo de entrega, por favor",
            "Posso trocar o produto? | Posso trocar o produto?",
            "Posso trocar o produto? | Dá para trocar a mercadoria?",
            "Qual o valor do frete? | Quanto custa o frete?"
    })
    void keepsQuestionsWithoutAnAddedCondition(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
