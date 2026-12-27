
package com.store.config;

import com.store.filter.JwtAuthFilter;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.store.response.APIResponseBuilder;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {
	
	@Bean
	public ObjectMapper objectMapper() {
	    return new ObjectMapper();
	}

	@Bean
	public SecurityFilterChain securityFilterChain(
	        HttpSecurity http,
	        JwtAuthFilter jwtAuthFilter,
	        AuthenticationProvider authenticationProvider,
	        CorsConfigurationSource corsConfigurationSource,
            ObjectMapper objectMapper) throws Exception {

	    http
	    	.cors(cors -> {})
	        .csrf(csrf -> csrf.disable())

	        .authorizeHttpRequests(auth -> auth

	        	    // Public endpoints
	        		.requestMatchers(
	        			    "/api/auth/login",
	        			    "/api/auth/register",
	        			    "/api/auth/verify-email",
	        			    "/api/auth/resend-registration-otp",
	        			    "/api/auth/password-reset/request",
	        			    "/api/auth/password-reset/verify",
	        			    "/api/auth/password-reset/confirm",
	        			    "/api/auth/welcome",
	        			    "/api/auth/logout"
	        			).permitAll()

	        	    // Authenticated users, including pending users
	        	    .requestMatchers(
	        	        "/api/auth/me"
	        	    ).authenticated()

	        	    // Public profile images
	        	    .requestMatchers(HttpMethod.GET, "/uploads/**").permitAll()

	        	    // Swagger
	        	    .requestMatchers(
	        	        "/swagger-ui.html",
	        	        "/swagger-ui/**",
	        	        "/v3/api-docs",
	        	        "/v3/api-docs/**"
	        	    ).permitAll()

	        	    // Role-based access
	        	    .requestMatchers("/api/owner/**")
	        	        .hasRole("OWNER")

	        	    .requestMatchers("/api/manager/**")
	        	        .hasAnyRole("MANAGER", "OWNER")

	        	    .requestMatchers("/api/staff/**")
	        	        .hasAnyRole("STAFF", "MANAGER", "OWNER")

	        	    // Everything else requires an active application role
	        	    .anyRequest()
	        	        .hasAnyRole("STAFF", "MANAGER", "OWNER")
	        	)

	        .sessionManagement(session -> session
	            .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
	        )

	        .authenticationProvider(authenticationProvider)
        .exceptionHandling(exception -> exception
            .authenticationEntryPoint((request, response, authException) -> {
                response.setStatus(HttpStatus.UNAUTHORIZED.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getOutputStream(),
                    APIResponseBuilder.error(HttpStatus.UNAUTHORIZED.value(), "Authentication is required."));
            })
            .accessDeniedHandler((request, response, accessDeniedException) -> {
                response.setStatus(HttpStatus.FORBIDDEN.value());
                response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                objectMapper.writeValue(response.getOutputStream(),
                    APIResponseBuilder.error(HttpStatus.FORBIDDEN.value(), "You do not have permission to access this resource."));
            })
        )

	        .addFilterBefore(
	            jwtAuthFilter,
	            UsernamePasswordAuthenticationFilter.class
	        );

	    return http.build();
	}

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {

        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {

        return configuration.getAuthenticationManager();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}
