-- Script de Base de Datos: Arena de Batalla POO

CREATE DATABASE IF NOT EXISTS arena_poo
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'arena_user'@'localhost' IDENTIFIED BY 'ArenaPOO_2026!';

GRANT ALL PRIVILEGES ON arena_poo.* TO 'arena_user'@'localhost';
FLUSH PRIVILEGES;

USE arena_poo;

-- Tabla para JDBC nativo (Almacena las 10 subclases polimórficas)
CREATE TABLE IF NOT EXISTS personajes (
    id VARCHAR(10) PRIMARY KEY,
    nombre VARCHAR(30) NOT NULL,
    tipo_clase VARCHAR(20) NOT NULL,
    vida INT NOT NULL,
    vida_maxima INT NOT NULL,
    fuerza INT NOT NULL,
    poder INT NOT NULL,
    defensa INT NOT NULL,
    arma VARCHAR(40) NOT NULL,
    ruta_imagen VARCHAR(255),
    atributos_extra VARCHAR(255)
);

-- Tabla generada/sincronizada por Hibernate ORM (@Entity HistorialBatalla)
CREATE TABLE IF NOT EXISTS historial_batallas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_ganador VARCHAR(10) NOT NULL,
    nombre_ganador VARCHAR(30) NOT NULL,
    nombre_perdedor VARCHAR(30) NOT NULL,
    turnos_totales INT NOT NULL,
    resumen_combate VARCHAR(500),
    fecha_registro DATETIME(6) NOT NULL
);
