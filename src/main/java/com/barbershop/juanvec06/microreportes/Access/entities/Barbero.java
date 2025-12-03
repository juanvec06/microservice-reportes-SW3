package com.barbershop.juanvec06.microreportes.Access.entities;

import jakarta.persistence.*;
import lombok.Data;


@Entity
@Data
public class Barbero {
    
    private String name;
    private String lastName;
    private String email;

    private String phone;

    private Boolean availability;

    private Boolean contract;

    private String description;

    private String image;

    @Id
    private String keycloakId;
    private String password;

    public Barbero() {
    }

   
}






