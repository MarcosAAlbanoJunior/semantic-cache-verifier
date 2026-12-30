package io.github.marcosaalbanojunior.verifier;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class TermSwapRuleTest {

    private final Rule rule = new TermSwapRule();

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "Qual o prazo de entrega para São Paulo? | Qual o prazo de entrega para Salvador?",
            "Como pagar o pedido com Pix? | Como pagar o pedido com boleto?",
            "Como pagar com cartão de débito? | Como pagar com cartão de crédito?",
            "Tem o sofá na cor cinza? | Tem o sofá na cor bege?",
            "Tem a camiseta no tamanho M? | Tem a camiseta no tamanho G?",
            "Como alterar o e-mail da conta? | Como alterar o telefone da conta?",
            "Qual a garantia do celular? | Qual a garantia do fone?",
            "Qual o prazo para trocar um tênis? | Qual o prazo para devolver um tênis?",
            "Como falar com o vendedor? | Como falar com o fabricante?",
            "Como devolver um produto comprado no site? | Como devolver um produto comprado na loja física?",
            "Posso pagar a fatura com CPF? | Posso pagar a fatura com CNPJ?",
            "Qual o prazo de entrega para Recife? Moro no centro. | Qual o prazo de entrega para Natal? Moro no centro."
    })
    void rejectsASwappedTerm(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isPresent();
        assertThat(rule.reject(Question.of(b), Question.of(a))).isPresent();
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "qual o prazo de entrega pra sao paulo | Qual o prazo de entrega para São Paulo?",
            "Aceitam cartão de débito? | Dá para pagar no débito?",
            "Vocês têm aplicativo? | Existe app da loja?",
            "Os preços do site valem na loja? | O preço da loja física é o mesmo do site?",
            "Vocês vendem para empresas? | Dá para comprar como pessoa jurídica?",
            "Posso trocar o tamanho da camiseta? | É possível trocar a camiseta por outro tamanho?",
            "Qual o valor do frete? | Quanto custa o frete?",
            "a net caiu, oq eu faço? | Minha internet caiu. Quais providências devo tomar?",
            "Qual é o telefone do SAC? | Para qual número ligo para falar com o atendimento?",
            "Como cancelar o pacote Premium Filmes? | Quero tirar o Premium Filmes da minha TV",
            "o cupom da R$10 off? | o cupom vale dez reais de desconto?",
            "Como antecipo as parcelas de uma compra no cartão? | Quero adiantar as parcelas de uma compra no crédito.",
            "meu pedido veio trocado | recebi um produto diferente do que comprei",
            "Quanto de internet ainda tenho no celular? | Onde vejo o saldo de dados móveis?"
    })
    void keepsTheSameTerms(String a, String b) {
        assertThat(rule.reject(Question.of(a), Question.of(b))).isEmpty();
    }
}
