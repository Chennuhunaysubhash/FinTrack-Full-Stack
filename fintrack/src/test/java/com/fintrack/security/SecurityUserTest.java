package com.fintrack.security;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SecurityUserTest {

    @Test
    void constructor_shouldCreateUserDetailsWithAuthorities() {
        SecurityUser user = new SecurityUser(
                "user1", "john@test.com", "encodedPassword",
                List.of("USER"), true
        );

        assertEquals("user1", user.getId());
        assertEquals("john@test.com", user.getEmail());
        assertEquals("encodedPassword", user.getPassword());
        assertEquals("john@test.com", user.getUsername());
        assertTrue(user.isEnabled());
        assertTrue(user.isAccountNonExpired());
        assertTrue(user.isAccountNonLocked());
        assertTrue(user.isCredentialsNonExpired());
        assertEquals(1, user.getAuthorities().size());
        assertEquals("ROLE_USER", user.getAuthorities().iterator().next().getAuthority());
    }

    @Test
    void constructor_withMultipleRoles_shouldCreateMultipleAuthorities() {
        SecurityUser user = new SecurityUser(
                "user1", "admin@test.com", "encodedPassword",
                List.of("USER", "ADMIN"), true
        );

        assertEquals(2, user.getAuthorities().size());
        var authorities = user.getAuthorities();
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void inactiveUser_shouldNotBeEnabled() {
        SecurityUser user = new SecurityUser(
                "user1", "john@test.com", "encodedPassword",
                List.of("USER"), false
        );

        assertFalse(user.isEnabled());
        assertFalse(user.isAccountNonExpired());
        assertFalse(user.isAccountNonLocked());
        assertFalse(user.isCredentialsNonExpired());
    }
}
