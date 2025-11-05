package com.fiap.eca.controller;

import com.fazecast.jSerialComm.SerialPort;
import com.fiap.eca.service.SerialReaderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/serial")
public class SerialController {
    
    private static final Logger log = LoggerFactory.getLogger(SerialController.class);
    
    private final SerialReaderService serialReaderService;
    
    @Value("${serial.port:/dev/ttyUSB0}")
    private String serialPortName;
    
    @Value("${serial.baud:9600}")
    private int serialBaud;
    
    public SerialController(SerialReaderService serialReaderService) {
        this.serialReaderService = serialReaderService;
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSerialStatus() {
        Map<String, Object> status = new HashMap<>();
        
        try {
            // Listar todas as portas disponíveis
            SerialPort[] ports = SerialPort.getCommPorts();
            String[] availablePorts = new String[ports.length];
            for (int i = 0; i < ports.length; i++) {
                availablePorts[i] = ports[i].getSystemPortName();
            }
            
            status.put("configuredPort", serialPortName);
            status.put("configuredBaud", serialBaud);
            status.put("availablePorts", availablePorts);
            
            // Testar conexão com a porta configurada
            boolean connectionTest = serialReaderService.testConnection();
            status.put("connectionTest", connectionTest);
            
            status.put("success", true);
            
        } catch (Exception e) {
            status.put("success", false);
            status.put("error", e.getMessage());
            log.error("Erro ao obter status da conexão serial", e);
        }
        
        return ResponseEntity.ok(status);
    }
    
    @GetMapping("/ports")
    public ResponseEntity<Map<String, Object>> getAvailablePorts() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            SerialPort[] ports = SerialPort.getCommPorts();
            Map<String, Object>[] portDetails = new Map[ports.length];
            
            for (int i = 0; i < ports.length; i++) {
                Map<String, Object> portInfo = new HashMap<>();
                portInfo.put("name", ports[i].getSystemPortName());
                portInfo.put("description", ports[i].getPortDescription());
                portInfo.put("location", ports[i].getPortLocation());
                portDetails[i] = portInfo;
            }
            
            response.put("ports", portDetails);
            response.put("success", true);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", e.getMessage());
            log.error("Erro ao listar portas seriais", e);
        }
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/test/{portName}")
    public ResponseEntity<Map<String, Object>> testPort(@PathVariable String portName) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            SerialPort testPort = SerialPort.getCommPort(portName);
            testPort.setBaudRate(serialBaud);
            testPort.setNumDataBits(8);
            testPort.setNumStopBits(SerialPort.ONE_STOP_BIT);
            testPort.setParity(SerialPort.NO_PARITY);
            testPort.setComPortTimeouts(SerialPort.TIMEOUT_READ_SEMI_BLOCKING, 2000, 1000);
            
            boolean success = testPort.openPort();
            if (success) {
                // Testar leitura básica
                Thread.sleep(1000);
                int bytesAvailable = testPort.bytesAvailable();
                testPort.closePort();
                
                response.put("success", true);
                response.put("connected", true);
                response.put("bytesAvailable", bytesAvailable);
                response.put("message", "Conexão bem-sucedida");
                
            } else {
                response.put("success", false);
                response.put("connected", false);
                response.put("message", "Não foi possível abrir a porta");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("connected", false);
            response.put("error", e.getMessage());
            log.error("Erro ao testar porta: " + portName, e);
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/help")
    public ResponseEntity<Map<String, Object>> getHelp() {
        Map<String, Object> help = new HashMap<>();
        
        help.put("macOSPorts", new String[]{
            "/dev/cu.usbserial-*",
            "/dev/cu.usbmodem*",
            "/dev/tty.usbserial-*",
            "/dev/tty.usbmodem*"
        });
        
        help.put("linuxPorts", new String[]{
            "/dev/ttyUSB*",
            "/dev/ttyACM*"
        });
        
        help.put("windowsPorts", new String[]{
            "COM1", "COM2", "COM3", "etc."
        });
        
        help.put("troubleshooting", new String[]{
            "1. Verifique se o ESP8266 está conectado via USB",
            "2. Verifique se os drivers da porta serial estão instalados",
            "3. Certifique-se de que nenhum outro programa está usando a porta",
            "4. No macOS, prefira portas que começam com /dev/cu. em vez de /dev/tty.",
            "5. Verifique se o ESP8266 está enviando dados no formato JSON esperado",
            "6. Teste diferentes valores de baud rate se necessário"
        });
        
        return ResponseEntity.ok(help);
    }
}