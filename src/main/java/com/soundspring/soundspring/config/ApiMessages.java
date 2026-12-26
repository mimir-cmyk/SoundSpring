package com.soundspring.soundspring.config;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.LocaleResolver;

@Component
public class ApiMessages {
    private final MessageSource source;
    private final LocaleResolver resolver;

    public ApiMessages(MessageSource source, LocaleResolver resolver) {
        this.source = source;
        this.resolver = resolver;
    }

    public String get(String key, Locale locale) {
        return source.getMessage(key, null, source.getMessage("status.error", null, locale), locale);
    }

    public String successHeader(String method, Locale locale) {
        String key = switch (method) {
            case "POST" -> "success.created";
            case "PUT", "PATCH" -> "success.updated";
            case "DELETE" -> "success.deleted";
            default -> "success.read";
        };
        return URLEncoder.encode(get(key, locale), StandardCharsets.UTF_8);
    }

    public Locale locale(HttpServletRequest request) {
        return resolver.resolveLocale(request);
    }
}
