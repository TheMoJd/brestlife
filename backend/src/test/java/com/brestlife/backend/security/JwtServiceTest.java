package com.brestlife.backend.security;

import com.brestlife.backend.entity.UserEntity;
import com.brestlife.generate.dto.User;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.security.SignatureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    private static final String SECRET = Base64.getEncoder()
            .encodeToString("0123456789abcdef0123456789abcdef".getBytes());
    private static final String OTHER_SECRET = Base64.getEncoder()
            .encodeToString("fedcba9876543210fedcba9876543210".getBytes());

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = newService(SECRET, 60_000L);
    }

    @Test
    void generatedTokenCarriesSubjectRoleAndUserId() {
        UserEntity admin = user(7, "admin@brestlife.test", User.RoleEnum.ADMIN);

        String token = jwtService.generateToken(admin);

        assertEquals("admin@brestlife.test", jwtService.extractUsername(token));
        assertEquals("ADMIN", jwtService.extractClaim(token, c -> c.get("role", String.class)));
        Integer userId = jwtService.extractClaim(token, c -> c.get("userId", Integer.class));
        assertEquals(7, userId);
    }

    @Test
    void tokenIsValidOnlyForItsOwner() {
        UserEntity owner = user(1, "owner@brestlife.test", User.RoleEnum.STUDENT);
        UserEntity someoneElse = user(2, "other@brestlife.test", User.RoleEnum.STUDENT);

        String token = jwtService.generateToken(owner);

        assertTrue(jwtService.isTokenValid(token, owner));
        assertFalse(jwtService.isTokenValid(token, someoneElse));
    }

    @Test
    void expiredTokenIsRejected() {
        JwtService shortLived = newService(SECRET, -1_000L);
        UserEntity student = user(3, "student@brestlife.test", User.RoleEnum.STUDENT);

        String token = shortLived.generateToken(student);

        assertThrows(ExpiredJwtException.class, () -> jwtService.isTokenValid(token, student));
    }

    @Test
    void tokenSignedWithAnotherKeyIsRejected() {
        UserEntity student = user(4, "student@brestlife.test", User.RoleEnum.STUDENT);
        String forged = newService(OTHER_SECRET, 60_000L).generateToken(student);

        assertThrows(SignatureException.class, () -> jwtService.extractUsername(forged));
    }

    private static JwtService newService(String secret, long expirationMs) {
        JwtService service = new JwtService();
        ReflectionTestUtils.setField(service, "secretKey", secret);
        ReflectionTestUtils.setField(service, "jwtExpiration", expirationMs);
        return service;
    }

    private static UserEntity user(int id, String email, User.RoleEnum role) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setName("Test user");
        user.setEmail(email);
        user.setPassword("not-used");
        user.setRole(role);
        return user;
    }
}
