package com.ledgerline.underwriting.controller;

import com.ledgerline.underwriting.dto.LoanApplicationRequest;
import com.ledgerline.underwriting.dto.LoanApplicationResponse;
import com.ledgerline.underwriting.service.LoanApplicationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanApplicationService loanApplicationService;

    public LoanController(LoanApplicationService loanApplicationService) {
        this.loanApplicationService = loanApplicationService;
    }

    @PostMapping("/apply")
    public ResponseEntity<LoanApplicationResponse> apply(@Valid @RequestBody LoanApplicationRequest request,
                                                           Authentication auth) {
        return ResponseEntity.ok(loanApplicationService.apply(request, auth));
    }

    @GetMapping("/my")
    public ResponseEntity<List<LoanApplicationResponse>> myApplications(Authentication auth) {
        return ResponseEntity.ok(loanApplicationService.myApplications(auth));
    }

    @GetMapping("/{code}")
    public ResponseEntity<LoanApplicationResponse> getOne(@PathVariable String code, Authentication auth) {
        return ResponseEntity.ok(loanApplicationService.getByCode(code, auth));
    }
}
