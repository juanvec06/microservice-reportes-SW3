package com.barbershop.juanvec06.microreportes.Access.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class Reserva {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    // Nota: Cliente se asume como ID para reportes, si se requiere entidad completa agregarla.
    private Long clienteId; 
    
    @ManyToOne
    @JoinColumn(name = "barbero_id")
    private Barbero barbero;
    
    @ManyToOne
    @JoinColumn(name = "servicio_id")
    private Servicio servicio;
    
    private LocalDateTime inicioProgramado;
    private LocalDateTime finProgramado;
    private LocalDateTime inicioReal;
    private LocalDateTime finReal;
    private Double precio;
    
    // Estados: EN_ESPERA, INASISTENCIA, EN_PROCESO, FINALIZADA, CANCELADA
    // Mapeados para reportes: "FINALIZADA" (Completado), "CANCELADA", "INASISTENCIA"
    private String estado; 
}