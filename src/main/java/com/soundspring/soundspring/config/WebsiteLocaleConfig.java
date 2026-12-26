package com.soundspring.soundspring.config;

import java.util.LinkedHashMap;
import org.springframework.web.servlet.ModelAndView;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.LocaleResolver;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebsiteLocaleConfig implements WebMvcConfigurer {
    private final LocaleResolver resolver;
    public WebsiteLocaleConfig(LocaleResolver resolver) { this.resolver = resolver; }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                var locale = resolver.resolveLocale(request);
                if (ApiWebsiteLocaleResolver.selectedLanguage(request) != null) {
                    resolver.setLocale(request, response, locale);
                }
                response.setHeader("Content-Language", locale.toLanguageTag());
                return true;
            }

            @Override
            public void postHandle(HttpServletRequest request, HttpServletResponse response,
                                   Object handler, ModelAndView view) {
                if (view == null || view.getViewName() == null || view.getViewName().startsWith("redirect:")) {
                    return;
                }
                // Preserve GET search filters. Never copy POST fields (especially passwords) into the selector.
                var parameters = new LinkedHashMap<String, String[]>();
                if ("GET".equals(request.getMethod())) {
                    request.getParameterMap().forEach((name, values) -> {
                        if (!"lang".equals(name) && !"_csrf".equals(name)) parameters.put(name, values);
                    });
                }
                view.addObject("languageQueryParameters", parameters);
            }
        }).excludePathPatterns("/api/**", "/css/**", "/images/**", "/uploads/**", "/js/**");
    }
}
