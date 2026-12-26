package com.soundspring.soundspring.config;

import com.soundspring.soundspring.exception.ApiError;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.Map;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.unit.DataSize;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.multipart.*;
import org.springframework.web.util.HtmlUtils;
import tools.jackson.databind.json.JsonMapper;

/** Parse multipart before CSRF parameter lookup, so oversized bodies get a friendly response. */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 5)
public class UploadLimitFilter extends OncePerRequestFilter {
    private final MultipartResolver resolver;
    private final ApiMessages messages;
    private final JsonMapper json;
    private final DataSize maximum;

    public UploadLimitFilter(@Qualifier("multipartResolver") MultipartResolver resolver,
            ApiMessages messages, JsonMapper json,
            @Value("${spring.servlet.multipart.max-request-size:5MB}") DataSize maximum) {
        this.resolver = resolver; this.messages = messages; this.json = json; this.maximum = maximum;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        if (!resolver.isMultipart(request)) { chain.doFilter(request, response); return; }
        if (request.getContentLengthLong() > maximum.toBytes()) {
            reject(request, response, 413, "upload.large"); return;
        }
        MultipartHttpServletRequest multipart;
        try { multipart = resolver.resolveMultipart(request); }
        catch (MaxUploadSizeExceededException ex) { reject(request, response, 413, "upload.large"); return; }
        catch (MultipartException ex) { reject(request, response, 400, "upload.invalid"); return; }
        try { chain.doFilter(multipart, response); }
        finally { resolver.cleanupMultipart(multipart); }
    }

    private void reject(HttpServletRequest request, HttpServletResponse response, int status, String key) throws IOException {
        Locale locale = messages.locale(request);
        String message = messages.get(key, locale);
        response.setStatus(status); response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Language", locale.toLanguageTag());
        response.setHeader("Cache-Control", "no-store");
        LoggerFactory.getLogger(getClass()).warn("Upload rejected status={} key={}", status, key);
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.equals("/api") || path.startsWith("/api/")) {
            response.setContentType("application/json");
            response.getWriter().write(json.writeValueAsString(new ApiError(LocalDateTime.now(), status,
                    messages.get("status." + status, locale), message, request.getRequestURI(), Map.of())));
        } else {
            response.setContentType("text/html");
            response.getWriter().write("<!DOCTYPE html><html lang=\"" + locale.getLanguage()
                    + "\"><head><meta charset=\"UTF-8\"><title>" + status + "</title></head><body><h1>"
                    + status + "</h1><p>" + HtmlUtils.htmlEscape(message) + "</p></body></html>");
        }
    }
}
