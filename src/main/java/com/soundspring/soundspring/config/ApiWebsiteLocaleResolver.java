package com.soundspring.soundspring.config;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.i18n.AcceptHeaderLocaleResolver;
import org.springframework.web.servlet.i18n.CookieLocaleResolver;

/** Stateless API header negotiation; persistent website language selection. */
public class ApiWebsiteLocaleResolver implements LocaleResolver {
    private final AcceptHeaderLocaleResolver api = new AcceptHeaderLocaleResolver();
    private final CookieLocaleResolver website = new CookieLocaleResolver("soundspring.language");

    public ApiWebsiteLocaleResolver() {
        api.setSupportedLocales(List.of(Locale.forLanguageTag("ka"), Locale.ENGLISH));
        api.setDefaultLocale(Locale.forLanguageTag("ka"));
        website.setDefaultLocale(Locale.forLanguageTag("ka"));
        website.setCookieMaxAge(Duration.ofDays(365));
        website.setCookiePath("/");
        website.setCookieHttpOnly(true);
        website.setCookieSameSite("Lax");
    }

    private boolean isApi(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return path.equals("/api") || path.startsWith("/api/");
    }

    static String selectedLanguage(HttpServletRequest request) {
        // Locale selection is a GET query parameter. Do not parse multipart bodies here:
        // doing so can throw again while rendering an oversized-upload error page.
        String query = request.getQueryString();
        if (query == null) return null;
        for (String parameter : query.split("&")) {
            String[] pair = parameter.split("=", 2);
            if (pair.length == 2 && "lang".equals(pair[0])) {
                try {
                    String value = URLDecoder.decode(pair[1], StandardCharsets.UTF_8);
                    return "ka".equals(value) || "en".equals(value) ? value : null;
                } catch (IllegalArgumentException ignored) { return null; }
            }
        }
        return null;
    }

    @Override
    public Locale resolveLocale(HttpServletRequest request) {
        if (isApi(request)) return api.resolveLocale(request);
        String selected = selectedLanguage(request);
        if ("en".equals(selected) || "ka".equals(selected)) return Locale.forLanguageTag(selected);
        Locale locale = website.resolveLocale(request);
        return List.of("ka", "en").contains(locale.getLanguage()) ? locale : Locale.forLanguageTag("ka");
    }

    @Override
    public void setLocale(HttpServletRequest request, HttpServletResponse response, Locale locale) {
        if (!isApi(request) && locale != null && List.of("ka", "en").contains(locale.getLanguage())) {
            website.setLocale(request, response, Locale.forLanguageTag(locale.getLanguage()));
        }
    }
}
