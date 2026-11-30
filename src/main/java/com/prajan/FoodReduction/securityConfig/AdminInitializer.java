package com.prajan.FoodReduction.securityConfig;

import com.prajan.FoodReduction.enums.Role;
import com.prajan.FoodReduction.enums.provider;
import com.prajan.FoodReduction.model.UserIn;
import com.prajan.FoodReduction.repository.UserInRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class AdminInitializer {

    private final UserInRepository repo;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner initAdmin() {
        return args -> {

            if (repo.findByEmail("admin@gmail.com").isEmpty()) {

                UserIn admin = UserIn.builder()
                        .email("admin@gmail.com")
                        .password(passwordEncoder.encode("admin123"))
                        .provider(provider.EMAIL)
                        .role(Role.ADMIN)
                        .profileCompleted(true)
                        .build();

                repo.save(admin);

                System.out.println("ADMIN CREATED");
            }
        };
    }
}