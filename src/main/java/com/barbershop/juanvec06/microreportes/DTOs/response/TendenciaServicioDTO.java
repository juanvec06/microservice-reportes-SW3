package com.barbershop.juanvec06.microreportes.DTOs.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TendenciaServicioDTO {
    private String servicio;
    private Long cantidad;
}
