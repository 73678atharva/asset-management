package com.assetmanagement.user.config;

import com.assetmanagement.user.entity.User;
import com.assetmanagement.user.Enums.Role;
import com.assetmanagement.user.repository.UserRepository;
import com.assetmanagement.user.util.UserIdentifiers;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public AdminBootstrap(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          @Value("${app.bootstrap.admin.email}") String adminEmail,
                          @Value("${app.bootstrap.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (userRepository.existsByRole(Role.ADMIN)) {
            return;
        }
        if (adminEmail.isBlank()) {
            log.warn("No ADMIN user exists and ADMIN_EMAIL is not set. "
                    + "Set ADMIN_EMAIL and ADMIN_PASSWORD and restart to create the first admin.");
            return;
        }
        if (adminPassword.length() < 8) {
            throw new IllegalStateException("ADMIN_PASSWORD must be at least 8 characters");
        }

        User admin = new User(
                "System",
                "Administrator",
                UserIdentifiers.normalizeEmail(adminEmail),
                passwordEncoder.encode(adminPassword),
                UserIdentifiers.newEmployeeCode("ADM"),
                Role.ADMIN,
                true);
        userRepository.save(admin);
        log.info("Bootstrap ADMIN created for {}. Remove ADMIN_PASSWORD from your environment now.",
                admin.getEmail());
    }
}