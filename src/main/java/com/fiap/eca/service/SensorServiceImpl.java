package com.fiap.eca.service;

import com.fiap.eca.model.Sensor;
import com.fiap.eca.repository.SensorRepository;
import com.fiap.eca.service.api.SensorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

@Service
public class SensorServiceImpl implements SensorService {

    @Autowired
    private SensorRepository sensorRepository;

    @Override
    public List<Sensor> listarSensores() {
        return sensorRepository.findAll();
    }

    @Override
    public List<Sensor> listarRecentes(int limit) {
        // método simples: usa consulta derivada de 50 e corta, ou poderia usar Pageable
        List<Sensor> top = sensorRepository.findTop50ByOrderByIdDesc();
        return top.size() > limit ? top.subList(0, limit) : top;
    }

    @Override
    public Sensor salvarSensor(Sensor sensor) {
        return sensorRepository.save(sensor);
    }

    @Override
    public Sensor buscarPorId(Long id) {
        return sensorRepository.findById(id).orElse(null);
    }

    @Override
    public void deletarSensor(Long id) {
        sensorRepository.deleteById(id);
    }

    // Novos métodos implementados
    @Override
    public List<Sensor> listarTodos() {
        return sensorRepository.findAll();
    }

    @Override
    public List<Sensor> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim, Pageable pageable) {
        return sensorRepository.findByDataHoraBetween(inicio, fim, pageable);
    }

    @Override
    public List<Sensor> buscarUltimas(Pageable pageable) {
        return sensorRepository.findLatest(pageable);
    }

    @Override
    public Map<String, Object> obterEstatisticas(LocalDateTime inicio, LocalDateTime fim) {
        List<Sensor> sensores = sensorRepository.findByDataHoraBetween(inicio, fim);

        Map<String, Object> stats = new HashMap<>();

        if (!sensores.isEmpty()) {
            // Estatísticas de temperatura
            OptionalDouble tempMedia = sensores.stream()
                    .filter(s -> s.getTemperaturaDs18b20() != null)
                    .mapToDouble(Sensor::getTemperaturaDs18b20)
                    .average();

            double tempMin = sensores.stream()
                    .filter(s -> s.getTemperaturaDs18b20() != null)
                    .mapToDouble(Sensor::getTemperaturaDs18b20)
                    .min().orElse(0.0);

            double tempMax = sensores.stream()
                    .filter(s -> s.getTemperaturaDs18b20() != null)
                    .mapToDouble(Sensor::getTemperaturaDs18b20)
                    .max().orElse(0.0);

            stats.put("temperatura", Map.of(
                    "media", tempMedia.orElse(0.0),
                    "minima", tempMin,
                    "maxima", tempMax));

            // Estatísticas de pressão
            OptionalDouble pressaoMedia = sensores.stream()
                    .filter(s -> s.getPressao02Hx710b() != null)
                    .mapToDouble(Sensor::getPressao02Hx710b)
                    .average();

            stats.put("pressao", Map.of(
                    "media", pressaoMedia.orElse(0.0)));

            // Estatísticas de velocidade
            OptionalDouble velocidadeMedia = sensores.stream()
                    .filter(s -> s.getVelocidadeMS() != null)
                    .mapToDouble(Sensor::getVelocidadeMS)
                    .average();

            stats.put("velocidade", Map.of(
                    "media", velocidadeMedia.orElse(0.0)));

            // Contagem de ativações da chave
            long chavesAtivadas = sensores.stream()
                    .filter(s -> s.getChaveFimDeCurso() != null && s.getChaveFimDeCurso())
                    .count();

            stats.put("chaveFimCurso", Map.of(
                    "ativacoes", chavesAtivadas,
                    "total", sensores.size()));
        }

        stats.put("totalRegistros", sensores.size());
        stats.put("periodo", Map.of("inicio", inicio, "fim", fim));

        return stats;
    }
}
