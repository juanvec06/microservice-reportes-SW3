package com.barbershop.juanvec06.microreportes.Access;

import org.springframework.data.jpa.repository.JpaRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Barbero;

public interface BarberoRepository extends JpaRepository<Barbero, String> {}
