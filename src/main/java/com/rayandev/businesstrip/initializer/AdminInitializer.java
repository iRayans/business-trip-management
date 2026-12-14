package com.rayandev.businesstrip.initializer;

import com.rayandev.businesstrip.entites.User;
import com.rayandev.businesstrip.entites.enums.UserRole;
import com.rayandev.businesstrip.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "app.admin.bootstrap-enabled",
        havingValue = "true"
)
@RequiredArgsConstructor
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.username}")
    private String username;

    @Value("${app.admin.password}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) {
            return;
        }
        if (username.isBlank() || password.isBlank()) {
            throw new IllegalStateException(
                    "Administrator bootstrap credentials are missing"
            );
        }

        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role(UserRole.ADMIN)
                .isActive(true)
                .build();
        userRepository.save(user);
    }
}