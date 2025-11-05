package com.fiap.eca.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SensorReadingDTO {

    // {"pressao02_hx710b":0.123, "temperatura_ds18b20":23.45, ...}
    @JsonProperty("pressao02_hx710b")
    private Double pressao02Hx710b;

    @JsonProperty("temperatura_ds18b20")
    private Double temperaturaDs18b20;

    // vem como 0/1; usamos Integer para converter depois
    @JsonProperty("chave_fim_de_curso")
    private Integer chaveFimDeCurso;

    @JsonProperty("vibracao_vib_x")
    private Double vibracaoVibX;

    @JsonProperty("vibracao_vib_y")
    private Double vibracaoVibY;

    @JsonProperty("vibracao_vib_z")
    private Double vibracaoVibZ;

    @JsonProperty("velocidade_m_s")
    private Double velocidadeMS;

    public Double getPressao02Hx710b() { return pressao02Hx710b; }
    public void setPressao02Hx710b(Double v) { this.pressao02Hx710b = v; }

    public Double getTemperaturaDs18b20() { return temperaturaDs18b20; }
    public void setTemperaturaDs18b20(Double v) { this.temperaturaDs18b20 = v; }

    public Integer getChaveFimDeCurso() { return chaveFimDeCurso; }
    public void setChaveFimDeCurso(Integer v) { this.chaveFimDeCurso = v; }

    public Double getVibracaoVibX() { return vibracaoVibX; }
    public void setVibracaoVibX(Double v) { this.vibracaoVibX = v; }

    public Double getVibracaoVibY() { return vibracaoVibY; }
    public void setVibracaoVibY(Double v) { this.vibracaoVibY = v; }

    public Double getVibracaoVibZ() { return vibracaoVibZ; }
    public void setVibracaoVibZ(Double v) { this.vibracaoVibZ = v; }

    public Double getVelocidadeMS() { return velocidadeMS; }
    public void setVelocidadeMS(Double v) { this.velocidadeMS = v; }
}
