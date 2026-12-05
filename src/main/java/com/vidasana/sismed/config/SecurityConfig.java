package com.vidasana.sismed.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
                // Permitir las operaciones de nuestra API REST
                .csrf(csrf -> csrf
                        .ignoringRequestMatchers("/api/**")
                )

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/login",
                                "/css/**",
                                "/js/**",
                                "/images/**"
                        ).permitAll()

                        .requestMatchers("/actuator/health").permitAll()
                        .requestMatchers("/actuator/prometheus").permitAll()

                        .requestMatchers("/actuator/**")
                        .hasRole("ADMINISTRADOR")

                        .requestMatchers("/").authenticated()

                        .requestMatchers("/api/usuarios/**")
                        .hasRole("ADMINISTRADOR")

                        .requestMatchers("/usuarios")
                        .hasRole("ADMINISTRADOR")

                        .requestMatchers("/pacientes")
                        .hasAnyRole("SECRETARIA", "ADMINISTRADOR")

                        .requestMatchers("/api/pacientes/**")
                        .hasAnyRole("MEDICO", "SECRETARIA", "ADMINISTRADOR")

                        .requestMatchers(
                                "/citas",
                                "/api/citas/**"
                        ).hasAnyRole("MEDICO", "SECRETARIA", "ADMINISTRADOR")

                        .requestMatchers("/dashboard")
                        .hasAnyRole("MEDICO", "SECRETARIA", "ADMINISTRADOR")

                        .requestMatchers(
                                "/atenciones",
                                "/api/atenciones/**",
                                "/diagnosticos",
                                "/api/diagnosticos/**"
                        ).hasAnyRole("MEDICO", "ADMINISTRADOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/medicos",
                                "/api/medicos/**"
                        ).hasAnyRole("MEDICO", "SECRETARIA", "ADMINISTRADOR")

                        .requestMatchers(
                                "/medicos",
                                "/api/medicos/**",
                                "/pagos",
                                "/api/pagos/**",
                                "/reportes",
                                "/reportes/**"
                        ).hasAnyRole("SECRETARIA", "ADMINISTRADOR")

                        .anyRequest().hasRole("ADMINISTRADOR")
                )

                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/", true)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                );

        return http.build();
    }
}