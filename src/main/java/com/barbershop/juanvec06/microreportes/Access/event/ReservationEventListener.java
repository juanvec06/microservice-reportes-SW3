package com.barbershop.juanvec06.microreportes.Access.event;

import com.barbershop.juanvec06.microreportes.Access.BarberoRepository;
import com.barbershop.juanvec06.microreportes.Access.ReservaRepository;
import com.barbershop.juanvec06.microreportes.Access.ServicioRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Barbero;
import com.barbershop.juanvec06.microreportes.Access.entities.Reserva;
import com.barbershop.juanvec06.microreportes.Access.entities.Servicio;
import com.barbershop.juanvec06.microreportes.Config.RabbitMQConfig;
import com.barbershop.juanvec06.microreportes.DTOs.event.ReservationEventDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ReservationEventListener {

    @Autowired private ReservaRepository reservaRepository;
    @Autowired private BarberoRepository barberoRepository;
    @Autowired private ServicioRepository servicioRepository;

    @RabbitListener(queues = RabbitMQConfig.REPORTES_RESERVATION_QUEUE)
    public void handleReservationEvent(ReservationEventDTO event) {
        System.out.println("Recibido evento de Reserva: " + event.getId());

        Reserva reserva = reservaRepository.findById(event.getId()).orElse(new Reserva());
        reserva.setId(event.getId());
        reserva.setInicioProgramado(event.getStart());
        reserva.setEstado(event.getStatus());
        
        if (event.getBarberId() != null) {
            Barbero barbero = barberoRepository.findById(event.getBarberId()).orElse(null);
            if (barbero != null) {
                reserva.setBarbero(barbero);
            }
        }

        if (event.getServiceId() != null) {
            Servicio servicio = servicioRepository.findById(event.getServiceId()).orElse(null);
            if (servicio != null) {
                reserva.setServicio(servicio);
                if (reserva.getFinProgramado() == null && servicio.getDuracionMin() != null) {
                    reserva.setFinProgramado(reserva.getInicioProgramado().plusMinutes(servicio.getDuracionMin()));
                }
                if (reserva.getPrecio() == null) {
                    reserva.setPrecio(servicio.getPrecio());
                }
            }
        }
        
        if (reserva.getClienteId() == null) reserva.setClienteId(0L); 

        reservaRepository.save(reserva);
    }
}
