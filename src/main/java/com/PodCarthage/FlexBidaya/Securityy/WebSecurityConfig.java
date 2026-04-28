package com.PodCarthage.FlexBidaya.Securityy;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.PodCarthage.FlexBidaya.Security.jwt.AuthEntryPointJwt;
import com.PodCarthage.FlexBidaya.Security.jwt.AuthTokenFilter;
import com.PodCarthage.FlexBidaya.Security.services.UserDetailsServiceImpl;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableMethodSecurity(prePostEnabled = true)
public class WebSecurityConfig {

    private final UserDetailsServiceImpl userDetailsService;
    private final AuthEntryPointJwt unauthorizedHandler;

    public WebSecurityConfig(UserDetailsServiceImpl userDetailsService,
                             AuthEntryPointJwt unauthorizedHandler) {
        this.userDetailsService = userDetailsService;
        this.unauthorizedHandler = unauthorizedHandler;
    }

    @Bean
    public AuthTokenFilter authenticationJwtTokenFilter() {
        return new AuthTokenFilter();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {})
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.sendError(
                                                HttpServletResponse.SC_UNAUTHORIZED,
                                                "Error: Unauthorized")
                        ))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth

                        // ── Routes publiques ──
                        .requestMatchers(
                                "/api/auth/**",
                                "/addRole**", "/signup**", "/signin**",
                                "/organisateurs**", "/user/{id}**", "/api/test/**",
                                "/getallentr**", "/updateuser/{id}**", "/updatent/{id}**",
                                "/getallmem**", "/deletemem/{id}**", "/deletent/{id}**",
                                "/getalldirect**", "/getalluser**", "/deleteDirect/{id}**",
                                "/updatedirect/{id}**", "/updatemem/{id}**",
                                "/forgot-password**", "/findByEmail**", "/reset-password**",
                                "/addsalle**", "/deletesalle/{id}**", "/updatesalle/{id}**",
                                "/salle/{id}**", "/adduserfile/{id}**", "/userim/{id}**",
                                "/images/{imageName}**",

                                // ── BMC public (accès par token magique, sans JWT) ──
                                "/api/bmc/join",
                                "/api/bmc/view",
                                "/api/bmc/propose",
                                "/ws/**",
                                "/topic/**",
                                "/app/**",
                                "/ws/info/**",
                                "/api/commits",
                                "/api/commits/**",
                                "/api/branches",
                                "/api/branches/**",
                                "/api/merge/**",

                                "/api/simulation/**",
                                "/api/swot/**",
                                "/api/exchange-rate/**",


                                "/error"
                        ).permitAll()

                        // ── Routes protégées (JWT obligatoire) ──
                        .requestMatchers("/api/startups").authenticated()
                        .requestMatchers("/api/startups/**").authenticated()
                        .requestMatchers("/api/business-plans/**").authenticated()
                        .requestMatchers("/api/canvas/**").authenticated()
                        .requestMatchers("/api/bmc/proposals/**").authenticated()

                        .anyRequest().authenticated()
                );

        http.addFilterBefore(
                authenticationJwtTokenFilter(),
                UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}