package com.barbershop.juanvec06.microreportes.Access.entities;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class Servicio {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String nombre;
    
    private Integer duracionMin;
    private String categoria;
    private Double precio;
    private String descripcion;
    private String estado; // Activo, Inactivo, No disponible
}
