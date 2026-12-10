package com.vetcare360.config;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecurityFilterChain filterChain(HttpSecurity http)throws Exception{
  // Las rutas de clientes con datos privados quedan cerradas hasta implementar propiedad por usuario.
  return http.authorizeHttpRequests(a->a
    .requestMatchers("/registro","/login","/css/**","/error").permitAll()
    .requestMatchers("/usuarios/**","/inventario/**","/productos/**","/proveedores/**").hasRole("ADMIN")
    .requestMatchers(HttpMethod.GET,"/servicios").authenticated()
    .requestMatchers("/servicios/**").hasRole("ADMIN")
    .requestMatchers("/propietarios/**","/mascotas/**","/citas/**","/facturas/**").hasAnyRole("ADMIN","RECEPCIONISTA")
    .requestMatchers("/consultas/**","/vacunas/**").hasRole("VETERINARIO")
    .requestMatchers("/expedientes/**").hasAnyRole("ADMIN","VETERINARIO")
    .requestMatchers("/","/inicio","/cambiar-clave").authenticated()
    .anyRequest().denyAll())
   .formLogin(f->f.loginPage("/login").defaultSuccessUrl("/inicio",true).permitAll())
   .logout(l->l.logoutSuccessUrl("/login?logout").permitAll())
   .build();
 }
}
