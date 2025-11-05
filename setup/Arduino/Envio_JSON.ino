#include <Wire.h>
#include <OneWire.h>
#include <DallasTemperature.h>
#include <MPU6050.h>
#include <HX711.h>
#include <time.h>

#define SDA_PIN 4
#define SCL_PIN 5
#define ONE_WIRE_BUS 0
#define SWITCH_PIN 2
#define HX710B_DOUT 12
#define HX710B_SCK 14

OneWire oneWire(ONE_WIRE_BUS);
DallasTemperature sensors(&oneWire);
MPU6050 mpu;
HX711 hx710b;

float pressao_hx710b_bar = 0.0;
float tempC = 0.0, vibX = 0.0, vibY = 0.0, vibZ = 0.0;
int fimCurso = 0;
unsigned long startTime = 0;
unsigned long endTime = 0;
bool medindoVel = false;
float velocidade_m_s = 0.0;
float distancia_m = 0.21;

long offset_hx710b = 838860;
long raw_max_hx710b = 1250000;
float pressao_max_hx710b = 0.4;
float escala_hx710b = pressao_max_hx710b / (raw_max_hx710b - offset_hx710b) * (0.101 / 0.175);

String getDateTime() {
  time_t now = time(nullptr);
  struct tm* p_tm = localtime(&now);
  char buffer[25];
  sprintf(buffer, "%04d-%02d-%02d %02d:%02d:%02d",
          p_tm->tm_year + 1900,
          p_tm->tm_mon + 1,
          p_tm->tm_mday,
          p_tm->tm_hour,
          p_tm->tm_min,
          p_tm->tm_sec);
  return String(buffer);
}

void setup() {
  Serial.begin(9600);
  Wire.begin(SDA_PIN, SCL_PIN);
  mpu.initialize();
  if(!mpu.testConnection()){ 
    Serial.println("Falha MPU6050"); 
  } else {
    Serial.println("MPU6050 conectado.");
  }
  sensors.begin();
  pinMode(SWITCH_PIN, INPUT_PULLUP);
  hx710b.begin(HX710B_DOUT, HX710B_SCK);
  hx710b.set_scale();
  hx710b.tare();
  Serial.println("Setup concluído!");
}

void loop() {
  if(hx710b.is_ready()){
    long raw = hx710b.read();
    pressao_hx710b_bar = (raw - offset_hx710b) * escala_hx710b;
    if(pressao_hx710b_bar < 0) pressao_hx710b_bar = 0;
  }

  sensors.requestTemperatures();
  tempC = sensors.getTempCByIndex(0);

  int16_t ax, ay, az;
  mpu.getAcceleration(&ax,&ay,&az);
  vibX = ax/16384.0; vibY = ay/16384.0; vibZ = az/16384.0;

  int estadoFim = digitalRead(SWITCH_PIN);
  fimCurso = (estadoFim == LOW) ? 1 : 0;

  if(!medindoVel && estadoFim==0){ 
    startTime = millis();
    medindoVel = true;
  }

  if(medindoVel && estadoFim==1){ 
    endTime = millis();
    float tempo_s = (endTime - startTime) / 1000.0;
    if(tempo_s > 0){
      velocidade_m_s = distancia_m / tempo_s;
    } else {
      velocidade_m_s = 0.0;
    }
    medindoVel = false;
  }

  if (!medindoVel && (millis() - endTime) > 5000) { 
      velocidade_m_s = 0.0;
  }

  String timestamp = getDateTime();

  // Log formatado (para debug)
  Serial.printf("[%s] P:%.3fbar T:%.2f°C Vib:(%.2f,%.2f,%.2f) Fim:%d Vel:%.3fm/s\n",
                timestamp.c_str(), pressao_hx710b_bar, tempC, vibX, vibY, vibZ, fimCurso, velocidade_m_s);

  // Envio JSON (para backend)
  Serial.print("{\"pressao02_hx710b\":");
  Serial.print(pressao_hx710b_bar,3);
  Serial.print(",\"temperatura_ds18b20\":");
  Serial.print(tempC,2);
  Serial.print(",\"chave_fim_de_curso\":");
  Serial.print(fimCurso);
  Serial.print(",\"vibracao_vib_x\":");
  Serial.print(vibX,2);
  Serial.print(",\"vibracao_vib_y\":");
  Serial.print(vibY,2);
  Serial.print(",\"vibracao_vib_z\":");
  Serial.print(vibZ,2);
  Serial.print(",\"velocidade_m_s\":");
  Serial.print(velocidade_m_s,3);
  Serial.println("}");
  
  delay(1000);
}

