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
            "Como comprar um vale-presente? | Como vender um vale-presente?",
            "Como incluo um passageiro na reserva? | Como retiro um passageiro da reserva?",
            "como coloco um item na sacola | como tiro um item da sacola",
            "Como contratar um ponto adicional de TV? | Como cancelar o ponto adicional de TV?",
            "Posso juntar duas reservas num pedido? | Posso separar a reserva em dois pedidos?",
            "Como ganho pontos do clube? | Como gasto pontos do clube?",
            "Quanto tempo antes chego num voo nacional? | Quanto tempo antes chego num voo internacional?"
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
            "Qual o preço do frete? | Quanto custa o frete?",
            "Como cancelar o pacote Premium? | Quero tirar o Premium da minha TV",
            "Não quero o seguro que veio junto, como tiro? | Como removo o seguro incluído na compra?"
    })
    void keepsQuestionsWithoutOppositeActions(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
