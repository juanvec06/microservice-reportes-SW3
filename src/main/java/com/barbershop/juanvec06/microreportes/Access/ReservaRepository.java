package com.barbershop.juanvec06.microreportes.Access;

import org.springframework.data.jpa.repository.JpaRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Reserva;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDateTime;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    
    // Para Reporte de Rendimiento y Tendencias (Filtrar por rango de fecha y estado)
    @Query("SELECT r FROM Reserva r WHERE r.inicioProgramado BETWEEN :start AND :end AND r.estado = :estado")
    List<Reserva> findByFechaAndEstado(@Param("start") LocalDateTime start, 
                                       @Param("end") LocalDateTime end, 
                                       @Param("estado") String estado);

    // Para Reporte de Cancelaciones (Filtrar por rango y estados múltiples)
    @Query("SELECT r FROM Reserva r WHERE r.inicioProgramado BETWEEN :start AND :end AND r.estado IN :estados")
    List<Reserva> findByFechaAndEstados(@Param("start") LocalDateTime start, 
                                        @Param("end") LocalDateTime end, 
                                        @Param("estados") List<String> estados);
    
    // Para Reporte Individual de Barbero
    @Query("SELECT r FROM Reserva r WHERE r.barbero.keycloakId = :barberoId AND r.inicioProgramado BETWEEN :start AND :end AND r.estado = :estado")
    List<Reserva> findByBarberoAndFechaAndEstado(@Param("barberoId") String barberoId,
                                                 @Param("start") LocalDateTime start, 
                                                 @Param("end") LocalDateTime end, 
                                                 @Param("estado") String estado);
}