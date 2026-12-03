package cl.sanmarcos.veterinaria.dto;

import java.time.LocalDateTime;
import java.util.List;

public record BoletaDTO(Long id, String cliente, LocalDateTime fecha, Integer total, List<DetalleBoletaDTO> detalle) {}
