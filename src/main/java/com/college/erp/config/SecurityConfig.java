package com.college.erp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method
        .configuration.EnableMethodSecurity;

import org.springframework.security.config.annotation.web
        .builders.HttpSecurity;

import org.springframework.security.config.annotation.web
        .configuration.EnableWebSecurity;

import org.springframework.security.config.annotation.web
        .configurers.AbstractHttpConfigurer;

import org.springframework.security.config.http
        .SessionCreationPolicy;

import org.springframework.security.oauth2.server.resource
        .authentication.JwtAuthenticationConverter;

import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(

            HttpSecurity http,

            JwtAuthenticationConverter
                    jwtAuthenticationConverter)

            throws Exception {

        http

                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // PUBLIC ENDPOINTS

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login"
                        )
                        .permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/health"
                        )
                        .permitAll()

                        // CURRENT USER

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/auth/me"
                        )
                        .authenticated()

                        // ADMIN USER MANAGEMENT

                        .requestMatchers(
                                "/api/users/**"
                        )
                        .hasRole("ADMIN")

                        // STUDENT PROFILE ACCESS

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/students/{id:[0-9]+}"
                        )
                        .hasAnyRole("ADMIN", "STUDENT")

                        // FACULTY PROFILE ACCESS

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/faculty/{id:[0-9]+}"
                        )
                        .hasAnyRole("ADMIN", "FACULTY")

                                // STUDENT PORTAL READ ACCESS

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/student/me/profile",
                                        "/api/student/me/enrollments",
                                        "/api/student/me/courses",
                                        "/api/student/me/dashboard"
                                )
                                .hasRole("STUDENT")

// DENY OTHER STUDENT PORTAL OPERATIONS

                                .requestMatchers("/api/student/**")
                                .denyAll()

                                // FACULTY PORTAL ACCESS

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/faculty/me/profile",
                                        "/api/faculty/me/courses",
                                        "/api/faculty/me/courses/{courseId:[0-9]+}/students",
                                        "/api/faculty/me/dashboard"
                                )
                                .hasRole("FACULTY")

// DENY OTHER FACULTY PORTAL OPERATIONS

                                .requestMatchers("/api/faculty/me/**")
                                .denyAll()

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/faculty/me/profile",
                                        "/api/faculty/me/courses",
                                        "/api/faculty/me/courses/{courseId:[0-9]+}/students"
                                )
                                .hasRole("FACULTY")

                                .requestMatchers("/api/faculty/me/**")
                                .denyAll()

                                // ATTENDANCE MANAGEMENT

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/attendance"
                                )
                                .hasAnyRole("ADMIN", "FACULTY")

                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/attendance/{id:[0-9]+}"
                                )
                                .hasAnyRole("ADMIN", "FACULTY")

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/attendance/course/{courseId:[0-9]+}"
                                )
                                .hasAnyRole("ADMIN", "FACULTY")

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/attendance/me",
                                        "/api/attendance/me/summary/{courseId:[0-9]+}"
                                )
                                .hasRole("STUDENT")

                                .requestMatchers("/api/attendance/**")
                                .denyAll()

                                // MARKS MANAGEMENT

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/marks"
                                )
                                .hasAnyRole("ADMIN", "FACULTY")

                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/marks/{id:[0-9]+}"
                                )
                                .hasAnyRole("ADMIN", "FACULTY")

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/marks/course/{courseId:[0-9]+}"
                                )
                                .hasAnyRole("ADMIN", "FACULTY")

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/marks/me"
                                )
                                .hasRole("STUDENT")

                                .requestMatchers("/api/marks/**")
                                .denyAll()

                                // ANNOUNCEMENT MANAGEMENT

                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/api/announcements",
                                        "/api/announcements/{id:[0-9]+}"
                                )
                                .hasAnyRole("ADMIN", "FACULTY", "STUDENT")

                                .requestMatchers(
                                        HttpMethod.POST,
                                        "/api/announcements"
                                )
                                .hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.PUT,
                                        "/api/announcements/{id:[0-9]+}"
                                )
                                .hasRole("ADMIN")

                                .requestMatchers(
                                        HttpMethod.DELETE,
                                        "/api/announcements/{id:[0-9]+}"
                                )
                                .hasRole("ADMIN")

                                .requestMatchers("/api/announcements/**")
                                .denyAll()
                                .requestMatchers(
                                        HttpMethod.GET,
                                        "/",
                                        "/index.html",
                                        "/dashboard.html",
                                        "/css/**",
                                        "/js/**",
                                        "/favicon.ico"
                                )
                                .permitAll()

                        // REMAINING ENDPOINTS

                        .anyRequest()
                        .hasRole("ADMIN")
                )

                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt ->
                                jwt.jwtAuthenticationConverter(
                                        jwtAuthenticationConverter
                                )
                        )
                )

                .httpBasic(AbstractHttpConfigurer::disable)

                .formLogin(AbstractHttpConfigurer::disable);

        return http.build();
    }
}