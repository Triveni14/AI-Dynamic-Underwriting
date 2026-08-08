package com.ledgerline.underwriting.dto;

import java.util.List;

/** Internal transport object produced by RiskAssessmentService before persistence. */
public class AssessmentResult {
    private final int baseScore;
    private final List<RiskFactorDto> factors;
    private final int riskScore;
    private final String decision; // APPROVE | REVIEW | REJECT
    private final List<String> fraudFlags;
    private final String summary;

    public AssessmentResult(int baseScore, List<RiskFactorDto> factors, int riskScore,
                             String decision, List<String> fraudFlags, String summary) {
        this.baseScore = baseScore;
        this.factors = factors;
        this.riskScore = riskScore;
        this.decision = decision;
        this.fraudFlags = fraudFlags;
        this.summary = summary;
    }

    public int getBaseScore() { return baseScore; }
    public List<RiskFactorDto> getFactors() { return factors; }
    public int getRiskScore() { return riskScore; }
    public String getDecision() { return decision; }
    public List<String> getFraudFlags() { return fraudFlags; }
    public String getSummary() { return summary; }
}
