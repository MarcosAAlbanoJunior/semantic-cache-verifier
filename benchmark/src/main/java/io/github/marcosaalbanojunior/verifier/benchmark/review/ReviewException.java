package io.github.marcosaalbanojunior.verifier.benchmark.review;

/** Entrada que não dá para sortear ou avaliar. A mensagem vai direto para quem rodou o comando. */
final class ReviewException extends RuntimeException {

    ReviewException(String message) {
        super(message);
    }
}
