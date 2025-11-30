package com.barbershop.juanvec06.microreportes.Access.entities;

import java.time.LocalTime;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class HorarioLaboral {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "barbero_id")
    private Barbero barbero;
    
    private String diaSemana;
    private LocalTime horaInicio;
    private LocalTime horaFin;
}
