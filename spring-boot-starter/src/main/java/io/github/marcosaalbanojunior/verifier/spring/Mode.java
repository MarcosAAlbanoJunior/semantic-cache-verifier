package io.github.marcosaalbanojunior.verifier.spring;

/** O que o {@link CacheReuseGate} faz com a decisão do verificador. */
public enum Mode {

    /** Registra a decisão e sempre deixa usar a resposta guardada. */
    SHADOW,

    /** Registra e aplica a decisão. Se o verificador falhar, recusa. */
    ENFORCE
}
