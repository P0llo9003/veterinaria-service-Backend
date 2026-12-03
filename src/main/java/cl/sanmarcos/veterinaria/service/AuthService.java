package cl.sanmarcos.veterinaria.service;

import cl.sanmarcos.veterinaria.dto.CredencialesDTO;
import cl.sanmarcos.veterinaria.dto.SesionDTO;
import cl.sanmarcos.veterinaria.model.Usuario;
import cl.sanmarcos.veterinaria.repository.UsuarioRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    // Todo usuario que se registra queda con rol CLIENTE; el ADMIN solo existe por el changelog.
    public SesionDTO registrar(CredencialesDTO datos) {
        String nombre = datos.usuario().trim();
        if (usuarioRepository.findByUsuario(nombre).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        return emitir(usuarioRepository.save(
            new Usuario(null, nombre, passwordEncoder.encode(datos.password()), "CLIENTE")));
    }

    public SesionDTO login(CredencialesDTO datos) {
        Usuario usuario = usuarioRepository.findByUsuario(datos.usuario().trim())
            .filter(u -> passwordEncoder.matches(datos.password(), u.getPassword()))
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Usuario o contraseña incorrectos"));
        return emitir(usuario);
    }

    public SesionDTO renovar(String nombre) {
        return emitir(usuarioRepository.findByUsuario(nombre)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida")));
    }

    private SesionDTO emitir(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .subject(usuario.getUsuario())
            .claim("rol", usuario.getRol())
            .issuedAt(ahora)
            .expiresAt(ahora.plus(30, ChronoUnit.MINUTES))
            .build();
        String token = jwtEncoder.encode(
            JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new SesionDTO(token, usuario.getUsuario(), usuario.getRol());
    }
}
