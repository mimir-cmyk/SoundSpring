package com.soundspring.soundspring.exception;

import org.springframework.web.ErrorResponse;
import com.soundspring.soundspring.config.ApiMessages;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.ModelAndView;

@Order(Ordered.LOWEST_PRECEDENCE)
@ControllerAdvice
public class WebsiteExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(WebsiteExceptionHandler.class);
    private final ApiMessages messages;
    public WebsiteExceptionHandler(ApiMessages messages) { this.messages = messages; }

    @ExceptionHandler(Exception.class)
    public ModelAndView handle(Exception ex, HttpServletRequest request) {
        HttpStatus status; String key;
        if (ex instanceof BusinessException business) { status = business.getStatus(); key = business.getKey(); }
        else if (ex instanceof OptimisticLockingFailureException) { status = HttpStatus.CONFLICT; key = "concurrent.update"; }
        else if (ex instanceof MaxUploadSizeExceededException) { status = HttpStatus.PAYLOAD_TOO_LARGE; key = "upload.large"; }
        else if (ex instanceof MultipartException) { status = HttpStatus.BAD_REQUEST; key = "upload.invalid"; }
        else if (ex instanceof DataIntegrityViolationException) { status = HttpStatus.CONFLICT; key = "status.409"; }
        else if (ex instanceof AccessDeniedException || ex instanceof SecurityException) { status = HttpStatus.FORBIDDEN; key = "status.403"; }
        else if (ex instanceof TypeMismatchException) { status = HttpStatus.BAD_REQUEST; key = "status.400"; }
        else if (ex instanceof IllegalArgumentException) { status = HttpStatus.BAD_REQUEST; key = "status.400"; }
        else if (ex instanceof ErrorResponse error) {
            status = HttpStatus.valueOf(error.getStatusCode().value()); key = "status." + status.value();
        } else { status = HttpStatus.INTERNAL_SERVER_ERROR; key = "status.500"; }
        if (status.is5xxServerError()) SafeExceptionLog.unexpected(log, ex);
        else log.warn("Website rejected status={} key={}", status.value(), key);
        return new ModelAndView("error", Map.of("status", status.value(),
                "localizedMessage", messages.get(key, messages.locale(request))), status);
    }
}
