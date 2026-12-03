package cl.sanmarcos.veterinaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import cl.sanmarcos.veterinaria.dto.CredencialesDTO;
import cl.sanmarcos.veterinaria.dto.SesionDTO;
import cl.sanmarcos.veterinaria.model.Usuario;
import cl.sanmarcos.veterinaria.repository.UsuarioRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UsuarioRepository usuarioRepository;
    @Mock JwtEncoder jwtEncoder;

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private AuthService authService;

    @BeforeEach
    void preparar() {
        authService = new AuthService(usuarioRepository, passwordEncoder, jwtEncoder);
    }

    private void tokenSimulado() {
        Jwt jwt = Jwt.withTokenValue("token-de-prueba").header("alg", "HS256").claim("sub", "x").build();
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(jwt);
    }

    @Test
    void elRegistroSiempreCreaUnClienteConLaClaveEncriptada() {
        tokenSimulado();
        when(usuarioRepository.findByUsuario("ana")).thenReturn(Optional.empty());
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        SesionDTO sesion = authService.registrar(new CredencialesDTO("ana", "clave123"));

        assertEquals("CLIENTE", sesion.rol());
        assertEquals("ana", sesion.usuario());
        assertEquals("token-de-prueba", sesion.token());
    }

    @Test
    void elRegistroRechazaUnUsuarioRepetido() {
        when(usuarioRepository.findByUsuario("ana"))
            .thenReturn(Optional.of(new Usuario(1L, "ana", "hash", "CLIENTE")));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> authService.registrar(new CredencialesDTO("ana", "clave123")));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }

    @Test
    void elLoginConClaveCorrectaEntregaElRolDelUsuario() {
        tokenSimulado();
        String hash = passwordEncoder.encode("clave123");
        assertNotEquals("clave123", hash);
        when(usuarioRepository.findByUsuario("vende"))
            .thenReturn(Optional.of(new Usuario(2L, "vende", hash, "VENDEDOR")));

        SesionDTO sesion = authService.login(new CredencialesDTO("vende", "clave123"));

        assertEquals("VENDEDOR", sesion.rol());
    }

    @Test
    void elLoginConClaveIncorrectaDevuelve401() {
        when(usuarioRepository.findByUsuario("ana"))
            .thenReturn(Optional.of(new Usuario(1L, "ana", passwordEncoder.encode("clave123"), "CLIENTE")));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> authService.login(new CredencialesDTO("ana", "otraClave")));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    @Test
    void renovarUnUsuarioInexistenteDevuelve401() {
        when(usuarioRepository.findByUsuario("fantasma")).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> authService.renovar("fantasma"));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }
}
