package com.fiap.eca.service.api;

import com.fiap.eca.model.Sensor;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface SensorService {
    // Métodos existentes
    List<Sensor> listarSensores();
    List<Sensor> listarRecentes(int limit);
    Sensor salvarSensor(Sensor sensor);
    Sensor buscarPorId(Long id);
    void deletarSensor(Long id);
    
    // Novos métodos para dados históricos
    List<Sensor> listarTodos();
    List<Sensor> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim, Pageable pageable);
    List<Sensor> buscarUltimas(Pageable pageable);
    Map<String, Object> obterEstatisticas(LocalDateTime inicio, LocalDateTime fim);
}


