package com.ledgerline.underwriting.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class LoanApplicationRequest {

    @NotBlank(message = "Applicant name is required")
    private String customerName;

    @NotNull(message = "Loan amount is required")
    @DecimalMin(value = "1", message = "Loan amount must be greater than 0")
    private BigDecimal loanAmount;

    @NotNull(message = "Monthly income is required")
    @DecimalMin(value = "0", message = "Monthly income cannot be negative")
    private BigDecimal monthlyIncome;

    @NotBlank(message = "Employment status is required")
    private String employmentStatus;

    @NotBlank(message = "Education level is required")
    private String education;

    @NotNull(message = "Work experience is required")
    private Double workExperience;

    /** Optional: null means no credit history on file. */
    private Integer creditScore;

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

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
}
