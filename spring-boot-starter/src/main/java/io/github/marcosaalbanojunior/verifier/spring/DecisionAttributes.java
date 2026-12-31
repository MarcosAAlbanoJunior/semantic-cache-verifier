package io.github.marcosaalbanojunior.verifier.spring;

/** Nomes da observação de cada decisão e dos seus atributos. São estáveis: quem lê os traces depende deles. */
public final class DecisionAttributes {

    /** Nome da observação e da métrica. */
    public static final String NAME = "semantic.cache.verifier.decision";

    /** {@code approved}, {@code rejected} ou {@code error}, se o verificador lançou exceção. */
    public static final String OUTCOME = "semantic.cache.verifier.outcome";

    /** Regra que decidiu, ou {@code none} em caso de erro. */
    public static final String RULE = "semantic.cache.verifier.rule";

    /** Modo de operação em que a decisão foi tomada. */
    public static final String MODE = "semantic.cache.verifier.mode";

    /** Pergunta guardada no cache. Só existe com {@code semantic-cache-verifier.observation.include-questions}. */
    public static final String CACHED_QUESTION = "semantic.cache.verifier.question.cached";

    /** Pergunta nova. Só existe com {@code semantic-cache-verifier.observation.include-questions}. */
    public static final String INCOMING_QUESTION = "semantic.cache.verifier.question.incoming";

    private DecisionAttributes() {}
}
