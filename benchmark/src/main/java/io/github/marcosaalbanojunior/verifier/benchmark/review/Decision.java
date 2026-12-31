package io.github.marcosaalbanojunior.verifier.benchmark.review;

import io.github.marcosaalbanojunior.verifier.Question;

/** Uma decisão do modo sombra lida de um span. */
record Decision(String cached, String incoming, boolean approved, String rule) {

    /** O par sem acento, caixa nem pontuação, para reconhecer o mesmo par em outra amostra. */
    Pair pair() {
        return new Pair(Question.of(cached).normalized(), Question.of(incoming).normalized());
    }

    record Pair(String cached, String incoming) {

        boolean isIdentical() {
            return cached.equals(incoming);
        }
    }
}
