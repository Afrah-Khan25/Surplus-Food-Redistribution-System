package com.foodforall.lof.controller;

import com.foodforall.lof.dto.RegisterRequest;
import com.foodforall.lof.entity.Donor;
import com.foodforall.lof.entity.User;
import com.foodforall.lof.repository.DonorRepository;
import com.foodforall.lof.repository.UserRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(@Valid @RequestBody RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        Long donorId = null;
        if (request.getRole() == User.Role.DONOR) {
            Donor donor = donorRepository.save(Donor.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .build());
            donorId = donor.getId();
        }
        User user = userRepository.save(User.builder()
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .name(request.getName())
                .role(request.getRole())
                .donorId(donorId)
                .build());
        Map<String, Object> resp = new HashMap<>();
        resp.put("id", user.getId());
        resp.put("email", user.getEmail());
        resp.put("name", user.getName());
        resp.put("role", user.getRole().name());
        resp.put("donorId", donorId);
        return resp;
    }

    @GetMapping("/me")
    public Map<String, Object> me(@AuthenticationPrincipal UserDetails principal) {
        if (principal == null) return Map.of();
        User user = userRepository.findByEmail(principal.getUsername()).orElse(null);
        if (user == null) return Map.of("email", principal.getUsername());
        return Map.of(
                "id", user.getId(),
                "email", user.getEmail(),
                "name", user.getName(),
                "role", user.getRole().name(),
                "donorId", user.getDonorId() != null ? user.getDonorId() : ""
        );
    }
}
