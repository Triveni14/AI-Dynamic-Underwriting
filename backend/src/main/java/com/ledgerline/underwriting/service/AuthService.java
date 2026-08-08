package com.ledgerline.underwriting.service;

import com.ledgerline.underwriting.dto.AuthResponse;
import com.ledgerline.underwriting.dto.LoginRequest;
import com.ledgerline.underwriting.dto.RegisterRequest;
import com.ledgerline.underwriting.exception.ApiException;
import com.ledgerline.underwriting.model.Customer;
import com.ledgerline.underwriting.model.Role;
import com.ledgerline.underwriting.repository.CustomerRepository;
import com.ledgerline.underwriting.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthService(CustomerRepository customerRepository, PasswordEncoder passwordEncoder,
                        AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.customerRepository = customerRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    public AuthResponse register(RegisterRequest req) {
        if (customerRepository.existsByEmail(req.getEmail())) {
            throw new ApiException("An account with this email already exists", HttpStatus.CONFLICT);
        }

        Customer customer = new Customer(
                req.getName(),
                req.getEmail(),
                passwordEncoder.encode(req.getPassword()),
                req.getPhone(),
                Role.CUSTOMER
        );
        customerRepository.save(customer);

        return buildAuthResponse(customer);
    }

    public AuthResponse login(LoginRequest req) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword())
        );

        Customer customer = customerRepository.findByEmail(req.getEmail())
                .orElseThrow(() -> new ApiException("Invalid email or password", HttpStatus.UNAUTHORIZED));

        return buildAuthResponse(customer);
    }

    private AuthResponse buildAuthResponse(Customer customer) {
        User principal = new User(customer.getEmail(), customer.getPassword(), java.util.List.of());
        String token = jwtUtil.generateToken(principal, Map.of("role", customer.getRole().name()));
        return new AuthResponse(token, customer.getId(), customer.getName(), customer.getEmail(), customer.getRole().name());
    }
}
