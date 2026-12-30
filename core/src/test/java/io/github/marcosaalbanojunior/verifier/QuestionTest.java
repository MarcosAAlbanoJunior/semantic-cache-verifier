package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class QuestionTest {

    @Test
    void tokensAreLowercaseAndWithoutAccents() {
        assertThat(Question.of("Não recebi o código?").tokens()).containsExactly("nao", "recebi", "o", "codigo");
    }

    @Test
    void numbersMoneyAndHyphenatedWordsStayWhole() {
        assertThat(Question.of("Frete de R$ 19,90 na segunda-feira, 1.000 pontos, 10% ou 12x?").tokens())
                .containsExactly("frete", "de", "r$", "19,90", "na", "segunda-feira", "1.000", "pontos", "10%", "ou", "12x");
    }

    @Test
    void normalizedTextJoinsTokensWithSingleSpaces() {
        assertThat(Question.of("  Posso   trocar, já?").normalized()).isEqualTo("posso trocar ja");
    }

    @Test
    void keepsTheOriginalCaseOfEachToken() {
        assertThat(Question.of("Tem entrega em São Paulo?").casedTokens())
                .containsExactly("Tem", "entrega", "em", "São", "Paulo");
    }
}
