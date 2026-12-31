package io.github.marcosaalbanojunior.verifier.benchmark.review;

import java.util.Map;

/** O resultado de uma amostra revisada, comparado com o limite do ADR-0004. */
record Evaluation(int approvals, int falseApprovals, int rejections, int lostParaphrases) {

    static final int MAX_FALSE_APPROVALS = 2;

    /**
     * @param approvedById decisão do verificador
     * @param reusableById resposta de quem revisou: a resposta guardada serve?
     */
    static Evaluation of(Map<String, Boolean> approvedById, Map<String, Boolean> reusableById) {
        if (!approvedById.keySet().equals(reusableById.keySet())) {
            throw new ReviewException("os ids da revisão e do gabarito são diferentes");
        }
        int approvals = 0;
        int falseApprovals = 0;
        int rejections = 0;
        int lostParaphrases = 0;
        for (Map.Entry<String, Boolean> entry : approvedById.entrySet()) {
            boolean reusable = reusableById.get(entry.getKey());
            if (entry.getValue()) {
                approvals++;
                falseApprovals += reusable ? 0 : 1;
            } else {
                rejections++;
                lostParaphrases += reusable ? 1 : 0;
            }
        }
        if (approvals != Sample.APPROVALS) {
            throw new ReviewException("o limite vale para " + Sample.APPROVALS + " aprovações, e a amostra tem "
                    + approvals);
        }
        return new Evaluation(approvals, falseApprovals, rejections, lostParaphrases);
    }

    boolean passed() {
        return falseApprovals <= MAX_FALSE_APPROVALS;
    }

    /** Limite superior exato (Clopper-Pearson) da taxa de falsas aprovações, unilateral, com 95% de confiança. */
    double upperBound() {
        if (falseApprovals == approvals) {
            return 1;
        }
        double low = 0;
        double high = 1;
        for (int i = 0; i < 60; i++) {
            double middle = (low + high) / 2;
            if (probabilityOfAtMost(falseApprovals, approvals, middle) > 0.05) {
                low = middle;
            } else {
                high = middle;
            }
        }
        return high;
    }

    private static double probabilityOfAtMost(int errors, int n, double rate) {
        double term = Math.pow(1 - rate, n);
        double sum = term;
        for (int k = 1; k <= errors; k++) {
            term *= (double) (n - k + 1) / k * rate / (1 - rate);
            sum += term;
        }
        return sum;
    }
}
