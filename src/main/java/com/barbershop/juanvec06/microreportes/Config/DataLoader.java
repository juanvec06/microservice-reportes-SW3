package com.barbershop.juanvec06.microreportes.Config;

import com.barbershop.juanvec06.microreportes.Access.BarberoRepository;
import com.barbershop.juanvec06.microreportes.Access.ReservaRepository;
import com.barbershop.juanvec06.microreportes.Access.ServicioRepository;
import com.barbershop.juanvec06.microreportes.Access.WorkshiftRepository;
import com.barbershop.juanvec06.microreportes.Access.entities.Barbero;
import com.barbershop.juanvec06.microreportes.Access.entities.HorarioLaboral;
import com.barbershop.juanvec06.microreportes.Access.entities.Reserva;
import com.barbershop.juanvec06.microreportes.Access.entities.Servicio;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Arrays;

@Component
public class DataLoader implements CommandLineRunner {

    private final BarberoRepository barberoRepository;
    private final ServicioRepository servicioRepository;
    private final ReservaRepository reservaRepository;
    private final WorkshiftRepository workshiftRepository;

    public DataLoader(BarberoRepository barberoRepository, ServicioRepository servicioRepository, ReservaRepository reservaRepository, WorkshiftRepository workshiftRepository) {
        this.barberoRepository = barberoRepository;
        this.servicioRepository = servicioRepository;
        this.reservaRepository = reservaRepository;
        this.workshiftRepository = workshiftRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        if (barberoRepository.count() > 0) {
            System.out.println("La base de datos ya contiene datos. Omitiendo carga de datos de prueba.");
            return; 
        }

        System.out.println("Cargando datos de prueba...");

        // Create Barbers
        Barbero b1 = new Barbero();
        b1.setName("Juan");
        b1.setLastName("Perez");
        b1.setAvailability(true);
        b1.setKeycloakId("testuser");
        b1.setDescription("Barbero experto en cortes clásicos");
        
        Barbero b2 = new Barbero();
        b2.setName("Carlos");
        b2.setLastName("Gomez");
        b2.setAvailability(true);
        b2.setKeycloakId("k2");
        b2.setDescription("Especialista en barbas");

        barberoRepository.saveAll(Arrays.asList(b1, b2));

        LocalTime startTime = LocalTime.now();

        // Create HorarioLaboral
        HorarioLaboral h1 = new HorarioLaboral();
        h1.setId(1L);
        h1.setBarbero(b1);
        h1.setDiaSemana("FRIDAY");
        h1.setHoraInicio(startTime.withHour(10).withMinute(0));
        h1.setHoraFin(startTime.withHour(10).withMinute(30));

        HorarioLaboral h2 = new HorarioLaboral();
        h2.setId(2L);
        h2.setBarbero(b1);
        h2.setDiaSemana("SATURDAY");
        h2.setHoraInicio(startTime.withHour(16).withMinute(0));
        h2.setHoraFin(startTime.withHour(16).withMinute(20));

        workshiftRepository.saveAll(Arrays.asList(h1, h2));
        // Create Services
        Servicio s1 = new Servicio();
        s1.setNombre("Corte Clasico");
        s1.setPrecio(20.0);
        s1.setDuracionMin(30);
        s1.setEstado("Activo");
        s1.setCategoria("Corte");
        s1.setDescripcion("Corte de cabello tradicional");

        Servicio s2 = new Servicio();
        s2.setNombre("Barba");
        s2.setPrecio(15.0);
        s2.setDuracionMin(20);
        s2.setEstado("Activo");
        s2.setCategoria("Barba");
        s2.setDescripcion("Perfilado y corte de barba");

        servicioRepository.saveAll(Arrays.asList(s1, s2));

        // Create Reservations
        LocalDateTime now = LocalDateTime.now();
        
        // Completed reservation for b1
        Reserva r1 = new Reserva();
        r1.setBarbero(b1);
        r1.setServicio(s1);
        r1.setInicioProgramado(now.minusDays(1).withHour(10).withMinute(0));
        r1.setFinProgramado(now.minusDays(1).withHour(10).withMinute(30));
        r1.setInicioReal(now.minusDays(1).withHour(10).withMinute(0));
        r1.setFinReal(now.minusDays(1).withHour(10).withMinute(30));
        r1.setPrecio(20.0);
        r1.setEstado("FINALIZADA");
        r1.setClienteId(1L);

        // Cancelled reservation for b1
        Reserva r2 = new Reserva();
        r2.setBarbero(b1);
        r2.setServicio(s2);
        r2.setInicioProgramado(now.minusDays(2).withHour(11).withMinute(0));
        r2.setFinProgramado(now.minusDays(2).withHour(11).withMinute(20));
        r2.setPrecio(15.0);
        r2.setEstado("CANCELADA");
        r2.setClienteId(2L);

        // Completed reservation for b2
        Reserva r3 = new Reserva();
        r3.setBarbero(b1);
        r3.setServicio(s1);
        r3.setInicioProgramado(now.minusDays(1).withHour(14).withMinute(0));
        r3.setFinProgramado(now.minusDays(1).withHour(14).withMinute(30));
        r3.setInicioReal(now.minusDays(1).withHour(14).withMinute(0));
        r3.setFinReal(now.minusDays(1).withHour(14).withMinute(30));
        r3.setPrecio(20.0);
        r3.setEstado("FINALIZADA");
        r3.setClienteId(3L);
        
        // Another completed for b1 to have more data
        Reserva r4 = new Reserva();
        r4.setBarbero(b1);
        r4.setServicio(s2);
        r4.setInicioProgramado(now.minusDays(3).withHour(16).withMinute(0));
        r4.setFinProgramado(now.minusDays(3).withHour(16).withMinute(20));
        r4.setInicioReal(now.minusDays(3).withHour(16).withMinute(0));
        r4.setFinReal(now.minusDays(3).withHour(16).withMinute(20));
        r4.setPrecio(15.0);
        r4.setEstado("FINALIZADA");
        r4.setClienteId(4L);

        reservaRepository.saveAll(Arrays.asList(r1, r2, r3, r4));
        
        System.out.println("Datos de prueba cargados exitosamente.");
    }
}
