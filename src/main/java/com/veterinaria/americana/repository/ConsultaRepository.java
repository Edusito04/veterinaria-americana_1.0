package com.veterinaria.americana.repository;

import com.veterinaria.americana.entity.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    
  
    List<Consulta> findByMascotaIdOrderByFechaHoraDesc(Long mascotaId);
   
    
    List<Consulta> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
    
   
    List<Consulta> findByEstadoAndFechaHoraBetween(String estado, LocalDateTime inicio, LocalDateTime fin);

 
    @Query("SELECT COUNT(c) FROM Consulta c WHERE c.fechaHora >= :inicio AND c.fechaHora < :fin")
    long contarCitasEnRango(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);


    @Query("SELECT c.mascota.especie, COUNT(c) FROM Consulta c GROUP BY c.mascota.especie")
    List<Object[]> contarCitasPorTipoMascota();


    @Query("SELECT c.mascota.raza, COUNT(c) FROM Consulta c GROUP BY c.mascota.raza")
    List<Object[]> contarCitasPorRazaMascota();
    
    
    @Query("SELECT c FROM Consulta c WHERE c.fechaHora >= :inicio AND c.fechaHora <= :fin")
    List<Consulta> buscarCitasDelDia(@Param("inicio") LocalDateTime inicio, @Param("fin") LocalDateTime fin);
}