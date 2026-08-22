package com.techstore;

import com.techstore.domain.Ruta;
import com.techstore.service.RutaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, @Lazy RutaService rutaService)
            throws Exception {

        var rutas = rutaService.getRutas();

        http.authorizeHttpRequests(requests -> {
            // Rutas públicas permitidas
            requests.requestMatchers(
                    "/",
                    "/index",
                    "/busqueda",
                    "/pruebas/**",
                    "/producto/detalle/**",
                    "/css/**",
                    "/js/**",
                    "/webjars/**",
                    "/imagenes/**",
                    "/favicon.ico",
                    "/registro/**",
                    "/errores/**",
                    "/403",
                    "/acceso_denegado"
            ).permitAll();

            // Rutas que requieren autenticación
            requests.requestMatchers(
                    "/carrito/**",
                    "/wishlist/**",
                    "/checkout/**",
                    "/pedidos/**",
                    "/resena/**"
            ).authenticated();

            // Rutas administrativas de pedidos
            requests.requestMatchers("/admin/pedidos/**").hasAnyRole("ADMIN", "VENDEDOR");

            // Permisos de rutas configuradas en base de datos
            for (Ruta ruta : rutas) {
                String pattern = ruta.getRuta();
                // Omitir rutas preconfiguradas
                if (pattern.startsWith("/pruebas") || pattern.startsWith("/carrito") || pattern.startsWith("/wishlist") || pattern.startsWith("/checkout") || pattern.startsWith("/pedidos") || pattern.startsWith("/resena") || pattern.startsWith("/admin/pedidos") || pattern.equals("/") || pattern.equals("/index")) {
                    continue;
                }
                if (ruta.isRequiereRol() && ruta.getRol() != null) {
                    requests.requestMatchers(pattern).hasRole(ruta.getRol().getRol());
                } else if (!ruta.isRequiereRol()) {
                    requests.requestMatchers(pattern).permitAll();
                }
            }

            requests.anyRequest().authenticated();
        });
        
        var requestCache = new org.springframework.security.web.savedrequest.HttpSessionRequestCache();
        requestCache.setMatchingRequestParameterName(null);
        http.requestCache(cache -> cache.requestCache(requestCache));

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", false)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Autowired
    public void configurerGlobal(AuthenticationManagerBuilder build,
            @Lazy PasswordEncoder passwordEncoder,
            @Lazy UserDetailsService userDetailsService) throws Exception {
        build.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder);
    }
}