package com.cccms;

import com.cccms.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class AuthenticationServiceTest {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserRepository userRepository;

    /**
     * Test: Admin can login with correct credentials
     */
    @Test
    public void testAdminLoginSuccess() {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken("admin", "admin")
        );
        assertTrue(auth.isAuthenticated());
        assertEquals("admin", auth.getName());
    }

    /**
     * Test: Invalid username throws authentication exception
     */
    @Test
    public void testLoginWithInvalidUsername() {
        assertThrows(AuthenticationException.class, () -> {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken("invalid_user", "password")
            );
        });
    }

    /**
     * Test: Invalid password throws authentication exception
     */
    @Test
    public void testLoginWithInvalidPassword() {
        assertThrows(AuthenticationException.class, () -> {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken("admin", "wrongpassword")
            );
        });
    }

    /**
     * Test: User exists in database after creation
     */
    @Test
    public void testUserExistsInDatabase() {
        var user = userRepository.findByUsername("admin");
        assertTrue(user.isPresent());
        assertEquals("admin", user.get().getUsername());
    }
}
