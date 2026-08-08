package com.ledgerline.underwriting.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "loan_applications")
public class LoanApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String applicationCode;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal loanAmount;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal monthlyIncome;

    @Column(nullable = false, length = 30)
    private String employmentStatus;

    @Column(nullable = false, length = 30)
    private String education;

    @Column(nullable = false)
    private Double workExperience;

    /** Nullable: applicants with no credit history submit null here. */
    @Column
    private Integer creditScore;

    @Column(nullable = false)
    private Integer riskScore;

    @Column(nullable = false, length = 20)
    private String decision; // APPROVE | REVIEW | REJECT

    @Column(nullable = false, length = 500)
    private String decisionSummary;

    @ElementCollection
    @CollectionTable(name = "loan_application_risk_factors", joinColumns = @JoinColumn(name = "loan_application_id"))
    @OrderColumn(name = "position")
    private List<RiskFactor> riskFactors = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "loan_application_fraud_flags", joinColumns = @JoinColumn(name = "loan_application_id"))
    @Column(name = "flag", length = 255)
    @OrderColumn(name = "position")
    private List<String> fraudFlags = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public LoanApplication() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getApplicationCode() { return applicationCode; }
    public void setApplicationCode(String applicationCode) { this.applicationCode = applicationCode; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }

    public BigDecimal getLoanAmount() { return loanAmount; }
    public void setLoanAmount(BigDecimal loanAmount) { this.loanAmount = loanAmount; }

    public BigDecimal getMonthlyIncome() { return monthlyIncome; }
    public void setMonthlyIncome(BigDecimal monthlyIncome) { this.monthlyIncome = monthlyIncome; }

    public String getEmploymentStatus() { return employmentStatus; }
    public void setEmploymentStatus(String employmentStatus) { this.employmentStatus = employmentStatus; }

    public String getEducation() { return education; }
    public void setEducation(String education) { this.education = education; }

    public Double getWorkExperience() { return workExperience; }
    public void setWorkExperience(Double workExperience) { this.workExperience = workExperience; }

    public Integer getCreditScore() { return creditScore; }
    public void setCreditScore(Integer creditScore) { this.creditScore = creditScore; }

    public Integer getRiskScore() { return riskScore; }
    public void setRiskScore(Integer riskScore) { this.riskScore = riskScore; }

    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }

    public String getDecisionSummary() { return decisionSummary; }
    public void setDecisionSummary(String decisionSummary) { this.decisionSummary = decisionSummary; }

    public List<RiskFactor> getRiskFactors() { return riskFactors; }
    public void setRiskFactors(List<RiskFactor> riskFactors) { this.riskFactors = riskFactors; }

    public List<String> getFraudFlags() { return fraudFlags; }
    public void setFraudFlags(List<String> fraudFlags) { this.fraudFlags = fraudFlags; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
