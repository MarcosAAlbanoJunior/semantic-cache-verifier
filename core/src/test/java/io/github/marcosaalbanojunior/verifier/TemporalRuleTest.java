package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TemporalRuleTest {

    private final Rule rule = new TemporalRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Posso cancelar antes do envio? | Posso cancelar depois do envio?",
            "Quais ofertas valem hoje? | Quais ofertas valem amanhã?",
            "Vocês entregam durante a semana? | Vocês entregam no fim de semana?",
            "A loja abre de manhã? | A loja abre à noite?",
            "Quanto gastei neste mês? | Quanto gastei no mês passado?",
            "O atendimento funciona no domingo? | O atendimento funciona no sábado?",
            "O cashback cai na hora? | O cashback cai no mês seguinte?",
            "A fatura fecha no início do mês? | A fatura fecha no fim do mês?"
    })
    void rejectsWhenTheQuestionsTalkAboutDifferentMoments(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Posso alterar o pedido depois de pago? | Dá para modificar o pedido após o pagamento?",
            "Vocês entregam aos domingos? | Tem entrega no domingo?",
            "A entrega expressa funciona no fim de semana? | Tem entrega expressa no sábado e no domingo?",
            "Meu pedido está atrasado | O que fazer quando o pedido atrasa?",
            "Qual o valor do frete? | Quanto custa o frete?",
            "O site está fora do ar? | O site caiu?",
            "Esqueci a senha, e agora? | Como recupero a senha?"
    })
    void keepsQuestionsAboutTheSameMoment(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }

    @Test
    void secondAsOrdinalIsNotAWeekday() {
        assertThat(TemporalRule.moments(Question.of("Ganho desconto no segundo item?"))).isEmpty();
        assertThat(TemporalRule.moments(Question.of("Abre na segunda-feira?"))).containsExactly("segunda");
    }
}
