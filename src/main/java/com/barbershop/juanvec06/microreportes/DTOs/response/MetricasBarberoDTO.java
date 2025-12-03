package com.barbershop.juanvec06.microreportes.DTOs.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MetricasBarberoDTO {
    private String barberoId;
    private Integer mes;
    private Double ocupacion;
    private Integer serviciosCompletados;
}
