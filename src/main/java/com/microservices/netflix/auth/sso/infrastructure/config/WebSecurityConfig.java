package com.microservices.netflix.auth.sso.infrastructure.config;

import com.microservices.netflix.auth.sso.infrastructure.security.JwtAuthenticationEntryPoint;
import com.microservices.netflix.auth.sso.infrastructure.security.JwtAuthenticationFilter;
import com.microservices.netflix.auth.sso.infrastructure.security.JwtTokenProvider;
import com.microservices.netflix.auth.sso.infrastructure.security.JwtTokenValidator;
import com.microservices.netflix.auth.sso.infrastructure.security.RestAccessDeniedHandler;
import com.microservices.netflix.auth.sso.domain.service.user.CustomUserDetailsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.util.Arrays;

@Configuration
@EnableWebSecurity(debug = true)
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class WebSecurityConfig {

    private static final Logger log = LoggerFactory.getLogger(WebSecurityConfig.class);

    private final JwtAuthenticationEntryPoint jwtEntryPoint;
    private final Environment environment;
    private final RestAccessDeniedHandler restAccessDeniedHandler;

    public WebSecurityConfig(JwtAuthenticationEntryPoint jwtEntryPoint,
            Environment environment,
            RestAccessDeniedHandler restAccessDeniedHandler) {
        this.jwtEntryPoint = jwtEntryPoint;
        this.environment = environment;
        this.restAccessDeniedHandler = restAccessDeniedHandler;
    }

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtTokenProvider jwtTokenProvider,
            JwtTokenValidator jwtTokenValidator,
            CustomUserDetailsService customUserDetailsService) {
        return new JwtAuthenticationFilter(jwtTokenProvider, jwtTokenValidator, customUserDetailsService);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {
        boolean isDevProfile = isDevProfile();

        http.csrf(AbstractHttpConfigurer::disable)
                .exceptionHandling(exceptionHandling -> exceptionHandling
                        .authenticationEntryPoint(jwtEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler));

        if (isDevProfile) {
            if (Arrays.asList(environment.getActiveProfiles()).contains("postgresql")) {
                log.info("Loaded inside postgresql profile");
            } else {
                log.info("Loaded inside a dev only");
            }

            http.authorizeHttpRequests(authorizeRequests -> authorizeRequests.anyRequest().permitAll());
        } else {
            http.cors(cors -> cors.configure(http))
                    .sessionManagement(sessionManagement -> sessionManagement
                            .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                    .authorizeHttpRequests(
                            authorizeRequests -> authorizeRequests.requestMatchers("/api/auth/**").permitAll()
                                    .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui", "/v3/api-docs")
                                    .permitAll().anyRequest().authenticated());

            http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        }

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration)
            throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    private boolean isDevProfile() {
        String[] activeProfiles = environment.getActiveProfiles();
        return Arrays.stream(activeProfiles).anyMatch(profile -> profile.startsWith("dev"));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
