package com.cccms.controller;

import com.cccms.dto.LoginRequest;
import com.cccms.dto.RegisterRequest;
import com.cccms.model.AppUser;
import com.cccms.model.Role;
import com.cccms.repository.RoleRepository;
import com.cccms.repository.UserRepository;
import com.cccms.repository.EmployeeRepository;
import com.cccms.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashSet;
import java.util.Set;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        try {
            // Authenticate any user (both regular users and employees)
            var auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.getUsername(), req.getPassword())
            );
            String token = tokenProvider.createToken(auth.getName(), auth.getAuthorities());
            return ResponseEntity.ok(java.util.Map.of("token", token));
        } catch (AuthenticationException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid credentials");
        }
    }

    /**
     * PUBLIC: Users can register as regular users (ROLE_USER)
     * This allows customers to book and track consignments
     * Employees (ADMIN, MANAGER, CLERK, DRIVER) are created only by admins
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        // Only allow ROLE_USER registration
        if (req.getRole() != null && !req.getRole().equals("ROLE_USER")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                "Only regular user registration is allowed. " +
                "Employee accounts (Admin, Manager, Clerk, Driver) can only be created by administrators."
            );
        }

        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        AppUser u = new AppUser();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));

        Set<Role> roles = new HashSet<>();
        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseGet(() -> roleRepository.save(Role.builder().name("ROLE_USER").build()));
        roles.add(userRole);
        u.setRoles(roles);
        userRepository.save(u);

        return ResponseEntity.ok("User registered successfully. You can now login and book consignments.");
    }

    /**
     * ADMIN ONLY: Create user account for an employee
     * This is called internally when admin creates an employee
     */
    @PostMapping("/register-internal")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> registerInternal(@RequestBody RegisterRequest req) {
        if (userRepository.findByUsername(req.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        AppUser u = new AppUser();
        u.setUsername(req.getUsername());
        u.setPassword(passwordEncoder.encode(req.getPassword()));

        Set<Role> roles = new HashSet<>();
        String roleName = req.getRole() == null ? "ROLE_USER" : req.getRole();
        Role r = roleRepository.findByName(roleName)
            .orElseGet(() -> roleRepository.save(Role.builder().name(roleName).build()));
        roles.add(r);
        u.setRoles(roles);
        userRepository.save(u);
        return ResponseEntity.ok("User registered for employee");
    }
}
