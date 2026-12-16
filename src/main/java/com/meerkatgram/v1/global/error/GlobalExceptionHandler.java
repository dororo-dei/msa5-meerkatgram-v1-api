package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // --------------------------------------------------
    // ================= 공통 오류 응답 ===================
    // --------------------------------------------------

    /**
     * 공통 오류 응답 생성
     * @param customErrorCode 사용자 정의 오류 코드
     * @return HTTP 상태 코드 및 오류 응답
     */
    private ResponseEntity<GlobalResponseDTO<Void>> generateErrorResponse(
        CustomErrorCode customErrorCode
    ) {
        return ResponseEntity
            .status(customErrorCode.getHttpStatus())
            .body(GlobalResponseDTO.error(customErrorCode));
    }

    // --------------------------------------------------
    // ================ 사용자 정의 예외 ===================
    // --------------------------------------------------

    /**
     * Meerkatgram 커스텀 예외 처리
     * @param e BusinessException
     * @return 응답
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e) {

        // 서버의 문제(5xx)는 운영 설정의 로그에 남겨야 한다.
        if (e.getCustomErrorCode().getHttpStatus().is5xxServerError()) {
            log.error(e.getMessage(), e);
        } else {
            // 개발 환경에선 debug 레벨의 로깅이 필요하다.
            // log 레벨을 낮게 설정해서 여러 가지 예외를 확인
            // 실제 운영 환경에선 필요한 로그에 따라
            // INFO, WARN, ERROR 등의 레벨로 설정한다.
            log.debug(e.getMessage(), e);
        }

        return this.generateErrorResponse(e.getCustomErrorCode());
    }

    // --------------------------------------------------
    // ================ 인증 및 인가 관련 예외 ==============
    // --------------------------------------------------

    /**
     * 사용자 인증 및 접근 권한 관련 예외 처리
     * @param e AccessDeniedException
     * @return 응답
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(
        AccessDeniedException e
    ) {
        log.debug(CustomErrorCode.FORBIDDEN_ERROR.name(), e);

        // SecurityContext에서 현재 사용자의 인증정보를 가져온다.
        Authentication authentication =
            SecurityContextHolder.getContext().getAuthentication();

        // instanceof : 해당 객체가 특정 타입에 해당하는지 확인
        // 로그인하지 않은 익명 사용자인 경우
        // 인증(Authentication) 실패 - HTTP 401
        if (authentication instanceof AnonymousAuthenticationToken) {
            return this.generateErrorResponse(
                CustomErrorCode.UNAUTHENTICATED_ERROR
            ); // E02
        }

        // 로그인은 했으나 접근에 필요한 권한(Role)이 부족한 경우
        // 인가(Authorization) 실패 - HTTP 403
        return this.generateErrorResponse(
            CustomErrorCode.FORBIDDEN_ERROR
        );
    }

    // --------------------------------------------------
    // ================ 유효성 관련 예외 ===================
    // --------------------------------------------------

    // 요청의 값이나 형식이 잘못된 경우 (E21)
    @ExceptionHandler({
        // @RequestBody DTO객체 내 유효성 체크 예외 발생 시 사용
        MethodArgumentNotValidException.class,

        // @PathVariable @RequestParam에서 선언한 제약조건들 위반 시 사용
        // ex. @Min, @Max
        HandlerMethodValidationException.class,

        // Request Body가 없거나 JSON 형식이 잘못되었을 시 사용
        HttpMessageNotReadableException.class,

        // 형식이 잘못된 multipart 요청 시 사용
        // 업로드 허용 용량 초과는 별도의 예외 처리기에서 처리
        MultipartException.class,

        // 인코딩이 깨졌거나, 파라미터의 개수 초과
        InvalidParameterException.class,

        // 컨트롤러 메소드의 파라미터에 전달된 값을
        // 기대하는 타입으로 변환하지 못할 경우
        MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handleInvalidRequest(
        Exception e
    ) {
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);

        return this.generateErrorResponse(
            CustomErrorCode.INVALID_PARAMETER_ERROR
        );
    }

    // --------------------------------------------------
    // ================ HTTP 요청 관련 예외 ================
    // --------------------------------------------------

    // 오버로딩 : 같은 이름의 메소드를 매개변수의 타입이나
    // 개수를 다르게 하여 여러 개 정의하는 것

    // 지원하지 않는 HTTP 메소드로 요청한 경우 (405)
    // ex. GET 요청을 지원하는 API에 POST로 요청
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(
        HttpRequestMethodNotSupportedException e
    ) {
        log.debug(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR.name(), e);

        return this.generateErrorResponse(
            CustomErrorCode.METHOD_NOT_ALLOWED_ERROR
        );
    }

    // 지원하지 않는 Content-Type으로 요청한 경우 (415)
    // Content-Type : HTTP 요청 또는 응답의 본문 데이터 형식
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(
        HttpMediaTypeNotSupportedException e
    ) {
        log.debug(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR.name(), e);

        return this.generateErrorResponse(
            CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR
        );
    }

    // 업로드 허용 용량을 초과한 경우 (413)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(
        MaxUploadSizeExceededException e
    ) {
        log.debug(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR.name(), e);

        return this.generateErrorResponse(
            CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR
        );
    }

    // 요청한 리소스를 찾을 수 없는 경우 (404)
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(
        NoResourceFoundException e
    ) {
        log.debug(CustomErrorCode.NOT_FOUND_ERROR.name(), e);

        return this.generateErrorResponse(
            CustomErrorCode.NOT_FOUND_ERROR
        );
    }

    // --------------------------------------------------
    // ================ 데이터베이스 관련 예외 ==============
    // --------------------------------------------------

    // 데이터베이스 접근 및 처리 과정에서 예외가 발생한 경우
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(
        DataAccessException e
    ) {
        log.error("DB 에러", e);

        return this.generateErrorResponse(
            CustomErrorCode.DB_ERROR
        );
    }

    // --------------------------------------------------
    // ================ 그 외의 예외 ======================
    // --------------------------------------------------

    // 위에서 별도로 정의하지 않은 예외가 발생한 경우
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e) {
        log.error("시스템 에러", e);

        return this.generateErrorResponse(
            CustomErrorCode.SYSTEM_ERROR
        );
    }
}