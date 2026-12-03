package cl.sanmarcos.veterinaria.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.sanmarcos.veterinaria.dto.BoletaDTO;
import cl.sanmarcos.veterinaria.dto.CrearBoletaDTO;
import cl.sanmarcos.veterinaria.dto.ItemBoletaDTO;
import cl.sanmarcos.veterinaria.model.Boleta;
import cl.sanmarcos.veterinaria.model.Categoria;
import cl.sanmarcos.veterinaria.model.Producto;
import cl.sanmarcos.veterinaria.model.Usuario;
import cl.sanmarcos.veterinaria.repository.BoletaRepository;
import cl.sanmarcos.veterinaria.repository.ProductoRepository;
import cl.sanmarcos.veterinaria.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BoletaServiceTest {

    @Mock BoletaRepository boletaRepository;
    @Mock ProductoRepository productoRepository;
    @Mock UsuarioRepository usuarioRepository;
    @InjectMocks BoletaService boletaService;

    private Usuario cliente;
    private Producto alimento;
    private Producto churu;

    @BeforeEach
    void preparar() {
        Categoria categoria = new Categoria(1L, "Alimentos");
        cliente = new Usuario(1L, "ana", "hash", "CLIENTE");
        alimento = new Producto(1L, "Alimento para Perros", 25000, "/IMG/comidaperro.png", categoria);
        churu = new Producto(2L, "Churu", 14990, "/IMG/churu.png", categoria);
    }

    @Test
    void calculaElTotalConLosPreciosDeLaBaseDeDatos() {
        when(usuarioRepository.findByUsuario("ana")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(1L)).thenReturn(Optional.of(alimento));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(churu));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> {
            Boleta b = inv.getArgument(0);
            b.setId(10L);
            return b;
        });

        BoletaDTO boleta = boletaService.crear("ana", new CrearBoletaDTO(List.of(
            new ItemBoletaDTO(1L, 2), new ItemBoletaDTO(2L, 1))));

        assertEquals(10L, boleta.id());
        assertEquals("ana", boleta.cliente());
        assertEquals(64990, boleta.total());
        assertEquals(2, boleta.detalle().size());
        assertEquals(50000, boleta.detalle().get(0).subtotal());
        assertEquals(25000, boleta.detalle().get(0).precioUnitario());
    }

    @Test
    void unificaLosProductosRepetidos() {
        when(usuarioRepository.findByUsuario("ana")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(2L)).thenReturn(Optional.of(churu));
        when(boletaRepository.save(any(Boleta.class))).thenAnswer(inv -> inv.getArgument(0));

        BoletaDTO boleta = boletaService.crear("ana", new CrearBoletaDTO(List.of(
            new ItemBoletaDTO(2L, 1), new ItemBoletaDTO(2L, 2))));

        assertEquals(1, boleta.detalle().size());
        assertEquals(3, boleta.detalle().get(0).cantidad());
        assertEquals(44970, boleta.total());
    }

    @Test
    void rechazaUnProductoQueNoExiste() {
        when(usuarioRepository.findByUsuario("ana")).thenReturn(Optional.of(cliente));
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> boletaService.crear("ana", new CrearBoletaDTO(List.of(new ItemBoletaDTO(99L, 1)))));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verify(boletaRepository, never()).save(any(Boleta.class));
    }

    @Test
    void rechazaCantidadesQueSuperanElMaximoAlUnificar() {
        when(usuarioRepository.findByUsuario("ana")).thenReturn(Optional.of(cliente));

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> boletaService.crear("ana", new CrearBoletaDTO(List.of(
                new ItemBoletaDTO(2L, 60), new ItemBoletaDTO(2L, 60)))));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void rechazaUnUsuarioInexistente() {
        when(usuarioRepository.findByUsuario("fantasma")).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
            () -> boletaService.crear("fantasma", new CrearBoletaDTO(List.of(new ItemBoletaDTO(1L, 1)))));

        assertEquals(HttpStatus.UNAUTHORIZED, error.getStatusCode());
    }

    @Test
    void buscarUnaBoletaInexistenteDevuelve404() {
        when(boletaRepository.findById(5L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class, () -> boletaService.buscar(5L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }
}
