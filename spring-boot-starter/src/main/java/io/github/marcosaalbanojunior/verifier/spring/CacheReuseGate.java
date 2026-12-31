package io.github.marcosaalbanojunior.verifier.spring;

/**
 * O que a aplicação consulta quando o cache acha um candidato: a resposta guardada pode ser usada?
 *
 * <p>Diferente do {@link io.github.marcosaalbanojunior.verifier.Verifier}, o gate já leva em conta o
 * modo de operação e registra cada decisão.
 */
@FunctionalInterface
public interface CacheReuseGate {

    /**
     * @param cached pergunta cuja resposta está no cache
     * @param incoming pergunta nova
     * @return se a aplicação deve usar a resposta guardada
     */
    boolean allows(String cached, String incoming);
}
