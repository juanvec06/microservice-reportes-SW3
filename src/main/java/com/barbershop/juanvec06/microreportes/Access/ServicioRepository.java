package com.barbershop.juanvec06.microreportes.Access;

import org.springframework.data.jpa.repository.JpaRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Servicio;

public interface ServicioRepository extends JpaRepository<Servicio, Long> {
}
