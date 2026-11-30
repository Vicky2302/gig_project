package com.gigplatform.service;

import com.gigplatform.dto.request.LoginRequest;
import com.gigplatform.dto.request.RegisterRequest;
import com.gigplatform.dto.response.AuthUserResponse;
import com.gigplatform.dto.response.LoginResponse;
import com.gigplatform.entity.User;
import com.gigplatform.exception.BusinessRuleException;
import com.gigplatform.exception.UnauthorizedException;
import com.gigplatform.mapper.UserMapper;
import com.gigplatform.repository.UserRepository;
import com.gigplatform.security.JwtService;
import com.gigplatform.security.SecurityUtils;
import com.gigplatform.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    private final AuthenticationManager authenticationManager;

    @Transactional
    public LoginResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail().toLowerCase())) {
            throw new BusinessRuleException("Email is already registered");
        }
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new BusinessRuleException("Phone number is already registered");
        }

        User user = User.builder()
                .name(request.getName().trim())
                .email(request.getEmail().toLowerCase().trim())
                .phone(request.getPhone().trim())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .build();

        User saved = userRepository.save(user);
        return buildLoginResponse(saved);
    }

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail().toLowerCase().trim(),
                            request.getPassword()
                    )
            );
        } catch (Exception ex) {
            throw new UnauthorizedException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));

        return buildLoginResponse(user);
    }

    public AuthUserResponse getCurrentUser() {
        return userMapper.toAuthUserResponse(SecurityUtils.getCurrentUser());
    }

    private LoginResponse buildLoginResponse(User user) {
        String token = jwtService.generateToken(user);
        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .user(userMapper.toAuthUserResponse(user))
                .build();
    }
}
