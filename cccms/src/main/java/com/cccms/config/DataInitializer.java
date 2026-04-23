package com.cccms.config;

import com.cccms.model.AppUser;
import com.cccms.model.Role;
import com.cccms.repository.RoleRepository;
import com.cccms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            // Create roles if missing
            Role user = roleRepository.findByName("ROLE_USER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
            Role clerk = roleRepository.findByName("ROLE_CLERK").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_CLERK").build()));
            Role manager = roleRepository.findByName("ROLE_MANAGER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_MANAGER").build()));
            Role admin = roleRepository.findByName("ROLE_ADMIN").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_ADMIN").build()));
            roleRepository.findByName("ROLE_DRIVER").orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_DRIVER").build()));

            // Create an admin user if none exists
            if (userRepository.findByUsername("admin").isEmpty()) {
                AppUser a = new AppUser();
                a.setUsername("admin");
                a.setPassword(passwordEncoder.encode("admin")); // change password in production
                a.setRoles(Set.of(admin, manager));
                userRepository.save(a);
            }
        };
    }
}
