package com.ledgerline.underwriting.service;

import com.ledgerline.underwriting.dto.AssessmentResult;
import com.ledgerline.underwriting.dto.LoanApplicationRequest;
import com.ledgerline.underwriting.dto.RiskFactorDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Module 3 - Risk Assessment: rule-based engine using alternative data
 * (employment, education, work experience) alongside traditional credit data.
 * This is the single source of truth for scoring; the React frontend no longer
 * computes scores itself, it only renders what this service returns.
 */
@Service
public class RiskAssessmentService {

    private static final int BASE_SCORE = 620;
    private static final int MIN_SCORE = 300;
    private static final int MAX_SCORE = 900;

    public AssessmentResult assess(LoanApplicationRequest req) {
        List<RiskFactorDto> factors = new ArrayList<>();
        factors.add(scoreEmployment(req.getEmploymentStatus()));
        factors.add(scoreEducation(req.getEducation()));
        factors.add(scoreExperience(req.getWorkExperience()));
        factors.add(scoreCredit(req.getCreditScore()));
        factors.add(scoreDebtToIncome(req.getLoanAmount(), req.getMonthlyIncome()));

        int total = BASE_SCORE;
        for (RiskFactorDto f : factors) total += f.getDelta();
        int riskScore = Math.max(MIN_SCORE, Math.min(MAX_SCORE, total));

        List<String> fraudFlags = detectFraudSignals(req);

        String decision;
        if (!fraudFlags.isEmpty()) {
            decision = "REJECT";
        } else if (riskScore >= 700) {
            decision = "APPROVE";
        } else if (riskScore < 550) {
            decision = "REJECT";
        } else {
            decision = "REVIEW";
        }

        String summary = switch (decision) {
            case "APPROVE" -> "The applicant's alternative and financial data indicate low default risk.";
            case "REJECT" -> !fraudFlags.isEmpty()
                    ? "The application was flagged for suspicious or inconsistent data."
                    : "The applicant's data indicates elevated default risk.";
            default -> "Mixed signals in the applicant's data require manual underwriter review.";
        };

        return new AssessmentResult(BASE_SCORE, factors, riskScore, decision, fraudFlags, summary);
    }

    private RiskFactorDto scoreEmployment(String status) {
        if (status == null) return new RiskFactorDto("Employment status", 0, "Employment status not provided");
        return switch (status) {
            case "Salaried" -> new RiskFactorDto("Employment status", 45, "Stable salaried income");
            case "Self-Employed" -> new RiskFactorDto("Employment status", 10, "Variable self-employed income");
            case "Business Owner" -> new RiskFactorDto("Employment status", 15, "Business income, moderate volatility");
            case "Unemployed" -> new RiskFactorDto("Employment status", -70, "No verifiable income source");
            case "Student" -> new RiskFactorDto("Employment status", -30, "Limited independent income history");
            default -> new RiskFactorDto("Employment status", 0, "Employment status not weighted");
        };
    }

    private RiskFactorDto scoreEducation(String level) {
        if (level == null) return new RiskFactorDto("Education level", 0, "Education not provided");
        return switch (level) {
            case "Bachelor's" -> new RiskFactorDto("Education level", 12, "Degree correlates with income stability");
            case "Master's" -> new RiskFactorDto("Education level", 18, "Advanced degree correlates with income stability");
            case "Doctorate" -> new RiskFactorDto("Education level", 20, "Advanced degree correlates with income stability");
            default -> new RiskFactorDto("Education level", 0, "Baseline education level");
        };
    }

    private RiskFactorDto scoreExperience(Double years) {
        double y = years == null ? 0 : years;
        if (y >= 10) return new RiskFactorDto("Work experience", 30, y + " years — long, stable work history");
        if (y >= 5) return new RiskFactorDto("Work experience", 20, y + " years — established work history");
        if (y >= 2) return new RiskFactorDto("Work experience", 8, y + " years — building work history");
        return new RiskFactorDto("Work experience", -15, y + " years — limited work history");
    }

    private RiskFactorDto scoreCredit(Integer creditScore) {
        if (creditScore == null || creditScore == 0) {
            return new RiskFactorDto("Credit history", -10, "No credit history on file — evaluated on alternative data");
        }
        int c = creditScore;
        if (c >= 750) return new RiskFactorDto("Credit history", 90, "Credit score " + c + " — excellent");
        if (c >= 680) return new RiskFactorDto("Credit history", 55, "Credit score " + c + " — good");
        if (c >= 600) return new RiskFactorDto("Credit history", 15, "Credit score " + c + " — fair");
        return new RiskFactorDto("Credit history", -60, "Credit score " + c + " — poor");
    }

    private RiskFactorDto scoreDebtToIncome(BigDecimal loanAmount, BigDecimal monthlyIncome) {
        if (monthlyIncome == null || monthlyIncome.compareTo(BigDecimal.ZERO) <= 0) {
            return new RiskFactorDto("Debt-to-income", -40, "Monthly income not verifiable");
        }
        BigDecimal annualIncome = monthlyIncome.multiply(BigDecimal.valueOf(12));
        BigDecimal ratio = loanAmount.divide(annualIncome, 4, RoundingMode.HALF_UP);
        int pct = ratio.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValue();

        if (ratio.compareTo(BigDecimal.valueOf(0.3)) <= 0) {
            return new RiskFactorDto("Debt-to-income", 40, "Requested amount is " + pct + "% of annual income");
        }
        if (ratio.compareTo(BigDecimal.valueOf(0.6)) <= 0) {
            return new RiskFactorDto("Debt-to-income", 10, "Requested amount is " + pct + "% of annual income");
        }
        if (ratio.compareTo(BigDecimal.ONE) <= 0) {
            return new RiskFactorDto("Debt-to-income", -25, "Requested amount is " + pct + "% of annual income");
        }
        return new RiskFactorDto("Debt-to-income", -55, "Requested amount is " + pct + "% of annual income — high leverage");
    }

    private List<String> detectFraudSignals(LoanApplicationRequest req) {
        List<String> flags = new ArrayList<>();
        BigDecimal income = req.getMonthlyIncome();
        BigDecimal loan = req.getLoanAmount();
        double exp = req.getWorkExperience() == null ? 0 : req.getWorkExperience();

        if (income != null && income.compareTo(BigDecimal.ZERO) > 0 && loan != null) {
            BigDecimal multiple = loan.divide(income, 4, RoundingMode.HALF_UP);
            if (multiple.compareTo(BigDecimal.valueOf(40)) > 0) {
                flags.add("Requested amount is disproportionate to stated monthly income");
            }
        }
        if ("Unemployed".equals(req.getEmploymentStatus()) && income != null
                && income.compareTo(BigDecimal.valueOf(30000)) > 0) {
            flags.add("High stated income inconsistent with unemployed status");
        }
        if (exp > 0 && exp < 1 && "Business Owner".equals(req.getEmploymentStatus())) {
            flags.add("Business ownership claimed with under 1 year experience");
        }
        if (req.getCreditScore() != null && (req.getCreditScore() < 300 || req.getCreditScore() > 900)) {
            flags.add("Credit score outside valid range");
        }
        return flags;
    }
}
