package com.veterinaria.americana.service;

import com.veterinaria.americana.entity.Consulta;
import com.veterinaria.americana.repository.ConsultaRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ConsultaService {

    @Autowired
    private ConsultaRepository consultaRepository; 
   
    @Transactional
    public Consulta agendarCita(Consulta consulta) {
        consulta.setEstado("PENDIENTE");
        return consultaRepository.save(consulta);
    }

    
    @Transactional
    public Consulta registrarAtencion(Long consultaId, String diagnostico, String tratamiento, String vacunas) {
        Consulta consulta = consultaRepository.findById(consultaId)
                .orElseThrow(() -> new RuntimeException("Consulta no encontrada"));
        
        consulta.setDiagnostico(diagnostico);
        consulta.setTratamiento(tratamiento);
        consulta.setHistorialVacunacion(vacunas);
        consulta.setEstado("ATENDIDA"); 
        
        return consultaRepository.save(consulta);
    }

  
    public List<Consulta> obtenerHistorialMascota(Long mascotaId) {
        return consultaRepository.findByMascotaIdOrderByFechaHoraDesc(mascotaId);
    }

   
 
    public List<Consulta> obtenerCitasDelDia(String estado) {
        LocalDateTime inicio = LocalDate.now().atStartOfDay(); 
        LocalDateTime fin = inicio.plusDays(1);               
        
       
        if (estado == null || estado.isEmpty() || "TODOS".equalsIgnoreCase(estado)) {
            return consultaRepository.findByFechaHoraBetween(inicio, fin);
        }
        
  
        return consultaRepository.findByEstadoAndFechaHoraBetween(estado.toUpperCase(), inicio, fin);
    }

   
    public List<Consulta> generarReporteCitasAtendidas(LocalDateTime inicio, LocalDateTime fin) {
        return consultaRepository.findByEstadoAndFechaHoraBetween("ATENDIDA", inicio, fin);
    }
 

    public long obtenerCantidadCitasHoy() {
        LocalDateTime inicio = LocalDate.now().atStartOfDay(); 
        LocalDateTime fin = inicio.plusDays(1);               
        return consultaRepository.contarCitasEnRango(inicio, fin);
    }

    public long obtenerCantidadCitasMes() {
        LocalDateTime inicio = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        LocalDateTime fin = LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).atStartOfDay().plusDays(1);
        return consultaRepository.contarCitasEnRango(inicio, fin);
    }

    public List<Object[]> obtenerReportePorTipo() {
        return consultaRepository.contarCitasPorTipoMascota();
    }

    public List<Object[]> obtenerReportePorRaza() {
        return consultaRepository.contarCitasPorRazaMascota();
    }
    public List<String> obtenerHorariosDisponibles(String fechaStr) {
       
        List<String> todosLosHorarios = List.of(
            "09:00",  "11:00", "13:00", "15:00", "17:00", "19:00"
        );
        
        if (fechaStr == null || fechaStr.isEmpty()) {
            return todosLosHorarios; 
        }
        
        List<String> horariosDisponibles = new java.util.ArrayList<>();
        
        try {
         
            java.time.LocalDate fechaElegida = java.time.LocalDate.parse(fechaStr);
            
            
            LocalDateTime inicioDia = fechaElegida.atStartOfDay();
            LocalDateTime finDia = fechaElegida.atTime(23, 59, 59);
            
           
            List<Consulta> citasOcupadasDelDia = consultaRepository.buscarCitasDelDia(inicioDia, finDia);
            
         
            for (String turno : todosLosHorarios) {
                java.time.LocalTime horaTurno = java.time.LocalTime.parse(turno);
                
                boolean estaOcupado = false;
                for (Consulta cita : citasOcupadasDelDia) {
                  
                    if (cita.getFechaHora().toLocalTime().equals(horaTurno)) {
                        estaOcupado = true;
                        break; 
                    }
                }
                
                
                if (!estaOcupado) {
                    horariosDisponibles.add(turno);
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            return todosLosHorarios;
        }
        
        return horariosDisponibles;
    }
}