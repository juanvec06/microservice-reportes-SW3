package com.barbershop.juanvec06.microreportes.Access.event;

import com.barbershop.juanvec06.microreportes.Access.BarberoRepository;
import com.barbershop.juanvec06.microreportes.Access.WorkshiftRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Barbero;
import com.barbershop.juanvec06.microreportes.Access.entities.HorarioLaboral;
import com.barbershop.juanvec06.microreportes.Config.RabbitMQConfig;
import com.barbershop.juanvec06.microreportes.DTOs.event.WorkshiftEventDTO;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class WorkShiftEvent {

    @Autowired
    private WorkshiftRepository workshiftRepository;
    
    @Autowired
    private BarberoRepository barberoRepository;

    @RabbitListener(queues = RabbitMQConfig.REPORTES_WORKSHIFT_QUEUE)
    public void handleWorkshiftEvent(WorkshiftEventDTO event) {
        try {
            System.out.println("Recibido evento de Turno (Workshift): " + event.getId());

            HorarioLaboral workshift = workshiftRepository.findById(event.getId()).orElse(new HorarioLaboral());
            workshift.setId(event.getId());
            
            workshift.setDiaSemana(event.getDayOfWeek());
            
            if (event.getStartTime() != null) {
                workshift.setHoraInicio(event.getStartTime());
            }
            
            if (event.getEndTime() != null) {
                workshift.setHoraFin(event.getEndTime());
            }
            
            if (event.getBarberId() != null) {
                Barbero barbero = barberoRepository.findById(event.getBarberId()).orElse(null);
                if (barbero != null) {
                    workshift.setBarbero(barbero);
                }
            }

            workshiftRepository.save(workshift);
        } catch (Exception e) {
            System.err.println("Error procesando evento de Workshift: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
