package com.gigplatform.security;

import com.gigplatform.entity.Role;
import com.gigplatform.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class JwtServiceTest {

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void generateToken_containsUserEmailAndRole() {
        User user = User.builder()
                .id(1L)
                .name("Test Worker")
                .email("jwt@example.com")
                .phone("9876543250")
                .password(passwordEncoder.encode("Password1"))
                .role(Role.ROLE_WORKER)
                .build();

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractEmail(token)).isEqualTo("jwt@example.com");
        assertThat(jwtService.extractRole(token)).isEqualTo(Role.ROLE_WORKER);
    }
}
