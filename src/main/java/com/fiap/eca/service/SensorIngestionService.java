package com.fiap.eca.service;

import com.fiap.eca.dto.SensorReadingDTO;
import com.fiap.eca.model.Sensor;
import com.fiap.eca.service.api.SensorService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class SensorIngestionService {
    private final SensorService sensorService;
    private final SimpMessagingTemplate messagingTemplate;
    private final MetricsService metricsService;

    public SensorIngestionService(SensorService sensorService,
                                  SimpMessagingTemplate messagingTemplate,
                                  MetricsService metricsService) {
        this.sensorService = sensorService;
        this.messagingTemplate = messagingTemplate;
        this.metricsService = metricsService;
    }

    public Sensor ingest(SensorReadingDTO dto) {
        Sensor s = map(dto);
        Sensor saved = sensorService.salvarSensor(s);
        metricsService.markReading();
        messagingTemplate.convertAndSend("/topic/sensores", saved);
        return saved;
    }

    private Sensor map(SensorReadingDTO dto) {
        Sensor s = new Sensor();
        s.setPressao02Hx710b(dto.getPressao02Hx710b());
        s.setTemperaturaDs18b20(dto.getTemperaturaDs18b20());
        s.setChaveFimDeCurso(dto.getChaveFimDeCurso() != null && dto.getChaveFimDeCurso() == 1);
        s.setVibracaoVibX(dto.getVibracaoVibX());
        s.setVibracaoVibY(dto.getVibracaoVibY());
        s.setVibracaoVibZ(dto.getVibracaoVibZ());
        s.setVelocidadeMS(dto.getVelocidadeMS());
        s.setDataHora(LocalDateTime.now());
        return s;
    }
}
