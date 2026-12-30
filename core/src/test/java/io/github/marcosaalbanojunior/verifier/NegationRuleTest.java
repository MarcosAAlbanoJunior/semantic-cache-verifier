package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NegationRuleTest {

    private final Rule rule = new NegationRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Quais itens podem ser devolvidos? | Quais itens não podem ser devolvidos?",
            "Posso trocar um produto com etiqueta? | Posso trocar um produto sem etiqueta?",
            "Em quais casos o frete é cobrado? | Em quais casos o frete nunca é cobrado?",
            "Como seguir uma loja? | Como deixar de seguir uma loja?",
            "nao recebi o codigo | recebi o codigo"
    })
    void rejectsWhenOnlyOneQuestionIsNegative(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Não recebi meu pedido | Meu pedido não chegou",
            "Não tenho cartão, como pago? | Como pagar sem cartão?",
            "Não quero mais receber SMS | Como paro de receber SMS?",
            "Qual o valor do frete? | Quanto custa o frete?"
    })
    void keepsQuestionsWithTheSamePolarity(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }

    @Test
    void reasonDoesNotRepeatTheQuestions() {
        String reason = rule.reject(Question.of("Posso pagar?"), Question.of("Não posso pagar?")).orElseThrow();

        assertThat(reason).doesNotContain("pagar");
    }
}
