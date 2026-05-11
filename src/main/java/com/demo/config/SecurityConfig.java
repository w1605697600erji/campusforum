package com.demo.config;

import com.demo.service.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(CustomUserDetailsService userDetailsService, 
                         JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/posts/my").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/posts/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/replies/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/user/profile/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/user/stats/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/admin/stats").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/admin/active-users").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/favorites/post/*/check").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/favorites/my").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/tags/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers(org.springframework.http.HttpMethod.POST, "/api/files/upload").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/files/my").authenticated()
                .requestMatchers("/api/mentions/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/events/registrations/my").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/events/**").permitAll()
                .requestMatchers("/api/events/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/lost-found/**").permitAll()
                .requestMatchers("/api/lost-found/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/products/**").permitAll()
                .requestMatchers("/api/products/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/news/**").permitAll()
                .requestMatchers("/api/news/admin/**").hasAnyRole("ADMIN", "BOSS")
                .requestMatchers("/api/news/**").authenticated()
                .requestMatchers("/api/reply-likes/**").authenticated()
                .requestMatchers("/api/points/**").authenticated()
                .requestMatchers(org.springframework.http.HttpMethod.GET, "/api/treehole/**").permitAll()
                .requestMatchers("/api/admin/**").hasAnyRole("ADMIN", "BOSS")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/posts/*/pin").hasAnyRole("ADMIN", "BOSS")
                .requestMatchers(org.springframework.http.HttpMethod.PUT, "/api/posts/*/featured").hasAnyRole("ADMIN", "BOSS")
                .anyRequest().authenticated()
            )
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("http://localhost:*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
