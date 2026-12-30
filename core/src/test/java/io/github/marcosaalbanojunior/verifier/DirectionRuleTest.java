package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class DirectionRuleTest {

    private final Rule rule = new DirectionRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Como migrar do plano pós-pago para o Controle? | Como migrar do plano Controle para o pós-pago?",
            "como mudo do frete normal pro expresso | como mudo do frete expresso pro normal",
            "Como faço upgrade do cartão Gold para o Platinum? | Como mudo do cartão Platinum para o Gold?",
            "Como transfiro da poupança para a conta corrente? | Como transfiro da conta corrente para a poupança?"
    })
    void rejectsOppositeDirections(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Como transferir da poupança para a corrente? | Quero passar o saldo da poupança pra conta corrente",
            "Qual o prazo de entrega para Recife? | Quanto tempo leva a entrega para Recife?",
            "Como mudo do plano Controle para o pós-pago? | Quero trocar o Controle pelo pós-pago",
            "Qual o valor do frete? | Quanto custa o frete?"
    })
    void keepsTheSameDirection(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
