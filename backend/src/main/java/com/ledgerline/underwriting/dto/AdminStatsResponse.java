package com.ledgerline.underwriting.dto;

public class AdminStatsResponse {
    private long totalApplications;
    private long approved;
    private long review;
    private long rejected;
    private long fraudAlerts;
    private double averageRiskScore;

    public AdminStatsResponse(long totalApplications, long approved, long review, long rejected,
                               long fraudAlerts, double averageRiskScore) {
        this.totalApplications = totalApplications;
        this.approved = approved;
        this.review = review;
        this.rejected = rejected;
        this.fraudAlerts = fraudAlerts;
        this.averageRiskScore = averageRiskScore;
    }

    public long getTotalApplications() { return totalApplications; }
    public long getApproved() { return approved; }
    public long getReview() { return review; }
    public long getRejected() { return rejected; }
    public long getFraudAlerts() { return fraudAlerts; }
    public double getAverageRiskScore() { return averageRiskScore; }
}
