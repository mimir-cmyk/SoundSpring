package com.soundspring.soundspring.config;

import com.soundspring.soundspring.security.JsonSecurityHandler;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
public class SecurityConfig {

    // UserDetailsService is implemented by security.CustomUserDetailsService
    // (database-backed). Spring Security picks it up automatically and
    // verifies passwords with this encoder.
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 1. REST API + SWAGGER (stateless, HTTP Basic, no CSRF)
    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http,
            JsonSecurityHandler jsonHandler) throws Exception {

        http
                .securityMatcher(
                        "/api/**",
                        "/v3/api-docs/**",
                        "/swagger-ui/**",
                        "/swagger-ui.html")

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Pure REST service: CSRF disabled
                .csrf(csrf -> csrf.disable())

                // No HTML login form / logout page for the API
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .requestCache(cache -> cache.requestCache(new NullRequestCache()))

                // JSON 401 / 403 instead of redirects or HTML
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(jsonHandler)
                        .accessDeniedHandler(jsonHandler))

                .authorizeHttpRequests(auth -> auth

                        // Swagger UI and OpenAPI document: public
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html")
                        .permitAll()

                        // Public registration
                        .requestMatchers(HttpMethod.POST, "/api/auth/register")
                        .permitAll()

                        // Public read-only catalogue
                        .requestMatchers(HttpMethod.GET,
                                "/api/artists/**",
                                "/api/albums/**",
                                "/api/concerts/**",
                                "/api/genres/**",
                                "/api/reviews/albums/**")
                        .permitAll()

                        // Catalogue write operations: MAINTAINER only
                        .requestMatchers(HttpMethod.POST,
                                "/api/artists/**", "/api/albums/**", "/api/concerts/**")
                        .hasRole("MAINTAINER")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/artists/**", "/api/albums/**", "/api/concerts/**")
                        .hasRole("MAINTAINER")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/artists/**", "/api/albums/**", "/api/concerts/**")
                        .hasRole("MAINTAINER")

                        // Any logged-in user
                        .requestMatchers(
                                "/api/profile/**",
                                "/api/reviews/**",
                                "/api/bookings/**")
                        .authenticated()

                        .anyRequest().denyAll()
                )

                .httpBasic(basic -> basic.authenticationEntryPoint(jsonHandler));

        return http.build();
    }

    // 2. WEBSITE SECURITY (Thymeleaf pages, form login) - unchanged
    @Bean
    @Order(2)
    public SecurityFilterChain websiteSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/", "/login", "/register", "/error",
                                "/css/**", "/js/**", "/images/**", "/uploads/**")
                        .permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/albums", "/albums/**",
                                "/artists", "/artists/**",
                                "/concerts", "/concerts/**")
                        .permitAll()

                        .requestMatchers("/maintenance/**").hasRole("MAINTAINER")
                        .requestMatchers("/reviews/**", "/bookings/**").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", false)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}