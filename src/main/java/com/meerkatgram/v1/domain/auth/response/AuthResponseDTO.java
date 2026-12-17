package com.meerkatgram.v1.domain.auth.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.response.UserResponseDTO;

public record AuthResponseDTO(
    UserResponseDTO user,
    String accessToken,
    // 직렬화: 다른 곳에서 전달하거나 저장할 수 있는 형태로 변환하는 것
    @JsonIgnore // JSON으로 직렬화(Serialize)
    String refreshToken
) {
    public static AuthResponseDTO from(User user, String accessToken, String refreshToken) {
        return new AuthResponseDTO(
            UserResponseDTO.from(user),
            accessToken,
            refreshToken
        );
    }
}
