package com.ledgerline.underwriting.service;

import com.ledgerline.underwriting.dto.*;
import com.ledgerline.underwriting.exception.ApiException;
import com.ledgerline.underwriting.model.Customer;
import com.ledgerline.underwriting.model.LoanApplication;
import com.ledgerline.underwriting.model.RiskFactor;
import com.ledgerline.underwriting.repository.CustomerRepository;
import com.ledgerline.underwriting.repository.LoanApplicationRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanApplicationService {

    private final LoanApplicationRepository loanApplicationRepository;
    private final CustomerRepository customerRepository;
    private final RiskAssessmentService riskAssessmentService;

    public LoanApplicationService(LoanApplicationRepository loanApplicationRepository,
                                   CustomerRepository customerRepository,
                                   RiskAssessmentService riskAssessmentService) {
        this.loanApplicationRepository = loanApplicationRepository;
        this.customerRepository = customerRepository;
        this.riskAssessmentService = riskAssessmentService;
    }

    private Customer currentCustomer(Authentication auth) {
        String email = ((User) auth.getPrincipal()).getUsername();
        return customerRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Account not found", HttpStatus.UNAUTHORIZED));
    }

    @Transactional
    public LoanApplicationResponse apply(LoanApplicationRequest req, Authentication auth) {
        Customer customer = currentCustomer(auth);

        AssessmentResult assessment = riskAssessmentService.assess(req);

        LoanApplication app = new LoanApplication();
        app.setApplicationCode(generateApplicationCode());
        app.setCustomer(customer);
        app.setLoanAmount(req.getLoanAmount());
        app.setMonthlyIncome(req.getMonthlyIncome());
        app.setEmploymentStatus(req.getEmploymentStatus());
        app.setEducation(req.getEducation());
        app.setWorkExperience(req.getWorkExperience());
        app.setCreditScore(req.getCreditScore());
        app.setRiskScore(assessment.getRiskScore());
        app.setDecision(assessment.getDecision());
        app.setDecisionSummary(assessment.getSummary());
        app.setRiskFactors(assessment.getFactors().stream()
                .map(f -> new RiskFactor(f.getName(), f.getDelta(), f.getNote()))
                .collect(Collectors.toList()));
        app.setFraudFlags(assessment.getFraudFlags());

        loanApplicationRepository.save(app);

        return toResponse(app, assessment.getBaseScore());
    }

    public List<LoanApplicationResponse> myApplications(Authentication auth) {
        Customer customer = currentCustomer(auth);
        return loanApplicationRepository.findByCustomerOrderByCreatedAtDesc(customer).stream()
                .map(a -> toResponse(a, 620))
                .collect(Collectors.toList());
    }

    public LoanApplicationResponse getByCode(String code, Authentication auth) {
        LoanApplication app = loanApplicationRepository.findByApplicationCode(code)
                .orElseThrow(() -> new ApiException("Application not found", HttpStatus.NOT_FOUND));

        Customer customer = currentCustomer(auth);
        boolean isOwner = app.getCustomer().getId().equals(customer.getId());
        boolean isAdmin = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (!isOwner && !isAdmin) {
            throw new ApiException("You do not have access to this application", HttpStatus.FORBIDDEN);
        }
        return toResponse(app, 620);
    }

    public List<LoanApplicationResponse> allApplications() {
        return loanApplicationRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(a -> toResponse(a, 620))
                .collect(Collectors.toList());
    }

    public AdminStatsResponse stats() {
        List<LoanApplication> all = loanApplicationRepository.findAll();
        long total = all.size();
        long approved = all.stream().filter(a -> "APPROVE".equals(a.getDecision())).count();
        long review = all.stream().filter(a -> "REVIEW".equals(a.getDecision())).count();
        long rejected = all.stream().filter(a -> "REJECT".equals(a.getDecision())).count();
        long fraud = all.stream().filter(a -> !a.getFraudFlags().isEmpty()).count();
        double avg = total == 0 ? 0 : all.stream().mapToInt(LoanApplication::getRiskScore).average().orElse(0);
        return new AdminStatsResponse(total, approved, review, rejected, fraud, Math.round(avg * 10.0) / 10.0);
    }

    private String generateApplicationCode() {
        long count = loanApplicationRepository.count();
        return "APP-" + (1000 + count + 1);
    }

    private LoanApplicationResponse toResponse(LoanApplication app, int baseScore) {
        LoanApplicationResponse res = new LoanApplicationResponse();
        res.setId(app.getApplicationCode());
        res.setCustomerName(app.getCustomer().getName());
        res.setLoanAmount(app.getLoanAmount());
        res.setMonthlyIncome(app.getMonthlyIncome());
        res.setEmploymentStatus(app.getEmploymentStatus());
        res.setEducation(app.getEducation());
        res.setWorkExperience(app.getWorkExperience());
        res.setCreditScore(app.getCreditScore());
        res.setRiskScore(app.getRiskScore());
        res.setBaseScore(baseScore);
        res.setDecision(app.getDecision());
        res.setDecisionSummary(app.getDecisionSummary());
        res.setRiskFactors(app.getRiskFactors().stream()
                .map(f -> new RiskFactorDto(f.getName(), f.getDelta(), f.getNote()))
                .collect(Collectors.toList()));
        res.setFraudFlags(app.getFraudFlags());
        res.setCreatedAt(app.getCreatedAt());
        return res;
    }
}
