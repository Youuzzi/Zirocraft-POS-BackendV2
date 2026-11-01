package com.zirocraft.billingsoftware.config;

import com.zirocraft.billingsoftware.filter.JwtRequestFilter;
import com.zirocraft.billingsoftware.filter.TenantFilter;
import com.zirocraft.billingsoftware.service.impl.AppUserDetailService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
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
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final AppUserDetailService appUserDetailService;
    private final JwtRequestFilter jwtRequestFilter;
    private final TenantFilter tenantFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers
                        .addHeaderWriter((request, response) -> {
                            response.setHeader(
                                    "X-Powered-By",
                                    "Zirocraft-Omni-Engine"
                            );
                            response.setHeader(
                                    "X-Frame-Options",
                                    "DENY"
                            );
                        }))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login",
                                "/login/select-store",
                                "/refresh",
                                "/logout",
                                "/util/encode",
                                "/uploads/**",
                                "/ws-ziro/**"
                        ).permitAll()
                        .requestMatchers(
                                "/admin/audit-logs/**"
                        ).hasAuthority("ROLE_OWNER")
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/admin/settings/**"
                        ).hasAuthority("ROLE_OWNER")
                        .requestMatchers(
                                HttpMethod.GET,
                                "/admin/ingredients",
                                "/admin/ingredients/**"
                        ).hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_OWNER",
                                "ROLE_SUPERVISOR"
                        )
                        .requestMatchers("/admin/**")
                        .hasAnyAuthority(
                                "ROLE_ADMIN",
                                "ROLE_OWNER"
                        )
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/orders/*/items/*/kitchen-status"
                        ).hasAnyAuthority(
                                "ROLE_OWNER",
                                "ROLE_ADMIN",
                                "ROLE_SUPERVISOR",
                                "ROLE_WAITER",
                                "ROLE_KITCHEN"
                        )
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/orders/*/fulfillment-status"
                        ).hasAnyAuthority(
                                "ROLE_OWNER",
                                "ROLE_ADMIN",
                                "ROLE_SUPERVISOR",
                                "ROLE_KASIR",
                                "ROLE_WAITER",
                                "ROLE_KITCHEN"
                        )
                        .requestMatchers(
                                "/orders/void/**",
                                "/shifts/history"
                        ).hasAnyAuthority(
                                "ROLE_SUPERVISOR",
                                "ROLE_ADMIN",
                                "ROLE_OWNER"
                        )
                        .requestMatchers(
                                "/orders/**",
                                "/shifts/**",
                                "/items/**",
                                "/categories/**",
                                "/util/verify-supervisor"
                        ).hasAnyAuthority(
                                "ROLE_KASIR",
                                "ROLE_SUPERVISOR",
                                "ROLE_ADMIN",
                                "ROLE_OWNER"
                        )
                        .anyRequest().authenticated())
                .logout(logout -> logout.disable())
                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        ))
                .authenticationProvider(authenticationProvider())

                // Daftarkan JWT filter terlebih dahulu.
                .addFilterBefore(
                        jwtRequestFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                // TenantFilter berjalan sebelum autentikasi JWT.
                .addFilterBefore(
                        tenantFilter,
                        JwtRequestFilter.class
                );

        return http.build();
    }

    /**
     * TenantFilter hanya boleh berjalan melalui Spring Security chain,
     * bukan sebagai filter servlet kedua.
     */
    @Bean
    public FilterRegistrationBean<TenantFilter>
    tenantFilterServletRegistration(TenantFilter tenantFilter) {

        FilterRegistrationBean<TenantFilter> registration =
                new FilterRegistrationBean<>(tenantFilter);

        registration.setEnabled(false);

        return registration;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider =
                new DaoAuthenticationProvider();

        authProvider.setUserDetailsService(appUserDetailService);
        authProvider.setPasswordEncoder(passwordEncoder());

        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config
    ) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();

        String allowedOrigin =
                System.getenv("CORS_ALLOWED_ORIGIN");

        if (allowedOrigin == null || allowedOrigin.isBlank()) {
            allowedOrigin = "http://localhost:5173";
        }

        config.setAllowedOrigins(List.of(allowedOrigin));

        config.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE",
                "PATCH", "OPTIONS"
        ));

        config.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "X-Requested-With",
                "X-Store-ID"
        ));

        config.setExposedHeaders(Arrays.asList(
                "Authorization",
                "X-Total-Count"
        ));

        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }
}