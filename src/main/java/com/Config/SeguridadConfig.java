package com.Config;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import com.Config.RedireccionPorRol;

@Configuration
public class SeguridadConfig {

    private final UserDetailsService servicioUsuarios;
    private final RedireccionPorRol redireccionPorRol;

    @Autowired
    public SeguridadConfig(UserDetailsService servicioUsuarios, RedireccionPorRol redireccionPorRol) {
        this.servicioUsuarios = servicioUsuarios;
        this.redireccionPorRol = redireccionPorRol;
    }

    @Bean
    public PasswordEncoder codificadorContrasena() {
        return new BCryptPasswordEncoder();
    }

    @jakarta.annotation.PostConstruct
    void verificarServicio() {
        System.out.println("UserDetailsService activo: " + servicioUsuarios.getClass().getName());
    }

    @Bean
    public SecurityFilterChain filtroSeguridad(HttpSecurity http) throws Exception {
        http.userDetailsService(servicioUsuarios);
        http
                .authorizeHttpRequests(aut -> aut
                        .requestMatchers("/", "/css/**", "/js/**", "/images/**", "/img/**", "/Iconos/**", "/registro", "/login", "/error").permitAll()
                        .requestMatchers("/productos/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers("/pedidos/**").authenticated()
                        .requestMatchers("/cliente/**").authenticated()
                        .requestMatchers("/clientes/**").authenticated()
                        .requestMatchers("/api/**").authenticated()
                        .requestMatchers("/reportes/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .csrf(csrf -> csrf

                        .ignoringRequestMatchers("/admin/**", "/pedidos/**", "/cliente/**", "/clientes/**", "/reportes/**", "/api/**")
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .successHandler(redireccionPorRol)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(salir -> salir.logoutUrl("/logout").logoutSuccessUrl("/login?logout=true").permitAll());
        return http.build();
    }
}