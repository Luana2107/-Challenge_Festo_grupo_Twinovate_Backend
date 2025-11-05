package com.fiap.eca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonProperty;

@Data
@Entity
@Table(name = "sensores")
public class Sensor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pressao02_hx710b")
    @JsonProperty("pressao02_hx710b")
    private Double pressao02Hx710b;

    @Column(name = "temperatura_ds18b20")
    @JsonProperty("temperatura_ds18b20")
    private Double temperaturaDs18b20;

    @Column(name = "chave_fim_de_curso")
    @JsonProperty("chave_fim_de_curso")
    private Boolean chaveFimDeCurso;

    @Column(name = "vibracao_vib_x")
    @JsonProperty("vibracao_vib_x")
    private Double vibracaoVibX;

    @Column(name = "vibracao_vib_y")
    @JsonProperty("vibracao_vib_y")
    private Double vibracaoVibY;

    @Column(name = "vibracao_vib_z")
    @JsonProperty("vibracao_vib_z")
    private Double vibracaoVibZ;

    @Column(name = "velocidade_m_s")
    @JsonProperty("velocidade_m_s")
    private Double velocidadeMS;

    @Column(name = "data_hora")
    @JsonProperty("data_hora")
    private LocalDateTime dataHora;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public Double getPressao02Hx710b() { return pressao02Hx710b; }
    public void setPressao02Hx710b(Double v) { this.pressao02Hx710b = v; }
    
    public Double getTemperaturaDs18b20() { return temperaturaDs18b20; }
    public void setTemperaturaDs18b20(Double v) { this.temperaturaDs18b20 = v; }
    
    public Boolean getChaveFimDeCurso() { return chaveFimDeCurso; }
    public void setChaveFimDeCurso(Boolean v) { this.chaveFimDeCurso = v; }
    
    public Double getVibracaoVibX() { return vibracaoVibX; }
    public void setVibracaoVibX(Double v) { this.vibracaoVibX = v; }
    
    public Double getVibracaoVibY() { return vibracaoVibY; }
    public void setVibracaoVibY(Double v) { this.vibracaoVibY = v; }
    
    public Double getVibracaoVibZ() { return vibracaoVibZ; }
    public void setVibracaoVibZ(Double v) { this.vibracaoVibZ = v; }
    
    public Double getVelocidadeMS() { return velocidadeMS; }
    public void setVelocidadeMS(Double v) { this.velocidadeMS = v; }
    
    public LocalDateTime getDataHora() { return dataHora; }
    public void setDataHora(LocalDateTime v) { this.dataHora = v; }
}


