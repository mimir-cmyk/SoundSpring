package com.soundspring.soundspring.security;

import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.config.ApiMessages;
import com.soundspring.soundspring.exception.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Map;
import tools.jackson.databind.json.JsonMapper;

@Component
public class JsonSecurityHandler
        implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final JsonMapper jsonMapper;
    private final ApiMessages messages;

    public JsonSecurityHandler(JsonMapper jsonMapper, ApiMessages messages) {
        this.messages = messages;
        this.jsonMapper = jsonMapper;
    }

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException ex) throws IOException {

        response.setHeader(HttpHeaders.WWW_AUTHENTICATE,
                "Basic realm=\"SoundSpring API\", charset=\"UTF-8\"");

        write(request, response, HttpStatus.UNAUTHORIZED);
    }

    @Override
    public void handle(HttpServletRequest request,
                       HttpServletResponse response,
                       AccessDeniedException ex) throws IOException {

        write(request, response, HttpStatus.FORBIDDEN);
    }

    private void write(HttpServletRequest request,
                       HttpServletResponse response,
                       HttpStatus status) throws IOException {

        response.setHeader("Content-Language", messages.locale(request).toLanguageTag());
        response.addHeader("Vary", "Accept-Language");
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String message = messages.get("status." + status.value(), messages.locale(request));
        LoggerFactory.getLogger(getClass()).warn("API security rejected status={}", status.value());
        ApiError body = new ApiError(
                LocalDateTime.now(), status.value(), message,
                message, request.getRequestURI(), Map.of());

        response.getWriter().write(jsonMapper.writeValueAsString(body));
    }
}
