package cl.sanmarcos.veterinaria.dto;

public record DetalleBoletaDTO(Long productoId, String producto, Integer cantidad, Integer precioUnitario, Integer subtotal) {}
