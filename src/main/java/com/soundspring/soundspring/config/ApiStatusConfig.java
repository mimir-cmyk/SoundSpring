package com.soundspring.soundspring.config;

import com.soundspring.soundspring.exception.ApiError;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.MediaType;
import org.springframework.core.MethodParameter;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RestControllerAdvice(annotations = RestController.class)
public class ApiStatusConfig implements WebMvcConfigurer, ResponseBodyAdvice<Object> {
    private final ApiMessages messages;
    public ApiStatusConfig(ApiMessages messages) { this.messages = messages; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                response.setHeader("Content-Language", messages.locale(request).toLanguageTag());
                response.addHeader("Vary", "Accept-Language");
                return true;
            }

            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response,
                    Object handler, ModelAndView view) {
                if (!response.isCommitted() && response.getStatus() >= 200 && response.getStatus() < 300
                        && response.getHeader("X-Status-Message") == null) {
                    response.setHeader("X-Status-Message", messages.successHeader(request.getMethod(), messages.locale(request)));
                }
            }
        }).addPathPatterns("/api/**");
    }
    @Override
    public boolean supports(MethodParameter type, Class<? extends HttpMessageConverter<?>> converter) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter type, MediaType mediaType,
            Class<? extends HttpMessageConverter<?>> converter, ServerHttpRequest request,
            ServerHttpResponse response) {
        if (!(body instanceof ApiError)) {
            response.getHeaders().set("X-Status-Message",
                    messages.successHeader(request.getMethod().name(), LocaleContextHolder.getLocale()));
        }
        return body;
    }
}
