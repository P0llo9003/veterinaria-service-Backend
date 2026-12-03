package cl.sanmarcos.veterinaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;

import cl.sanmarcos.veterinaria.model.Categoria;
import cl.sanmarcos.veterinaria.model.Producto;
import cl.sanmarcos.veterinaria.repository.CategoriaRepository;
import cl.sanmarcos.veterinaria.repository.ProductoRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock ProductoRepository productoRepository;
    @Mock CategoriaRepository categoriaRepository;
    @InjectMocks ProductoService productoService;

    private Producto nuevo(Long idCategoria) {
        return new Producto(99L, "  Pelota  ", 4990, "/IMG/mordedor-real.png", new Categoria(idCategoria, null));
    }

    @Test
    void crearIgnoraElIdEnviadoLimpiaElNombreYCargaLaCategoria() {
        when(categoriaRepository.findById(2L)).thenReturn(Optional.of(new Categoria(2L, "Juguetes")));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        Producto guardado = productoService.save(nuevo(2L));

        assertNull(guardado.getId());
        assertEquals("Pelota", guardado.getNombre());
        assertEquals("Juguetes", guardado.getCategoria().getNombre());
    }

    @Test
    void crearConCategoriaInexistenteDevuelve400() {
        when(categoriaRepository.findById(77L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> productoService.save(nuevo(77L)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void crearSinIdDeCategoriaDevuelve400() {
        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> productoService.save(nuevo(null)));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void actualizarUnProductoInexistenteDevuelve404() {
        when(productoRepository.findById(5L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> productoService.update(5L, nuevo(1L)));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void noSePuedeEliminarUnProductoConVentas() {
        Producto existente = nuevo(1L);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(existente));
        doThrow(new DataIntegrityViolationException("fk")).when(productoRepository).delete(existente);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> productoService.delete(1L));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
    }
}
