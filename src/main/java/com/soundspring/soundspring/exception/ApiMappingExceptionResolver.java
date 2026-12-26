package com.soundspring.soundspring.exception;

import org.springframework.context.NoSuchMessageException;
import org.slf4j.LoggerFactory;
import com.soundspring.soundspring.config.ApiMessages;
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
    private final ApiMessages messages;

    public ApiMappingExceptionResolver(JsonMapper jsonMapper, ApiMessages messages) {
        this.messages = messages;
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
        String message;
        try { message = messages.get("status." + status, messages.locale(request)); }
        catch (NoSuchMessageException ignored) { message = messages.get("status.error", messages.locale(request)); }
        LoggerFactory.getLogger(getClass()).warn("API mapping rejected status={}", status);

        error.getHeaders().forEach((name, values) ->
                values.forEach(value -> response.addHeader(name, value)));
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        ApiError body = new ApiError(LocalDateTime.now(), status, message,
                message, request.getRequestURI(), Map.of());
        try {
            response.getWriter().write(jsonMapper.writeValueAsString(body));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        return new ModelAndView();
    }
}
