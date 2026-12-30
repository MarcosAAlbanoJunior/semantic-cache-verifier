package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class NumberRuleTest {

    private final Rule rule = new NumberRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Posso devolver em 7 dias? | Posso devolver em 30 dias?",
            "O frete é grátis acima de R$ 100? | O frete é grátis acima de R$ 200?",
            "Onde está o pedido 45871? | Onde está o pedido 45817?",
            "Posso devolver em sete dias? | Posso devolver em trinta dias?",
            "Entregam no dia 10 de janeiro? | Entregam no dia 10 de fevereiro?",
            "O prazo é de 5 dias? | O prazo é de 5 semanas?",
            "Tem a geladeira de 110V? | Tem a geladeira de 220V?",
            "Posso devolver depois de uma semana? | Posso devolver depois de um mês?",
            "O desconto vale no primeiro pedido? | O desconto vale no segundo pedido?",
            "O cupom PRIMEIRA10 vale? | O cupom PRIMEIRA20 vale?",
            "O cupom dá 10% de desconto? | O cupom dá 15% de desconto?",
            "Quanto rendem 1.000 pontos? | Quanto rendem 10.000 pontos?",
            "O plano de R$ 19,90 tem frete? | O plano de R$ 29,90 tem frete?"
    })
    void rejectsDifferentNumbersDatesAndUnits(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Posso parcelar em 12 vezes? | Dá para dividir em 12 parcelas?",
            "Quanto pago de juros em 12 vezes? | Qual a taxa no parcelamento em 12x?",
            "O frete é grátis acima de R$ 99? | Compras acima de R$ 99 têm frete grátis?",
            "Posso devolver um produto em 7 dias? | Tenho 7 dias para devolver um produto?",
            "Posso devolver um produto aberto? | Dá para devolver um produto depois de abrir a embalagem?",
            "Abre na segunda-feira? | Abre na segunda-feira?",
            "Por que fui cobrado duas vezes? | Qual o motivo da cobrança em dobro?"
    })
    void keepsTheSameNumbers(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }

    @Test
    void articleIsNotTheNumberOne() {
        assertThat(NumberRule.numbers(Question.of("Posso trocar um produto?"))).isEmpty();
        assertThat(NumberRule.numbers(Question.of("A garantia de um ano cobre?"))).containsExactly("1:ano");
    }
}
