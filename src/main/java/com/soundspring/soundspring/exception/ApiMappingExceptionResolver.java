package com.soundspring.soundspring.exception;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.ErrorResponse;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;

@Component
@Order(-1)
public class ApiMappingExceptionResolver implements HandlerExceptionResolver {

    private final JsonMapper jsonMapper;

    public ApiMappingExceptionResolver(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @Override
    public ModelAndView resolveException(HttpServletRequest request,
                                         HttpServletResponse response,
                                         Object handler, Exception ex) {

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (!(path.equals("/api") || path.startsWith("/api/"))
                || handler instanceof HandlerMethod
                || !(ex instanceof ErrorResponse error)
                || response.isCommitted()) {
            return null;
        }

        int status = error.getStatusCode().value();
        HttpStatus httpStatus = HttpStatus.resolve(status);
        String reason = httpStatus != null ? httpStatus.getReasonPhrase() : "Error";
        String message = error.getBody().getDetail();

        error.getHeaders().forEach((name, values) ->
                values.forEach(value -> response.addHeader(name, value)));
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ApiError body = new ApiError(LocalDateTime.now(), status, reason,
                message != null ? message : reason, request.getRequestURI(), Map.of());
        try {
            response.getWriter().write(jsonMapper.writeValueAsString(body));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ModelAndView();
    }
}