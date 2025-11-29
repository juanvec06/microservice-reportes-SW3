package com.barbershop.juanvec06.microreportes.Domain;

import com.barbershop.juanvec06.microreportes.Access.entities.*;
import com.barbershop.juanvec06.microreportes.Access.BarberoRepository;
import com.barbershop.juanvec06.microreportes.Access.ReservaRepository;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReporteService {

    @Autowired private ReservaRepository reservaRepository;
    @Autowired private BarberoRepository barberoRepository;

    // === Lógica de Reportes ===

    // HU-01: Rendimiento de Barberos (Ocupación)
    public List<Map<String, Object>> obtenerRendimiento(int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);
        double horasTotales = 160.0; // RN-HU01-01: Fijo 160 horas

        // Obtener todas las reservas completadas del mes
        List<Reserva> reservas = reservaRepository.findByFechaAndEstado(inicioMes, finMes, "FINALIZADA");

        // Agrupar por barbero
        Map<Long, Double> minutosPorBarbero = reservas.stream()
            .collect(Collectors.groupingBy(
                r -> r.getBarbero().getId(),
                Collectors.summingDouble(r -> r.getServicio().getDuracionMin())
            ));

        List<Barbero> todosBarberos = barberoRepository.findAll();
        List<Map<String, Object>> reporte = new ArrayList<>();

        for (Barbero b : todosBarberos) {
            double minutosTrabajados = minutosPorBarbero.getOrDefault(b.getId(), 0.0);
            double horasTrabajadas = minutosTrabajados / 60.0;
            double porcentaje = (horasTrabajadas / horasTotales) * 100; // RN-HU01-03

            Map<String, Object> data = new HashMap<>();
            data.put("barberoId", b.getId());
            data.put("nombre", b.getNombre() + " " + b.getApellido());
            data.put("ocupacionPorcentaje", Math.round(porcentaje * 100.0) / 100.0);
            reporte.add(data);
        }
        return reporte;
    }

    // Endpoint para Barbero Individual (Reutiliza lógica HU-01)
    public Map<String, Object> obtenerMetricasBarbero(Long id, int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);
        
        List<Reserva> reservas = reservaRepository.findByBarberoAndFechaAndEstado(id, inicioMes, finMes, "FINALIZADA");
        double minutos = reservas.stream().mapToDouble(r -> r.getServicio().getDuracionMin()).sum();
        double porcentaje = ((minutos / 60.0) / 160.0) * 100;

        Map<String, Object> response = new HashMap<>();
        response.put("barberoId", id);
        response.put("mes", mes);
        response.put("ocupacion", Math.round(porcentaje * 100.0) / 100.0);
        response.put("serviciosCompletados", reservas.size());
        return response;
    }

    // HU-02: Cancelaciones (Histograma)
    public Map<Integer, Long> obtenerCancelaciones(int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);
        List<String> estadosCancelados = Arrays.asList("CANCELADA", "INASISTENCIA"); // RN-HU02-01

        List<Reserva> canceladas = reservaRepository.findByFechaAndEstados(inicioMes, finMes, estadosCancelados);

        // Agrupar por día del mes (RN-HU02-02: día original programado)
        Map<Integer, Long> histograma = new HashMap<>();
        // Inicializar todos los días en 0
        for (int i = 1; i <= inicioMes.toLocalDate().lengthOfMonth(); i++) {
            histograma.put(i, 0L);
        }
        
        // Llenar con datos
        for (Reserva r : canceladas) {
            int dia = r.getInicioProgramado().getDayOfMonth();
            histograma.put(dia, histograma.get(dia) + 1);
        }
        
        // Filtrar días futuros si es el mes actual (Criterio 3)
        if (mes == LocalDate.now().getMonthValue() && anio == LocalDate.now().getYear()) {
            int diaActual = LocalDate.now().getDayOfMonth();
            histograma.entrySet().removeIf(entry -> entry.getKey() > diaActual);
        }

        return histograma;
    }

    // HU-03: Tendencias de Servicios
    public Map<String, Long> obtenerTendencias(int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);

        List<Reserva> completadas = reservaRepository.findByFechaAndEstado(inicioMes, finMes, "FINALIZADA");

        // RN-HU03-02: Agrupar por nombre único
        return completadas.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getServicio().getNombre(),
                        Collectors.counting()
                ));
    }

    // === Listener RabbitMQ ===
    // Escucha cuando se crean/actualizan entidades en otros microservicios
    @RabbitListener(queues = "${app.rabbitmq.queue.novedades}")
    public void recibirNovedadEntidad(Object mensaje) {
        // En un caso real, deserializarías el mensaje a un DTO y guardarías en la BD local.
        // Ejemplo: if (mensaje instanceof ReservaDTO) reservaRepository.save(mapper.toEntity(mensaje));
        System.out.println("Recibida actualización de entidad: " + mensaje);
    }
}

