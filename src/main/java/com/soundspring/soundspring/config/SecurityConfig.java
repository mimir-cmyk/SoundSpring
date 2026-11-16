package com.soundspring.soundspring.config;

import com.soundspring.soundspring.repository.UserRepository;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationEntryPoint;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            UserRepository userRepository) {

        return username -> {

            var user = userRepository.findByUsername(username)
                    .orElseThrow(() ->
                            new UsernameNotFoundException(
                                    "User not found: " + username));

            return org.springframework.security.core.userdetails.User
                    .withUsername(user.getUsername())
                    .password(user.getPasswordHash())
                    .roles(user.getRole().name())
                    .build();
        };
    }

    // 1. REST API SECURITY

    @Bean
    @Order(1)
    public SecurityFilterChain apiSecurityFilterChain(
            HttpSecurity http) throws Exception {

        BasicAuthenticationEntryPoint entryPoint =
                new BasicAuthenticationEntryPoint();

        entryPoint.setRealmName("SoundSpring API");
        entryPoint.afterPropertiesSet();

        http
                .securityMatcher("/api/**")

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .csrf(csrf -> csrf.disable())

                // Prevent form-login redirects for API requests
                .formLogin(form -> form.disable())
                .logout(logout -> logout.disable())
                .requestCache(cache ->
                        cache.requestCache(new NullRequestCache()))

                // Return 401 instead of redirecting to /login
                .exceptionHandling(exceptions ->
                        exceptions.authenticationEntryPoint(entryPoint))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(
                                HttpMethod.POST, "/api/artists")
                        .hasRole("MAINTAINER")

                        .requestMatchers(
                                HttpMethod.PUT, "/api/artists/*")
                        .hasRole("MAINTAINER")

                        .requestMatchers(
                                HttpMethod.DELETE, "/api/artists/*")
                        .hasRole("MAINTAINER")

                        .requestMatchers("/api/maintenance/**")
                        .hasRole("MAINTAINER")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/artists", "/api/artists/**",
                                "/api/albums", "/api/albums/**",
                                "/api/concerts", "/api/concerts/**")
                        .permitAll()

                        .requestMatchers(
                                "/api/reviews/**",
                                "/api/bookings/**")
                        .authenticated()

                        .anyRequest().denyAll()
                )

                .httpBasic(basic ->
                        basic.authenticationEntryPoint(entryPoint));

        return http.build();
    }

    // 2. WEBSITE SECURITY
    @Bean
    @Order(2)
    public SecurityFilterChain websiteSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth

                        // Login, registration and static resources
                        .requestMatchers(
                                "/",
                                "/login",
                                "/register",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/uploads/**")
                        .permitAll()

                        // Public music pages (GET only)
                        .requestMatchers(
                                HttpMethod.GET,
                                "/albums",
                                "/albums/**",
                                "/artists",
                                "/artists/**",
                                "/concerts",
                                "/concerts/**")
                        .permitAll()

                        // Only maintainers can upload images
                        .requestMatchers("/maintenance/**")
                        .hasRole("MAINTAINER")

                        // Users must log in for reviews and bookings
                        .requestMatchers(
                                "/reviews/**",
                                "/bookings/**")
                        .authenticated()

                        // All other requests require authentication
                        .anyRequest().authenticated()
                )

                // Website uses form-based login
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
