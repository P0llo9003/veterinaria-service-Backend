package cl.sanmarcos.veterinaria.service;

import cl.sanmarcos.veterinaria.model.Producto;
import cl.sanmarcos.veterinaria.repository.CategoriaRepository;
import cl.sanmarcos.veterinaria.repository.ProductoRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public List<Producto> findAll() {
        return productoRepository.findAll(Sort.by("id"));
    }

    public Producto findById(Long id) {
        return productoRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Producto no encontrado"));
    }

    public Producto save(Producto producto) {
        producto.setId(null);
        preparar(producto);
        return productoRepository.save(producto);
    }

    public Producto update(Long id, Producto producto) {
        findById(id);
        producto.setId(id);
        preparar(producto);
        return productoRepository.save(producto);
    }

    public void delete(Long id) {
        Producto producto = findById(id);
        try {
            productoRepository.delete(producto);
            productoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            // El producto ya fue vendido (existe en algún detalle de boleta).
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No se puede eliminar: el producto tiene ventas registradas");
        }
    }

    // Regla de negocio: todo producto pertenece a una categoría existente.
    private void preparar(Producto producto) {
        producto.setNombre(producto.getNombre().trim());
        Long idCategoria = producto.getCategoria().getId();
        if (idCategoria == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría es obligatoria");
        }
        producto.setCategoria(categoriaRepository.findById(idCategoria)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "La categoría no existe")));
    }
}
