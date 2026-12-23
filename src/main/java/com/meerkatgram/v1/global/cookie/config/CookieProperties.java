package com.meerkatgram.v1.global.cookie.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * `application.yaml`의 `cookie` 설정값
 * @param secure HTTPS에서만 쿠키를 전송할지 여부
 * @param refreshTokenName 리프레시 토큰 쿠키의 이름
 */
@ConfigurationProperties(prefix = "cookie")
public record CookieProperties(
    boolean secure, // cookie의 보안 사용 여부 실제 운영환경에선 true로 사용해야한다
    String refreshTokenName
) {}
