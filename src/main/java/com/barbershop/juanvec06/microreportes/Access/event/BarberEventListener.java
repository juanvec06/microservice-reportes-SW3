package com.barbershop.juanvec06.microreportes.Access.event;

import com.barbershop.juanvec06.microreportes.Access.BarberoRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Barbero;
import com.barbershop.juanvec06.microreportes.Config.RabbitMQConfig;
import com.barbershop.juanvec06.microreportes.DTOs.event.BarberEventDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class BarberEventListener {

    @Autowired
    private BarberoRepository barberoRepository;

    @RabbitListener(queues = RabbitMQConfig.REPORTES_BARBER_QUEUE)
    public void handleBarberEvent(BarberEventDTO event) {
        System.out.println("Recibido evento de Barbero: " + event.getId());
        
        Barbero barbero = barberoRepository.findById(event.getId()).orElse(new Barbero());
        barbero.setKeycloakId(event.getId());
        
        if (event.getName() != null) {
            String[] parts = event.getName().split(" ", 2);
            barbero.setName(parts[0]);
            if (parts.length > 1) {
                barbero.setLastName(parts[1]);
            } else {
                barbero.setLastName("");
            }
        }
        
        barbero.setAvailability(Boolean.TRUE.equals(event.getActive()));
        
        if (barbero.getDescription() == null) barbero.setDescription("Barbero sincronizado");
        
        barberoRepository.save(barbero);
    }
}
