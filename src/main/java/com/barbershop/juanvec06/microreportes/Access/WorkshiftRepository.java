package com.barbershop.juanvec06.microreportes.Access;

import org.springframework.data.jpa.repository.JpaRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.HorarioLaboral;
import java.util.List;

public interface WorkshiftRepository extends JpaRepository<HorarioLaboral, Long> {
    List<HorarioLaboral> findByBarberoKeycloakId(String keycloakId);
}