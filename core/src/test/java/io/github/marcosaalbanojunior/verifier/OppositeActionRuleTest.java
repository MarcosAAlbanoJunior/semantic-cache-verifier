package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OppositeActionRuleTest {

    private final Rule rule = new OppositeActionRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Como ativar minha assinatura? | Como cancelar minha assinatura?",
            "Como adicionar um cartão na conta? | Como remover um cartão da conta?",
            "Qual é o produto mais barato? | Qual é o produto mais caro?",
            "Qual o valor mínimo para parcelar? | Qual o valor máximo para parcelar?",
            "Como abrir uma reclamação? | Como encerrar uma reclamação?",
            "Como bloquear um vendedor? | Como desbloquear um vendedor?",
            "Como habilitar a compra? | Como desabilitar a compra?",
            "Quais as vantagens do plano? | Quais as desvantagens do plano?",
            "A loja abre cedo? | A loja fecha cedo?",
            "Como comprar um vale-presente? | Como vender um vale-presente?"
    })
    void rejectsOppositeActions(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Como excluir minha conta? | Quero apagar minha conta",
            "Como cancelo minha assinatura? | Quero cancelar minha assinatura",
            "Vocês vendem para empresas? | Dá para comprar como pessoa jurídica?",
            "Vocês entregam em até 2 dias? | A entrega leva no máximo 2 dias?",
            "Tem desconto à vista? | Pagando à vista tem desconto?",
            "Qual o preço do frete? | Quanto custa o frete?"
    })
    void keepsQuestionsWithoutOppositeActions(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
