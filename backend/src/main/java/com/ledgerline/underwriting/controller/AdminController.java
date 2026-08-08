package com.ledgerline.underwriting.controller;

import com.ledgerline.underwriting.dto.AdminStatsResponse;
import com.ledgerline.underwriting.dto.LoanApplicationResponse;
import com.ledgerline.underwriting.service.LoanApplicationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final LoanApplicationService loanApplicationService;

    public AdminController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @GetMapping("/loans")
    public ResponseEntity<List<LoanApplicationResponse>> allLoans() {
        return ResponseEntity.ok(loanApplicationService.allApplications());
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> stats() {
        return ResponseEntity.ok(loanApplicationService.stats());
    }
}
