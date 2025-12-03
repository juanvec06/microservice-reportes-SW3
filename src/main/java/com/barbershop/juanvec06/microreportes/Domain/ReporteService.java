package com.barbershop.juanvec06.microreportes.Domain;

import com.barbershop.juanvec06.microreportes.Access.entities.*;
import com.barbershop.juanvec06.microreportes.Access.BarberoRepository;
import com.barbershop.juanvec06.microreportes.Access.ReservaRepository;
import com.barbershop.juanvec06.microreportes.DTOs.response.*;
import com.barbershop.juanvec06.microreportes.Controllers.controladorExcepciones.excepcionesPropias.EntidadNoExisteException;
import com.barbershop.juanvec06.microreportes.Controllers.controladorExcepciones.excepcionesPropias.ReglaNegocioExcepcion;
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
    @Autowired private com.barbershop.juanvec06.microreportes.Access.WorkshiftRepository workshiftRepository;

    // === Lógica de Reportes ===

    // HU-01: Rendimiento de Barberos (Ocupación)
    public List<RendimientoBarberoDTO> obtenerRendimiento(int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);
        double horasTotales = 160.0; // Fijo 160 horas por defecto

        // Obtener todas las reservas completadas del mes
        List<Reserva> reservas = reservaRepository.findByFechaAndEstado(inicioMes, finMes, "FINALIZADA");

        // Agrupar por barbero
        Map<String, Double> minutosPorBarbero = reservas.stream()
            .collect(Collectors.groupingBy(
                r -> r.getBarbero().getKeycloakId(),
                Collectors.summingDouble(r -> r.getServicio().getDuracionMin())
            ));

        List<Barbero> todosBarberos = barberoRepository.findAll();
        List<RendimientoBarberoDTO> reporte = new ArrayList<>();

        for (Barbero b : todosBarberos) {
            double minutosTrabajados = minutosPorBarbero.getOrDefault(b.getKeycloakId(), 0.0);
            double horasTrabajadas = minutosTrabajados / 60.0;
            horasTotales = calcularMinutosTotalesMes(b.getKeycloakId(), mes, anio) / 60.0;
            double porcentaje = (horasTrabajadas / horasTotales) * 100; // RN-HU01-03

            reporte.add(new RendimientoBarberoDTO(
                b.getKeycloakId(),
                b.getName() + " " + b.getLastName(),
                Math.round(porcentaje * 100.0) / 100.0
            ));
        }
        return reporte;
    }

    // Endpoint para Barbero Individual (Reutiliza lógica HU-01)
    public MetricasBarberoDTO obtenerMetricasBarbero(String id, int mes, int anio) {
        if (!barberoRepository.existsById(id)) {
            throw new EntidadNoExisteException("Barbero con id " + id + " no existe");
        }

        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);
        
        List<Reserva> reservas = reservaRepository.findByBarberoAndFechaAndEstado(id, inicioMes, finMes, "FINALIZADA");
        double minutosTrabajados = reservas.stream().mapToDouble(r -> r.getServicio().getDuracionMin()).sum();
        
        // Calcular minutos totales basados en horarios laborales
        double minutosTotales = calcularMinutosTotalesMes(id, mes, anio);
        
        double porcentaje = (minutosTotales > 0) ? (minutosTrabajados / minutosTotales) * 100 : 0.0;

        return new MetricasBarberoDTO(
            id,
            mes,
            Math.round(porcentaje * 100.0) / 100.0,
            reservas.size()
        );
    }

    private double calcularMinutosTotalesMes(String barberoId, int mes, int anio) {
        List<HorarioLaboral> horarios = workshiftRepository.findByBarberoKeycloakId(barberoId);
        if (horarios.isEmpty()) return 160.0 * 60.0; // Fallback si no hay horarios definidos

        double minutosTotales = 0;
        LocalDate date = LocalDate.of(anio, mes, 1);
        int daysInMonth = date.lengthOfMonth();

        for (int i = 0; i < daysInMonth; i++) {
            LocalDate currentDate = date.plusDays(i);
            String dayOfWeek = currentDate.getDayOfWeek().toString(); // e.g., "MONDAY"

            // Buscar si hay horario para este día
            // Nota: Asumimos que HorarioLaboral guarda el día en inglés mayúsculas como DayOfWeek.toString()
            // Si se guarda en español o diferente, habría que mapear.
            // El WorkShiftEvent usa event.getDayOfWeek() que viene del DTO.
            
            for (HorarioLaboral h : horarios) {
                if (h.getDiaSemana().equalsIgnoreCase(dayOfWeek)) {
                    try {
                        LocalTime start = h.getHoraInicio();
                        LocalTime end = h.getHoraFin();
                        long minutes = java.time.Duration.between(start, end).toMinutes();
                        minutosTotales += minutes;
                    } catch (Exception e) {
                        // Ignorar errores de calculo
                        System.err.println("Error calculando duracion: " + e.getMessage());
                    }
                }
            }
        }
        return minutosTotales > 0 ? minutosTotales : 160.0 * 60.0;
    }

    // HU-02: Cancelaciones (Histograma)
    public List<CancelacionDiaDTO> obtenerCancelaciones(int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);
        List<String> estadosCancelados = Arrays.asList("CANCELADA", "INASISTENCIA"); // RN-HU02-01

        List<Reserva> canceladas = reservaRepository.findByFechaAndEstados(inicioMes, finMes, estadosCancelados);

        // Agrupar por día del mes (RN-HU02-02: día original programado)
        Map<Integer, Long> histograma = new HashMap<>();
        // Inicializar todos los días en 0
        int daysInMonth = inicioMes.toLocalDate().lengthOfMonth();
        for (int i = 1; i <= daysInMonth; i++) {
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

        return histograma.entrySet().stream()
            .map(entry -> new CancelacionDiaDTO(entry.getKey(), entry.getValue()))
            .sorted(Comparator.comparingInt(CancelacionDiaDTO::getDia))
            .collect(Collectors.toList());
    }

    // HU-03: Tendencias de Servicios
    public List<TendenciaServicioDTO> obtenerTendencias(int mes, int anio) {
        LocalDateTime inicioMes = LocalDateTime.of(anio, mes, 1, 0, 0);
        LocalDateTime finMes = inicioMes.plusMonths(1).minusSeconds(1);

        List<Reserva> completadas = reservaRepository.findByFechaAndEstado(inicioMes, finMes, "FINALIZADA");

        if (completadas.isEmpty()) {
            throw new ReglaNegocioExcepcion("No hay reservas finalizadas para el periodo solicitado");
        }

        // RN-HU03-02: Agrupar por nombre único
        Map<String, Long> conteo = completadas.stream()
                .collect(Collectors.groupingBy(
                        r -> r.getServicio().getNombre(),
                        Collectors.counting()
                ));
        
        return conteo.entrySet().stream()
            .map(entry -> new TendenciaServicioDTO(entry.getKey(), entry.getValue()))
            .collect(Collectors.toList());
    }
}

