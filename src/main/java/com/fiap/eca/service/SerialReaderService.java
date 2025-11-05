package com.fiap.eca.service;

import java.nio.charset.StandardCharsets;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fazecast.jSerialComm.SerialPort;
import com.fiap.eca.dto.SensorReadingDTO;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Service
public class SerialReaderService {
    private static final Logger log = LoggerFactory.getLogger(SerialReaderService.class);

    private final SensorIngestionService ingestionService;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private volatile boolean running = false;
    private Thread readerThread;

    @Value("${serial.port:/dev/ttyUSB0}")
    private String serialPortName;

    @Value("${serial.baud:9600}")
    private int serialBaud;

    @Value("${serial.timeout.read:2000}")
    private int readTimeout;

    @Value("${serial.timeout.write:1000}")
    private int writeTimeout;

    @Value("${serial.reconnect.delay:5000}")
    private long reconnectDelay;

    @Value("${serial.max.attempts:10}")
    private int maxReconnectAttempts;

    public SerialReaderService(SensorIngestionService ingestionService) {
        this.ingestionService = ingestionService;
    }

    @PostConstruct
    public void start() {
        running = true;
        readerThread = new Thread(this::runWithReconnect, "serial-reader");
        readerThread.setDaemon(true);
        readerThread.start();
        log.info("SerialReaderService iniciado para porta: {}", serialPortName);
    }

    @PreDestroy
    public void stop() {
        running = false;
        if (readerThread != null) {
            readerThread.interrupt();
        }
        log.info("SerialReaderService parado");
    }

    private void runWithReconnect() {
        int attempt = 0;
        while (running) {
            try {
                readLoop();
                attempt = 0; // Reset attempt counter on successful connection
                log.info("Conexão serial terminada normalmente");
            } catch (InterruptedException e) {
                log.info("Thread de leitura serial interrompida");
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                attempt++;
                if (attempt > maxReconnectAttempts) {
                    log.error("Máximo de tentativas de reconexão atingido ({}). Parando tentativas.", maxReconnectAttempts);
                    break;
                }
                
                long sleepMs = Math.min(reconnectDelay * attempt, 60000); // Max 60 segundos
                log.error("Erro na leitura serial (tentativa {}): {}. Tentando reconectar em {} ms...", 
                         attempt, e.getMessage(), sleepMs);
                
                if (!running) break;
                
                try { 
                    Thread.sleep(sleepMs); 
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        log.info("Loop de reconexão serial finalizado");
    }

    private void readLoop() throws Exception {
        SerialPort port = null;
        try {
            port = SerialPort.getCommPort(serialPortName);
            
            // Configurações da porta serial
            port.setBaudRate(serialBaud);
            port.setNumDataBits(8);
            port.setNumStopBits(SerialPort.ONE_STOP_BIT);
            port.setParity(SerialPort.NO_PARITY);
            
            // Configurar timeouts
            port.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, readTimeout, writeTimeout);
            
            // Tentar abrir a porta
            if (!port.openPort()) {
                throw new IllegalStateException("Não foi possível abrir a porta serial: " + serialPortName);
            }
            
            log.info("Porta serial aberta: {} @ {} baud (timeout: {}ms)", serialPortName, serialBaud, readTimeout);
            
            // Aguardar estabilização da conexão
            Thread.sleep(1000);
            
            // Limpar buffer inicial
            while (port.bytesAvailable() > 0) {
                port.readBytes(new byte[port.bytesAvailable()], port.bytesAvailable());
            }
            
            StringBuilder lineBuffer = new StringBuilder();
            byte[] buffer = new byte[1024];
            
            while (running && port.isOpen()) {
                int bytesRead = port.readBytes(buffer, buffer.length);
                
                if (bytesRead > 0) {
                    String data = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
                    lineBuffer.append(data);
                    
                    // Processar linhas completas
                    String content = lineBuffer.toString();
                    String[] lines = content.split("\n");
                    
                    // Processar todas as linhas exceto a última (que pode estar incompleta)
                    for (int i = 0; i < lines.length - 1; i++) {
                        processLine(lines[i].trim());
                    }
                    
                    // Manter a última linha no buffer se não terminar com \n
                    if (content.endsWith("\n")) {
                        processLine(lines[lines.length - 1].trim());
                        lineBuffer.setLength(0);
                    } else {
                        lineBuffer.setLength(0);
                        lineBuffer.append(lines[lines.length - 1]);
                    }
                    
                    // Limitar tamanho do buffer para evitar overflow
                    if (lineBuffer.length() > 1000) {
                        log.warn("Buffer muito grande, limpando: {}", lineBuffer.toString());
                        lineBuffer.setLength(0);
                    }
                } else {
                    // Sem dados disponíveis, pequena pausa para evitar uso excessivo de CPU
                    Thread.sleep(10);
                }
            }
            
        } finally {
            if (port != null && port.isOpen()) {
                port.closePort();
                log.info("Porta serial fechada: {}", serialPortName);
            }
        }
    }

    private void processLine(String line) {
        if (line.isEmpty() || !line.startsWith("{")) {
            return;
        }
        
        try {
            SensorReadingDTO dto = objectMapper.readValue(line, SensorReadingDTO.class);
            ingestionService.ingest(dto);
            log.debug("Dados processados com sucesso: {}", line);
        } catch (Exception ex) {
            log.warn("Falha ao processar linha serial: {} | erro: {}", line, ex.getMessage());
        }
    }
    
    // Método para teste manual da conexão
    public boolean testConnection() {
        try {
            SerialPort port = SerialPort.getCommPort(serialPortName);
            if (port.openPort()) {
                port.closePort();
                log.info("Teste de conexão bem-sucedido na porta: {}", serialPortName);
                return true;
            }
        } catch (Exception e) {
            log.error("Falha no teste de conexão: {}", e.getMessage());
        }
        return false;
    }
}
