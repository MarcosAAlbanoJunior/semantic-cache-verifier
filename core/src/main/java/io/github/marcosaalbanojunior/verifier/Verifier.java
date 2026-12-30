package io.github.marcosaalbanojunior.verifier;

/**
 * Decide se a resposta guardada para uma pergunta pode ser reaproveitada para outra.
 *
 * <p>Quem chama já achou o candidato (por embedding, por exemplo). O verificador só confirma ou
 * recusa o reaproveitamento e diz o motivo.
 */
@FunctionalInterface
public interface Verifier {

    /**
     * @param cached pergunta cuja resposta está no cache
     * @param incoming pergunta nova
     */
    Verdict verify(String cached, String incoming);
}
