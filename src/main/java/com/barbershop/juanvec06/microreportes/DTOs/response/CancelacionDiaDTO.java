package com.barbershop.juanvec06.microreportes.DTOs.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CancelacionDiaDTO {
    private Integer dia;
    private Long cantidad;
}
