package com.barbershop.juanvec06.microreportes.Access.event;

import com.barbershop.juanvec06.microreportes.Access.ServicioRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Servicio;
import com.barbershop.juanvec06.microreportes.Config.RabbitMQConfig;
import com.barbershop.juanvec06.microreportes.DTOs.event.ServiceEventDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ServiceEventListener {

    @Autowired
    private ServicioRepository servicioRepository;

    @RabbitListener(queues = RabbitMQConfig.REPORTES_SERVICE_QUEUE)
    public void handleServiceEvent(ServiceEventDTO event) {
        System.out.println("Recibido evento de Servicio: " + event.getId());

        Servicio servicio = servicioRepository.findById(event.getId()).orElse(new Servicio());
        servicio.setId(event.getId());
        servicio.setNombre(event.getName());
        servicio.setDescripcion(event.getDescription());
        if (event.getPrice() != null) {
            servicio.setPrecio(event.getPrice().doubleValue());
        }
        servicio.setDuracionMin(event.getDuration());
        servicio.setEstado(event.getSystemStatus());
        
        if (servicio.getCategoria() == null) servicio.setCategoria("General");

        servicioRepository.save(servicio);
    }
}
