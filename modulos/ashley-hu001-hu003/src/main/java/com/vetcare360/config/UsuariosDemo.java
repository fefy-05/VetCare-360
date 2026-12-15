package com.vetcare360.config;
import com.vetcare360.domain.Usuario;
import com.vetcare360.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
@Component
public class UsuariosDemo implements CommandLineRunner {
 private final UsuarioRepository repo; private final PasswordEncoder encoder;
 @Value("${vetcare.demo.enabled:false}") private boolean enabled;
 @Value("${vetcare.demo.password:}") private String password;
 public UsuariosDemo(UsuarioRepository repo, PasswordEncoder encoder){this.repo=repo;this.encoder=encoder;}
 @Override public void run(String... args){
  if(!enabled)return;
  if(password.length()<12)throw new IllegalStateException("DEMO_PASSWORD debe tener al menos 12 caracteres");
  for(String rol:new String[]{"ADMIN","RECEPCIONISTA","VETERINARIO","CLIENTE"}){
   String correo=rol.toLowerCase(java.util.Locale.ROOT)+"@vetcare.test";
   if(repo.existsByCorreo(correo))continue;
   Usuario u=new Usuario();u.setCorreo(correo);u.setNombre("Demo "+rol);u.setRol(rol);u.setPasswordHash(encoder.encode(password));repo.save(u);
  }
 }
}
