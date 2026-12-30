package io.github.marcosaalbanojunior.verifier;

import java.util.Optional;

/** Uma regra que pode recusar o reaproveitamento. Uma regra nunca aprova: ela recusa ou se abstém. */
public interface Rule {

    /** Nome curto e estável, que vai no {@link Verdict}. */
    String name();

    /**
     * @return o motivo da recusa, sem repetir o texto das perguntas, ou vazio se a regra não vê
     *     diferença
     */
    Optional<String> reject(Question cached, Question incoming);
}
