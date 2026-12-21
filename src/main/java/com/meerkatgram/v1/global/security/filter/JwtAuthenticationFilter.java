package com.meerkatgram.v1.global.security.filter;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import com.meerkatgram.v1.global.security.jwt.constant.JwtPayloadDTO;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Access Token을 검증하고 인증 정보를 SecurityContext에 저장하는 필터
 *  - 토큰이 없으면 비인증 상태로 통과 (접근 제어는 컨트롤러의 `@PreAuthorize`에서 처리)
 *  - 토큰이 유효하지 않으면 401 응답
 */
@Slf4j
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtProvider jwtProvider;
    private final JwtProperties jwtProperties;
    private final ObjectMapper objectMapper;

    /**
     * 요청마다 딱 한 번 실행되는 메소드
     */
    @Override
    protected void doFilterInternal(
        @NonNull HttpServletRequest request,
        @NonNull HttpServletResponse response,
        @NonNull FilterChain filterChain)
        throws ServletException, IOException {
        // 헤더에서 Access Token 추출
        Optional<String> accessToken = this.extractAccessTokenFromHeader(request);

        if(accessToken.isPresent()) {
            try {
                // Access Token 검증 및 payload 추출
                JwtPayloadDTO payloadDTO = jwtProvider.extractAccessTokenClaims(accessToken.get());

                // 인증 정보 생성 (회원 PK, 비밀번호X, 권한)
                //  - Controller에서 'authentication.getName()' 을 통해서 회원 PK 획득 가능
                //               String.valueOf(payloadDTO.userId()) <- 회원 PK
                //  -`hasRole('SUPER')`를 통해 권한을 획득 가능
                Authentication authentication = new UsernamePasswordAuthenticationToken(
                  String.valueOf(payloadDTO.userId()), // 인증정보의 이름을 유저 PK 담아 name으로 사용함
                  null, // 비밀번호 안하겠다는 의미
                  List.of(new SimpleGrantedAuthority("ROLE_" + payloadDTO.role())) // SpringSecurity의 규칙
                    // 유저의 권한과 관련된 것 1. Role 2. authority
                );

                // Spring Security Context에 생성한 인증정보 저장
                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (BusinessException e) {
                 log.debug(e.getMessage(), e);
                 this.writeErrorResponse(response, e.getCustomErrorCode());
                 return;
            }
        }
        // 우리의 비지니스 로직이고 이게 정상적이면 다음 처리로 속행
        // 에러가 생겼다? 이땐 return을 해서 이 필터자체를 종료해버린다

        // 다음 필터 처리로 이어지도록 하는 처리
        filterChain.doFilter(request, response);
    }

    /**
     *Request Header에서 `Authorization: Bearer {토큰}` 형식에서 토큰 값만 추출
     */
    private Optional<String> extractAccessTokenFromHeader(HttpServletRequest request) {
        // Header에서 `Authorization`의 값을 획득
        String bearerToken = request.getHeader(jwtProperties.headerKey());

        // Header에 `Authorization`이 셋팅 되어 있지 않거나, 토큰의 값이 `Bearer`로 시작하지 않을 경우, NULL 반환
        if (bearerToken == null || !bearerToken.startsWith(jwtProperties.scheme())) {
            return Optional.empty();
        }

        return Optional.of(bearerToken.substring(jwtProperties.scheme().length()).trim());
    }

    /**
     * 오류 응답을 직접 작성
     *  - 필터에서는 컨트롤러보다 앞서 처리되는 영역이라서 `GlobalExceptionHandler`가 처리를 할 수 없다.
     */
    private void writeErrorResponse(HttpServletResponse response, CustomErrorCode customErrorCode) throws IOException{
        response.setStatus(customErrorCode.getHttpStatus().value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8);
        response.getWriter().write(objectMapper.writeValueAsString(GlobalResponseDTO.error(customErrorCode)));
    }
}
