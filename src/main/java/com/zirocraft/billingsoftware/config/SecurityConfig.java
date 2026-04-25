package com.zirocraft.billingsoftware.config;

import com.zirocraft.billingsoftware.filter.JwtRequestFilter;
import com.zirocraft.billingsoftware.service.impl.AppUserDetailService;
import lombok.RequiredArgsConstructor;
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
public class    SecurityConfig {

    private final AppUserDetailService appUserDetailService;
    private final JwtRequestFilter jwtRequestFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers
                        .addHeaderWriter((request, response) -> {
                            response.setHeader("X-Powered-By", "Zirocraft-Engine-V1");
                            response.setHeader("X-Architecture", "ZiroLogic-Omni");
                            response.setHeader("X-Frame-Options", "DENY");
                        })
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; img-src 'self' data: http://localhost:8080; font-src 'self' https://fonts.gstatic.com; frame-ancestors 'none'; object-src 'none';")))
                .authorizeHttpRequests(auth -> auth
                        // 1. PUBLIC
                        .requestMatchers("/login", "/encode", "/uploads/**").permitAll()

                        // 2. OWNER EXCLUSIVE (Data Paling Sensitif)
                        .requestMatchers("/admin/audit-logs/**").hasAuthority("ROLE_OWNER")
                        .requestMatchers(HttpMethod.PUT, "/admin/settings/**").hasAuthority("ROLE_OWNER")

                        // 3. ADMIN & OWNER (Management Area)
                        .requestMatchers("/admin/categories/**", "/admin/items/**", "/admin/users/**").hasAnyAuthority("ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers("/orders/summary", "/orders/void/**", "/orders/top-products").hasAnyAuthority("ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers("/shifts/history").hasAnyAuthority("ROLE_ADMIN", "ROLE_OWNER")

                        // 4. ALL ROLES (Operasional Harian)
                        .requestMatchers("/shifts/current/**", "/shifts/open", "/shifts/expense", "/shifts/close", "/shifts/expenses/all").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers(HttpMethod.GET, "/categories/**", "/items/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers(HttpMethod.POST, "/orders/create").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers("/orders/recent", "/orders/pending", "/orders/pay/**", "/orders/search").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers(HttpMethod.PUT, "/orders/update/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_OWNER")
                        .requestMatchers(HttpMethod.GET, "/admin/settings/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN", "ROLE_OWNER")

                        .anyRequest().authenticated())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){ return new BCryptPasswordEncoder(); }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(appUserDetailService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }



    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "Accept", "X-Requested-With"));
        config.setAllowCredentials(true);
        return new UrlBasedCorsConfigurationSource() {{ registerCorsConfiguration("/**", config); }};
    }
}