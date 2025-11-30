package com.barbershop.juanvec06.microreportes.DTOs.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RendimientoBarberoDTO {
    private Long barberoId;
    private String nombre;
    private Double ocupacionPorcentaje;
}
