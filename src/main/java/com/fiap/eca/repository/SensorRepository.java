package com.fiap.eca.repository;

import com.fiap.eca.model.Sensor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SensorRepository extends JpaRepository<Sensor, Long> {
    
    // Método existente
    List<Sensor> findTop50ByOrderByIdDesc();
    
    // Buscar sensores por período de data
    List<Sensor> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim);
    
    // Buscar sensores por período com paginação
    List<Sensor> findByDataHoraBetween(LocalDateTime inicio, LocalDateTime fim, Pageable pageable);
    
    // Buscar últimos sensores ordenados por data
    @Query("SELECT s FROM Sensor s ORDER BY s.dataHora DESC")
    List<Sensor> findLatest(Pageable pageable);
    
    // Buscar sensor mais recente
    @Query("SELECT s FROM Sensor s ORDER BY s.dataHora DESC LIMIT 1")
    Sensor findLatest();
}


