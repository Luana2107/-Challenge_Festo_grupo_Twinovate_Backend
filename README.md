# Sprint 01 - Advanced Programming & Mobile Dev - 3ECA_FIAP_2025 - Twinovate_Challenge_Festo

# Sprint 02 - Advanced Programming & Mobile Dev - 3ECA_FIAP_2025 - Twinovate_Challenge_Festo

# Sprint 03 - Advanced Programming & Mobile Dev - 3ECA_FIAP_2025 - Twinovate_Challenge_Festo

# Sprint 04 - Advanced Programming & Mobile Dev - 3ECA_FIAP_2025 - Twinovate_Challenge_Festo

Luana Alves de Santana RM: 98546  

Kauhe Serpa Do Val RM: 552027  

Gabriella Francisco de Lauro RM: 99280  

Luis Felipe Machareth Bannwart RM: 99879  

Caio Yudi Ozaki Godinho RM: 552505

---

---

## Como este backend funciona

Visão geral curta:
- Aplicação Spring Boot que recebe leituras JSON (via porta serial ou HTTP), persiste em MySQL e publica leituras em tempo real por WebSocket (STOMP/SockJS).

Componentes principais:
- SerialReaderService: abre a porta serial, lê linhas JSON e envia para processamento/ingestão.
- SensorIngestionService / ReadingServiceImpl: valida os dados, converte para entidades (`Sensor`, `Reading`) e salva com `ReadingRepository`/`SensorRepository`.
- WebSocket (configurado em `/ws`): publica cada leitura válida no tópico `/topic/sensores` para clientes conectados (frontend). Usa STOMP + SockJS para compatibilidade.
- API REST: endpoints para histórico e métricas (`/sensores/recentes`, `/sensores/metrics`) e endpoint alternativo de ingest (`POST /api/readings/ingest`) para enviar leituras por HTTP.
- Segurança: autenticação JWT para endpoints protegidos (`/auth/login` retorna token JWT). Filtros de segurança estão em `security/`.

Formato de dados esperado:
- Cada leitura é um objeto JSON com campos como `pressao02_hx710b`, `temperatura_ds18b20`, `chave_fim_de_curso`, `vibracao_vib_x`, `vibracao_vib_y`, `vibracao_vib_z`, `velocidade_m_s`.
- Exemplo:
```
{"pressao02_hx710b":0.123,"temperatura_ds18b20":23.45,"chave_fim_de_curso":1,"vibracao_vib_x":0.03,"vibracao_vib_y":0.01,"vibracao_vib_z":0.04,"velocidade_m_s":0.210}
```

Comportamento em tempo real:
- Ao receber uma leitura válida, a aplicação salva no banco e imediatamente publica a leitura no tópico `/topic/sensores`.
- Métricas de ingest (total, rps, timestamp da última leitura) são atualizadas pelo `MetricsService`.

Observações de arquitetura:
- Reconexão automática da porta serial com backoff em caso de desconexão.
- Projeto organizado em pacotes: `controller`, `service`, `repository`, `model`, `security`, `config`.

## Como fazer ele funcionar

Passos mínimos para rodar localmente:

1) Pré-requisitos
- Java 17+ instalado
- MySQL 8+ rodando localmente
- (Opcional) Porta serial conectada (Arduino/ESP) ou usar o endpoint de ingest por HTTP

2) Criar banco e usuário (script automático)
- No diretório do projeto execute o script que já vem incluído:

```sh
# macOS / Linux
mysql -u root -p < setup_mysql.sql

# Windows (PowerShell)
mysql -u root -p < setup_mysql.sql
```

O script cria o banco `app_challenge_db`, o usuário e a tabela `sensores` com a estrutura correta (sem colunas duplicadas).

3) Configurar `src/main/resources/application.properties`
- Defina as credenciais do banco (`spring.datasource.*`) e a porta serial se for usar hardware:

```
spring.datasource.url=jdbc:mysql://localhost:3306/app_challenge_db?serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true
spring.datasource.username=glauro
spring.datasource.password=Gaby@06850

# Porta serial (exemplo macOS)
serial.port=/dev/cu.usbserial-0001
serial.baud=9600
```

4) Rodar a aplicação

```sh
# macOS / Linux
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Após a inicialização, a API estará em `http://localhost:8080` e o endpoint WebSocket em `ws://localhost:8080/ws`.

5) Testes rápidos
- Endpoint REST exemplo: `GET /sensores/recentes?limit=10`
- Ingestão por HTTP (teste manual):

```sh
curl -X POST http://localhost:8080/api/readings/ingest \
  -H 'Content-Type: application/json' \
  -d '{"pressao02_hx710b":0.1,"temperatura_ds18b20":22.5,"chave_fim_de_curso":1,"vibracao_vib_x":0.01,"vibracao_vib_y":0.02,"vibracao_vib_z":0.03,"velocidade_m_s":0.2}'
```

6) Troubleshooting rápido
- Porta serial não abre: verifique o caminho (`ls /dev/cu.*` no macOS) e feche apps que usem a porta (Arduino IDE). No Linux, adicione seu usuário ao grupo `dialout` se necessário.
- Permissão negada em MySQL: confirme usuário/senha e que o banco `app_challenge_db` existe.
- Leituras JSON inválidas: verifique que cada linha da serial é um objeto JSON completo (começa com `{`).

7) Notas úteis
- Se não tiver hardware, use o endpoint `POST /api/readings/ingest` para simular leituras.
- JWT: para endpoints protegidos use `POST /auth/login` (veja `AuthController`) para obter token.



