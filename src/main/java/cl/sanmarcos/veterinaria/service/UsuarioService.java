package cl.sanmarcos.veterinaria.service;

import cl.sanmarcos.veterinaria.dto.CrearUsuarioDTO;
import cl.sanmarcos.veterinaria.dto.UsuarioDTO;
import cl.sanmarcos.veterinaria.model.Usuario;
import cl.sanmarcos.veterinaria.repository.UsuarioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public List<UsuarioDTO> listar() {
        return usuarioRepository.findAll(Sort.by("id")).stream()
            .map(u -> new UsuarioDTO(u.getId(), u.getUsuario(), u.getRol()))
            .toList();
    }

    // Solo el ADMIN llega aquí: puede crear usuarios con cualquier rol (ADMIN, VENDEDOR o CLIENTE).
    public UsuarioDTO crear(CrearUsuarioDTO datos) {
        String nombre = datos.usuario().trim();
        if (usuarioRepository.findByUsuario(nombre).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El usuario ya existe");
        }
        Usuario guardado = usuarioRepository.save(
            new Usuario(null, nombre, passwordEncoder.encode(datos.password()), datos.rol()));
        return new UsuarioDTO(guardado.getId(), guardado.getUsuario(), guardado.getRol());
    }
}
