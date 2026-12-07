package com.jts.movie.config;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
import org.springframework.http.HttpMethod;
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfiguration {
	
	@Autowired
	private JwtAuthFilter authFilter;

	@Bean
	UserDetailsService userDetailsService() {
		return new UserInfoUserDetailsService();
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

		return http
				.cors(c -> c.configurationSource(corsConfigurationSource()))
				.csrf(c -> c.disable())

				.authorizeHttpRequests(req -> req

						// Public endpoints
						.requestMatchers(
								"/",
								"/health",
								"/error",
								"/user/**",
								"/payment/**",
								"/notifications/**",
								"/swagger-ui/**",
								"/v3/api-docs/**"
						).permitAll()

						// Public GET requests
						.requestMatchers(
								org.springframework.http.HttpMethod.GET,
								"/movie/**",
								"/show/**",
								"/theater/**"
						).permitAll()

						// Admin-only POST requests
						.requestMatchers(
								org.springframework.http.HttpMethod.POST,
								"/movie/**",
								"/show/**",
								"/theater/**"
						).hasAuthority("ROLE_ADMIN")

						// Ticket endpoints
						.requestMatchers("/ticket/**")
						.hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")

						// Everything else requires authentication
						.anyRequest().authenticated()
				)

				.sessionManagement(s ->
						s.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
				)

				.authenticationProvider(authenticationProvider())

				.addFilterBefore(
						authFilter,
						UsernamePasswordAuthenticationFilter.class
				)

				.build();
	}
	@Bean
	org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
		org.springframework.web.cors.CorsConfiguration configuration = new org.springframework.web.cors.CorsConfiguration();
		configuration.setAllowedOrigins(java.util.List.of("http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:3000"));
		configuration.setAllowedMethods(java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD"));
		configuration.setAllowedHeaders(java.util.List.of("*"));
		configuration.setAllowCredentials(true);
		org.springframework.web.cors.UrlBasedCorsConfigurationSource source = new org.springframework.web.cors.UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}
	
	@Bean
	AuthenticationProvider authenticationProvider() {
		DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider();
		authenticationProvider.setUserDetailsService(userDetailsService());
		authenticationProvider.setPasswordEncoder(passwordEncoder());
		return authenticationProvider;
	}
	
	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
	
	@Bean
	AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}
}
