package com.foodforall.lof.config;

import com.foodforall.lof.entity.Donor;
import com.foodforall.lof.entity.User;
import com.foodforall.lof.repository.DonorRepository;
import com.foodforall.lof.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
@RequiredArgsConstructor
public class DataLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final DonorRepository donorRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.findByEmail("admin@lof.test").isEmpty()) {
            userRepository.save(User.builder()
                    .email("admin@lof.test")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .name("Admin")
                    .role(User.Role.ADMIN)
                    .build());
        }
        if (userRepository.findByEmail("donor@lof.test").isEmpty()) {
            Donor donor = donorRepository.save(Donor.builder()
                    .name("Demo Donor Cafe")
                    .email("donor@lof.test")
                    .address("123 Main St")
                    .latitude(40.7128)
                    .longitude(-74.0060)
                    .build());
            userRepository.save(User.builder()
                    .email("donor@lof.test")
                    .passwordHash(passwordEncoder.encode("donor123"))
                    .name("Demo Donor")
                    .role(User.Role.DONOR)
                    .donorId(donor.getId())
                    .build());
        }
        if (userRepository.findByEmail("receiver@lof.test").isEmpty()) {
            userRepository.save(User.builder()
                    .email("receiver@lof.test")
                    .passwordHash(passwordEncoder.encode("receiver123"))
                    .name("NGO Receiver")
                    .role(User.Role.RECEIVER)
                    .build());
        }
    }
}
