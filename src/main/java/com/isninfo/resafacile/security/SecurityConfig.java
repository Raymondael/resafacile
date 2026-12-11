package com.isninfo.resafacile.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.HandlerExceptionResolver;

/**
 * Épisode 10 : LA configuration de sécurité. On y lit, de haut en bas, qui a le droit de faire quoi.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filtres(HttpSecurity http,
                                       JwtService jwtService,
                                       UtilisateurDetailsService utilisateurDetailsService,
                                       @Qualifier("handlerExceptionResolver") HandlerExceptionResolver resolver)
            throws Exception {

        http
                // 1. Pas de cookie de session, donc pas d'attaque CSRF possible : on désactive la protection CSRF
                .csrf(csrf -> csrf.disable())
                // 2. « Stateless » : le serveur ne se souvient de personne, chaque requête apporte son jeton
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // 3. Les règles, lues dans l'ordre : la PREMIÈRE qui correspond gagne
                .authorizeHttpRequests(regles -> regles
                        .requestMatchers("/auth/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/salles").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                // 4. Notre vigile JWT passe AVANT le filtre standard (login par formulaire)
                .addFilterBefore(new JwtFilter(jwtService, utilisateurDetailsService),
                        UsernamePasswordAuthenticationFilter.class)
                // 5. 401 et 403 : on les confie au GlobalExceptionHandler, pour garder UN SEUL format d'erreur
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((req, rep, ex) -> resolver.resolveException(req, rep, null, ex))
                        .accessDeniedHandler((req, rep, ex) -> resolver.resolveException(req, rep, null, ex)));

        return http.build();
    }

    // BCrypt : transforme un mot de passe en empreinte, lente à calculer et salée
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Le « vérificateur » d'identifiants utilisé par /auth/login.
    // Spring le construit à partir de notre UserDetailsService et du PasswordEncoder.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
