-- Script para configurar o banco MySQL para o projeto Challenge Festo Twinovate Backend

-- 1. Criar o banco de dados
CREATE DATABASE IF NOT EXISTS app_challenge_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 2. Criar o usuário (se não existir)
CREATE USER IF NOT EXISTS 'glauro'@'localhost' IDENTIFIED BY 'Gaby@06850';

-- 3. Conceder privilégios no banco correto
GRANT ALL PRIVILEGES ON app_challenge_db.* TO 'glauro'@'localhost';

-- 4. Aplicar as mudanças
FLUSH PRIVILEGES;

-- 5. Verificar se o banco foi criado
SHOW DATABASES;

-- 6. Verificar o usuário
SELECT User, Host FROM mysql.user WHERE User = 'glauro';

-- 7. Usar o banco criado
USE app_challenge_db;

-- 8. Mostrar informações do banco
SELECT DATABASE() as 'Current Database';

-- 9. Criar tabela sensores com estrutura limpa (sem colunas duplicadas)
DROP TABLE IF EXISTS sensores;

CREATE TABLE sensores (
	id BIGINT AUTO_INCREMENT PRIMARY KEY,
	pressao02_hx710b DOUBLE,
	temperatura_ds18b20 DOUBLE,
	chave_fim_de_curso BIT(1),
	vibracao_vib_x DOUBLE,
	vibracao_vib_y DOUBLE,
	vibracao_vib_z DOUBLE,
	velocidade_m_s DOUBLE,
	data_hora TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 10. Verificar estrutura da tabela criada
DESCRIBE sensores;