package com.gigplatform.mapper;

import com.gigplatform.dto.response.AuthUserResponse;
import com.gigplatform.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public AuthUserResponse toAuthUserResponse(User user) {
        return AuthUserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .phone(user.getPhone())
                .role(user.getRole())
                .build();
    }
}
