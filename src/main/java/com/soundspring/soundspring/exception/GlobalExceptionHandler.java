package com.soundspring.soundspring.exception;

import com.soundspring.soundspring.config.ApiMessages;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Order(0)
@RestControllerAdvice(annotations = RestController.class)
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);
    private final ApiMessages messages;
    public GlobalExceptionHandler(ApiMessages messages) { this.messages = messages; }

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<Object> business(BusinessException ex, HttpServletRequest request) {
        if (ex.getStatus().is5xxServerError()) SafeExceptionLog.unexpected(log, ex);
        return build(ex.getStatus(), ex.getKey(), request, Map.of(), new HttpHeaders());
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<Object> concurrent(OptimisticLockingFailureException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, "concurrent.update", request, Map.of(), new HttpHeaders());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Object> integrity(DataIntegrityViolationException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, "status.409", request, Map.of(), new HttpHeaders());
    }

    @ExceptionHandler({SecurityException.class, AccessDeniedException.class})
    public ResponseEntity<Object> forbidden(RuntimeException ex, HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "status.403", request, Map.of(), new HttpHeaders());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Object> invalid(IllegalArgumentException ex, HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "status.400", request, Map.of(), new HttpHeaders());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Object> unexpected(Exception ex, HttpServletRequest request) {
        SafeExceptionLog.unexpected(log, ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "status.500", request, Map.of(), new HttpHeaders());
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> errors.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "validation.failed", servlet(request), errors, headers);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(HttpMessageNotReadableException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return build(status, "json.invalid", servlet(request), Map.of(), headers);
    }

    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        return build(HttpStatus.PAYLOAD_TOO_LARGE, "upload.large", servlet(request), Map.of(), headers);
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
            HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) SafeExceptionLog.unexpected(log, ex);
        return build(status, "status." + status.value(), servlet(request), Map.of(), headers);
    }

    private HttpServletRequest servlet(WebRequest request) { return ((ServletWebRequest) request).getRequest(); }

    private ResponseEntity<Object> build(HttpStatusCode status, String key, HttpServletRequest request,
                                         Map<String, String> errors, HttpHeaders headers) {
        var locale = messages.locale(request);
        String message = messages.get(key, locale);
        String reason = messages.get("status." + status.value(), locale);
        log.warn("API rejected status={} key={}", status.value(), key);
        var responseHeaders = new HttpHeaders();
        responseHeaders.putAll(headers); responseHeaders.setContentType(MediaType.APPLICATION_JSON);
        responseHeaders.setContentLanguage(locale); responseHeaders.add(HttpHeaders.VARY, HttpHeaders.ACCEPT_LANGUAGE);
        return ResponseEntity.status(status).headers(responseHeaders).body(new ApiError(
                LocalDateTime.now(), status.value(), reason, message, request.getRequestURI(), errors));
    }
}
