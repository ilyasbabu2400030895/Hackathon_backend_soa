package com.buildasset.contractor.service;

import com.buildasset.contractor.entity.Contractor;
import com.buildasset.contractor.repository.ContractorRepository;
import com.buildasset.contractor.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final ContractorRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            ContractorRepository repository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public String login(String email, String password) {

        Contractor contractor = repository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Invalid email or password"));

        if (!passwordEncoder.matches(
                password,
                contractor.getPassword())) {

            throw new RuntimeException(
                    "Invalid email or password");
        }

        return jwtService.generateToken(
                contractor.getEmail(),
                contractor.getRole());
    }
}