package com.barbershop.juanvec06.microreportes.Controllers;

import com.barbershop.juanvec06.microreportes.Domain.ReporteService;
import com.barbershop.juanvec06.microreportes.DTOs.response.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
//@CrossOrigin(origins={"http://localhost:8081","http://localhost:4200"}, methods = {RequestMethod.GET})
//@CrossOrigin(origins = "*") // Permitir acceso desde Angular
public class ReportesController {

    @Autowired
    private ReporteService reporteService;

    // === ROL BARBERO ===
    // Ruta: /barbero/{id}
    @GetMapping("/barbero/{id}")
    public ResponseEntity<MetricasBarberoDTO> getMetricasBarbero(
            @PathVariable String id,
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio) {
        
        // Valores por defecto al mes actual si no se envían
        if (mes == null) mes = LocalDate.now().getMonthValue();
        if (anio == null) anio = LocalDate.now().getYear();

        return ResponseEntity.ok(reporteService.obtenerMetricasBarbero(id, mes, anio));
    }

    // === ROL ADMINISTRADOR ===
    
    @GetMapping("/admin/servicios")
    public ResponseEntity<?> getReporteServicios(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio) {
        if (mes == null) mes = LocalDate.now().getMonthValue();
        if (anio == null) anio = LocalDate.now().getYear();
        
        List<TendenciaServicioDTO> data = reporteService.obtenerTendencias(mes, anio);
        if (data.isEmpty()) {
            return ResponseEntity.ok("No se ofrecieron servicios con reserva en el mes seleccionado");
        }
        return ResponseEntity.ok(data);
    }

    @GetMapping("/admin/cancelaciones")
    public ResponseEntity<List<CancelacionDiaDTO>> getReporteCancelaciones(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio) {
        if (mes == null) mes = LocalDate.now().getMonthValue();
        if (anio == null) anio = LocalDate.now().getYear();
        
        return ResponseEntity.ok(reporteService.obtenerCancelaciones(mes, anio));
    }

    @GetMapping("/admin/rendimiento")
    public ResponseEntity<?> getReporteRendimiento(
            @RequestParam(required = false) Integer mes,
            @RequestParam(required = false) Integer anio) {
        if (mes == null) mes = LocalDate.now().getMonthValue();
        if (anio == null) anio = LocalDate.now().getYear();
        
        List<RendimientoBarberoDTO> data = reporteService.obtenerRendimiento(mes, anio);
        if (data.isEmpty() || data.stream().allMatch(d -> d.getOcupacionPorcentaje() == 0.0)) {
             // Nota: El requerimiento dice mostrar mensaje si no hay datos, 
             // aquí devolvemos la lista vacía o mensaje según prefiera el frontend.
             // Para cumplir estricto el PDF "No hay datos...":
             if(data.isEmpty()) return ResponseEntity.ok("No hay datos de ocupación para el mes seleccionado");
        }
        return ResponseEntity.ok(data);
    }
}