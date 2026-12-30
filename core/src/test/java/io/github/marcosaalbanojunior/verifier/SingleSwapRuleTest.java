package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class SingleSwapRuleTest {

    private final Rule rule = new SingleSwapRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "entregam em hospital? | entregam em hotel?",
            "Minha internet por fibra está lenta? | Minha internet via rádio está lenta?",
            "A companhia permite levar gato na cabine? | A companhia permite levar coelho na cabine?",
            "Vocês aceitam receita emitida por dentista? | Vocês aceitam receita emitida por veterinário?"
    })
    void rejectsASingleSwappedTerm(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Como alterar o e-mail da minha conta? | Como mudo o e-mail da minha conta?",
            "qual o prazo de entrega pra sao paulo | Qual o prazo de entrega para São Paulo?",
            "O produto tem nota fiscal? | O produto vem com nota fiscal?",
            "Posso trocar o produto? | Posso trocar o produto?",
            "Posso trocar o produto? | Dá para trocar a mercadoria que comprei?",
            "Qual o prazo de entrega? | Em quantos dias chega o pedido?"
    })
    void keepsOtherPairs(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
