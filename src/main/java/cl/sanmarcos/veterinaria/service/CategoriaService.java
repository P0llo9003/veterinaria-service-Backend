package cl.sanmarcos.veterinaria.service;

import cl.sanmarcos.veterinaria.model.Categoria;
import cl.sanmarcos.veterinaria.repository.CategoriaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> findAll() {
        return categoriaRepository.findAll(Sort.by("id"));
    }

    public Categoria findById(Long id) {
        return categoriaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Categoría no encontrada"));
    }

    public Categoria save(Categoria categoria) {
        categoria.setId(null);
        categoria.setNombre(categoria.getNombre().trim());
        verificarNombreLibre(categoria.getNombre(), null);
        return categoriaRepository.save(categoria);
    }

    public Categoria update(Long id, Categoria categoria) {
        findById(id);
        categoria.setId(id);
        categoria.setNombre(categoria.getNombre().trim());
        verificarNombreLibre(categoria.getNombre(), id);
        return categoriaRepository.save(categoria);
    }

    public void delete(Long id) {
        Categoria categoria = findById(id);
        try {
            categoriaRepository.delete(categoria);
            categoriaRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: la categoría tiene productos asociados");
        }
    }

    private void verificarNombreLibre(String nombre, Long idActual) {
        categoriaRepository.findByNombreIgnoreCase(nombre)
            .filter(existente -> !existente.getId().equals(idActual))
            .ifPresent(existente -> {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La categoría ya existe");
            });
    }
}
