package com.fiap.eca.controller;

import com.fiap.eca.model.Sensor;
import com.fiap.eca.service.api.SensorService;
import com.fiap.eca.service.MetricsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/sensores")
public class SensorController {

    @Autowired
    private SensorService sensorService;

    @Autowired
    private MetricsService metricsService;

    // Endpoints existentes
    @GetMapping
    public ResponseEntity<List<Sensor>> listarTodos() {
        List<Sensor> sensores = sensorService.listarTodos();
        return ResponseEntity.ok(sensores);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Sensor> buscarPorId(@PathVariable Long id) {
        Sensor sensor = sensorService.buscarPorId(id);
        return ResponseEntity.ok(sensor);
    }

    // NOVO: Buscar dados históricos com filtros de data
    @GetMapping("/historico")
    public ResponseEntity<List<Sensor>> buscarHistorico(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "100") int limite,
            @RequestParam(defaultValue = "dataHora") String ordenarPor,
            @RequestParam(defaultValue = "desc") String direcao) {

        // Se não informar datas, busca últimas 24 horas
        if (inicio == null) {
            inicio = LocalDateTime.now().minusDays(1);
        }
        if (fim == null) {
            fim = LocalDateTime.now();
        }

        Sort.Direction sortDirection = direcao.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(0, limite, Sort.by(sortDirection, ordenarPor));

        List<Sensor> sensores = sensorService.buscarPorPeriodo(inicio, fim, pageable);
        return ResponseEntity.ok(sensores);
    }

    // NOVO: Buscar últimas N medições
    @GetMapping("/ultimas/{quantidade}")
    public ResponseEntity<List<Sensor>> buscarUltimas(@PathVariable int quantidade) {
        Pageable pageable = PageRequest.of(0, quantidade, Sort.by(Sort.Direction.DESC, "dataHora"));
        List<Sensor> sensores = sensorService.buscarUltimas(pageable);
        return ResponseEntity.ok(sensores);
    }

    // NOVO: Dados específicos para gráficos - apenas valores necessários
    @GetMapping("/grafico/temperatura")
    public ResponseEntity<List<Map<String, Object>>> dadosGraficoTemperatura(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "100") int limite) {

        if (inicio == null)
            inicio = LocalDateTime.now().minusDays(1);
        if (fim == null)
            fim = LocalDateTime.now();

        List<Sensor> sensores = sensorService.buscarPorPeriodo(inicio, fim,
                PageRequest.of(0, limite, Sort.by(Sort.Direction.ASC, "dataHora")));

        // Se não encontrar dados no período, busca os últimos dados disponíveis
        if (sensores.isEmpty()) {
            sensores = sensorService.buscarUltimas(
                    PageRequest.of(0, Math.min(limite, 20), Sort.by(Sort.Direction.DESC, "dataHora")));
        }

        List<Map<String, Object>> dados = sensores.stream()
                .map(s -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("dataHora", s.getDataHora());
                    item.put("temperatura", s.getTemperaturaDs18b20());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(dados);
    }

    // NOVO: Dados específicos para gráficos - pressão
    @GetMapping("/grafico/pressao")
    public ResponseEntity<List<Map<String, Object>>> dadosGraficoPressao(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "100") int limite) {

        if (inicio == null)
            inicio = LocalDateTime.now().minusDays(1);
        if (fim == null)
            fim = LocalDateTime.now();

        List<Sensor> sensores = sensorService.buscarPorPeriodo(inicio, fim,
                PageRequest.of(0, limite, Sort.by(Sort.Direction.ASC, "dataHora")));

        // Se não encontrar dados no período, busca os últimos dados disponíveis
        if (sensores.isEmpty()) {
            sensores = sensorService.buscarUltimas(
                    PageRequest.of(0, Math.min(limite, 20), Sort.by(Sort.Direction.DESC, "dataHora")));
        }

        List<Map<String, Object>> dados = sensores.stream()
                .map(s -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("dataHora", s.getDataHora());
                    item.put("pressao", s.getPressao02Hx710b());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(dados);
    }

    // NOVO: Dados específicos para gráficos - vibração
    @GetMapping("/grafico/vibracao")
    public ResponseEntity<List<Map<String, Object>>> dadosGraficoVibracao(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "100") int limite) {

        if (inicio == null)
            inicio = LocalDateTime.now().minusDays(1);
        if (fim == null)
            fim = LocalDateTime.now();

        List<Sensor> sensores = sensorService.buscarPorPeriodo(inicio, fim,
                PageRequest.of(0, limite, Sort.by(Sort.Direction.ASC, "dataHora")));

        // Se não encontrar dados no período, busca os últimos dados disponíveis
        if (sensores.isEmpty()) {
            sensores = sensorService.buscarUltimas(
                    PageRequest.of(0, Math.min(limite, 20), Sort.by(Sort.Direction.DESC, "dataHora")));
        }

        List<Map<String, Object>> dados = sensores.stream()
                .map(s -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("dataHora", s.getDataHora());
                    item.put("vibracaoX", s.getVibracaoVibX());
                    item.put("vibracaoY", s.getVibracaoVibY());
                    item.put("vibracaoZ", s.getVibracaoVibZ());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(dados);
    }

    // NOVO: Dados específicos para gráficos - velocidade
    @GetMapping("/grafico/velocidade")
    public ResponseEntity<List<Map<String, Object>>> dadosGraficoVelocidade(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "100") int limite) {

        if (inicio == null)
            inicio = LocalDateTime.now().minusDays(1);
        if (fim == null)
            fim = LocalDateTime.now();

        List<Sensor> sensores = sensorService.buscarPorPeriodo(inicio, fim,
                PageRequest.of(0, limite, Sort.by(Sort.Direction.ASC, "dataHora")));

        // Se não encontrar dados no período, busca os últimos dados disponíveis
        if (sensores.isEmpty()) {
            sensores = sensorService.buscarUltimas(
                    PageRequest.of(0, Math.min(limite, 20), Sort.by(Sort.Direction.DESC, "dataHora")));
        }

        List<Map<String, Object>> dados = sensores.stream()
                .map(s -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("dataHora", s.getDataHora());
                    item.put("velocidade", s.getVelocidadeMS());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(dados);
    }

    // NOVO: Dados específicos para gráficos - chave fim de curso
    @GetMapping("/grafico/chave-fim-curso")
    public ResponseEntity<List<Map<String, Object>>> dadosGraficoChaveFimCurso(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "100") int limite) {

        if (inicio == null)
            inicio = LocalDateTime.now().minusDays(1);
        if (fim == null)
            fim = LocalDateTime.now();

        List<Sensor> sensores = sensorService.buscarPorPeriodo(inicio, fim,
                PageRequest.of(0, limite, Sort.by(Sort.Direction.ASC, "dataHora")));

        // Se não encontrar dados no período, busca os últimos dados disponíveis
        if (sensores.isEmpty()) {
            sensores = sensorService.buscarUltimas(
                    PageRequest.of(0, Math.min(limite, 20), Sort.by(Sort.Direction.DESC, "dataHora")));
        }

        List<Map<String, Object>> dados = sensores.stream()
                .map(s -> {
                    Map<String, Object> item = new HashMap<>();
                    item.put("dataHora", s.getDataHora());
                    item.put("ativo", s.getChaveFimDeCurso());
                    return item;
                })
                .toList();

        return ResponseEntity.ok(dados);
    }

    // NOVO: Estatísticas resumidas
    @GetMapping("/estatisticas")
    public ResponseEntity<Map<String, Object>> obterEstatisticas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {

        if (inicio == null)
            inicio = LocalDateTime.now().minusDays(1);
        if (fim == null)
            fim = LocalDateTime.now();

        Map<String, Object> estatisticas = sensorService.obterEstatisticas(inicio, fim);
        return ResponseEntity.ok(estatisticas);
    }

    // Endpoint de métricas existente
    @GetMapping("/metrics")
    public ResponseEntity<?> metrics() {
        return ResponseEntity.ok(
                java.util.Map.of(
                        "total", metricsService.getTotalReadings(),
                        "rps", metricsService.getReadingsPerSecond(),
                        "lastTimestampMs", metricsService.getLastTimestampMs()));
    }
}
