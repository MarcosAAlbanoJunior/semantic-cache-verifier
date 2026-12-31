package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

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

    @Test
    void marksTheWordsThatOpenASentence() {
        Question question = Question.of("A net caiu. Quais providências? Moro em Natal");
        assertThat(question.startsSentence(0)).isTrue();
        assertThat(question.startsSentence(3)).isTrue();
        assertThat(question.startsSentence(5)).isTrue();
        assertThat(question.startsSentence(4)).isFalse();
        assertThat(question.startsSentence(7)).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = {"a-", "1,", "a ", "1 "})
    void aHugeRepetitiveQuestionDoesNotOverflowTheStack(String piece) {
        assertThat(Question.of(piece.repeat(20_000)).tokens()).isNotEmpty();
    }
}
