package com.fiap.eca.controller;

import com.fiap.eca.model.Reading;
import com.fiap.eca.service.api.ReadingService;
import com.fiap.eca.dto.SensorReadingDTO;
import com.fiap.eca.service.SensorIngestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/readings")
@CrossOrigin(origins = "*")
public class ReadingController {
    
    private final ReadingService readingService;
    private final SensorIngestionService ingestionService;

    public ReadingController(ReadingService readingService, SensorIngestionService ingestionService) {
        this.readingService = readingService;
        this.ingestionService = ingestionService;
    }
    
    @PostMapping
    public ResponseEntity<Reading> createReading(@RequestBody Reading reading) {
        Reading savedReading = readingService.saveReading(reading);
        return ResponseEntity.ok(savedReading);
    }
    
    @GetMapping
    public ResponseEntity<List<Reading>> getAllReadings() {
        return ResponseEntity.ok(readingService.getAllReadings());
    }
    
    @GetMapping("/{sensorId}")
    public ResponseEntity<List<Reading>> getReadingsBySensorId(@PathVariable String sensorId) {
        return ResponseEntity.ok(readingService.getReadingsBySensorId(sensorId));
    }

    // Ingestão HTTP alternativa às leituras seriais
    @PostMapping("/ingest")
    public ResponseEntity<?> ingest(@RequestBody SensorReadingDTO dto) {
        return ResponseEntity.ok(ingestionService.ingest(dto));
    }
} 