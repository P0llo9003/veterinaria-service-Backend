package cl.sanmarcos.veterinaria.service;

import cl.sanmarcos.veterinaria.dto.BoletaDTO;
import cl.sanmarcos.veterinaria.dto.CrearBoletaDTO;
import cl.sanmarcos.veterinaria.dto.DetalleBoletaDTO;
import cl.sanmarcos.veterinaria.dto.ItemBoletaDTO;
import cl.sanmarcos.veterinaria.model.Boleta;
import cl.sanmarcos.veterinaria.model.DetalleBoleta;
import cl.sanmarcos.veterinaria.model.Producto;
import cl.sanmarcos.veterinaria.model.Usuario;
import cl.sanmarcos.veterinaria.repository.BoletaRepository;
import cl.sanmarcos.veterinaria.repository.ProductoRepository;
import cl.sanmarcos.veterinaria.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class BoletaService {

    static final int MAX_UNIDADES_POR_PRODUCTO = 100;

    private final BoletaRepository boletaRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Genera una boleta para el usuario autenticado.
     * Reglas de negocio: el precio SIEMPRE se toma de la base de datos (nunca del cliente),
     * los productos repetidos se unifican, el producto debe existir y el total se calcula en el servidor.
     */
    @Transactional
    public BoletaDTO crear(String nombreUsuario, CrearBoletaDTO datos) {
        Usuario usuario = usuarioRepository.findByUsuario(nombreUsuario)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sesión inválida"));

        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemBoletaDTO item : datos.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Boleta boleta = new Boleta();
        boleta.setUsuario(usuario);
        boleta.setFecha(LocalDateTime.now());

        long total = 0;
        for (Map.Entry<Long, Integer> entrada : cantidades.entrySet()) {
            Long idProducto = entrada.getKey();
            int cantidad = entrada.getValue();
            if (cantidad > MAX_UNIDADES_POR_PRODUCTO) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "La cantidad máxima por producto es " + MAX_UNIDADES_POR_PRODUCTO);
            }
            Producto producto = productoRepository.findById(idProducto)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El producto " + idProducto + " no existe"));

            long subtotal = (long) producto.getPrecio() * cantidad;
            total += subtotal;
            if (subtotal > Integer.MAX_VALUE || total > Integer.MAX_VALUE) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El total de la compra supera el máximo permitido");
            }

            DetalleBoleta detalle = new DetalleBoleta();
            detalle.setBoleta(boleta);
            detalle.setProducto(producto);
            detalle.setCantidad(cantidad);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal((int) subtotal);
            boleta.getDetalles().add(detalle);
        }
        boleta.setTotal((int) total);

        return aDTO(boletaRepository.save(boleta));
    }

    @Transactional(readOnly = true)
    public List<BoletaDTO> listar() {
        return boletaRepository.findAllByOrderByIdDesc().stream().map(this::aDTO).toList();
    }

    @Transactional(readOnly = true)
    public BoletaDTO buscar(Long id) {
        return aDTO(boletaRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Boleta no encontrada")));
    }

    private BoletaDTO aDTO(Boleta boleta) {
        List<DetalleBoletaDTO> detalle = boleta.getDetalles().stream()
            .map(d -> new DetalleBoletaDTO(d.getProducto().getId(), d.getProducto().getNombre(),
                d.getCantidad(), d.getPrecioUnitario(), d.getSubtotal()))
            .toList();
        return new BoletaDTO(boleta.getId(), boleta.getUsuario().getUsuario(), boleta.getFecha(), boleta.getTotal(), detalle);
    }
}
