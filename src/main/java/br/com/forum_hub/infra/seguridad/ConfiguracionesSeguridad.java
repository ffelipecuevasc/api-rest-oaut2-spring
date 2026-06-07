package br.com.forum_hub.infra.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.access.hierarchicalroles.RoleHierarchy;
import org.springframework.security.access.hierarchicalroles.RoleHierarchyImpl;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class ConfiguracionesSeguridad {

    private final FiltroTokenAcceso filtroTokenAcceso;

    public ConfiguracionesSeguridad(FiltroTokenAcceso filtroTokenAcceso) {
        this.filtroTokenAcceso = filtroTokenAcceso;
    }

    @Bean
    public SecurityFilterChain filtrosSeguridad(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(
                        req -> {
                            req.requestMatchers("/login/**", "/actualizar-token", "/registrar", "/verificar-cuenta").permitAll();


                            req.requestMatchers(HttpMethod.POST, "/verificar-a2f").permitAll();

                            req.requestMatchers(HttpMethod.GET, "/cursos").permitAll();
                            req.requestMatchers(HttpMethod.GET, "/topicos/**").permitAll();

                            req.requestMatchers(HttpMethod.POST, "/topicos").hasRole("ESTUDIANTE");
                            req.requestMatchers(HttpMethod.PUT, "/topicos").hasRole("ESTUDIANTE");
                            req.requestMatchers(HttpMethod.DELETE, "/topicos/**").hasRole("ESTUDIANTE");

                            req.requestMatchers(HttpMethod.PATCH, "/topicos/{idTopico}/respuestas/**").hasAnyRole("INSTRUCTOR", "ESTUDIANTE");

                            req.requestMatchers(HttpMethod.PATCH, "/topicos/**").hasRole("MODERADOR");

                            req.requestMatchers(HttpMethod.PATCH, "/agregar-perfil/**").hasRole("ADMIN");
                            req.requestMatchers(HttpMethod.PATCH, "/reactivar-cuenta/**").hasRole("ADMIN");

                            req.anyRequest().authenticated();
                        }
                )
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrf -> csrf.disable())
                .addFilterBefore(filtroTokenAcceso, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder encriptador(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public RoleHierarchy jerarquiaPerfiles(){
        String hierarquia = "ROLE_ADMIN > ROLE_MODERADOR\n"+
                "ROLE_MODERADOR > ROLE_INSTRUCTOR\n"+
                "ROLE_MODERADOR > ROLE_ESTUDIANTE";
        return RoleHierarchyImpl.fromHierarchy(hierarquia);
    }
}