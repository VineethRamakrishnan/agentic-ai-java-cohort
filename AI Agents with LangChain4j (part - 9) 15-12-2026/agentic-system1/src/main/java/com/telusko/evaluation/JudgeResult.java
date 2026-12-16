package com.telusko.evaluation;

public record JudgeResult(
        int accuracy,
        int clarity,
        int relevance,
        String feedback
) {
    public double averageScore() {

        return (accuracy + clarity + relevance) / 3.0;
    }

    public boolean validScores() {

        return accuracy >= 0 && accuracy <= 10

                && clarity >= 0 && clarity <= 10

                && relevance >= 0 && relevance <= 10;
    }
}
