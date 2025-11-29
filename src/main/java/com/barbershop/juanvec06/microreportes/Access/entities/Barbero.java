package com.barbershop.juanvec06.microreportes.Access.entities;

import jakarta.persistence.*;
import lombok.Data;


@Entity
@Data
public class Barbero {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String keycloakId;
    
    private String apellido;
    private String nombre;
    private String descripcion;
    private String fotoURL;
    private String estado; // Activo, Inactivo, No disponible
}






