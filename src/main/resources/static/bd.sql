create database AgroConecta;
use AgroConecta;

CREATE DATABASE AgroConecta;
GO

USE AgroConecta;
GO

-- Tabla Cliente
CREATE TABLE Client (
    id_client BIGINT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(80) NOT NULL,
    lastname VARCHAR(80) NOT NULL,
    doc_type VARCHAR(20),
    doc_number VARCHAR(15) UNIQUE,
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15),
    status BIT DEFAULT 1
);

-- Tabla Proveedor
CREATE TABLE Supplier (
    id_supplier BIGINT IDENTITY(1,1) PRIMARY KEY,
    supplier_code VARCHAR(20),
    farm_name VARCHAR(100) NOT NULL,
    doc_type VARCHAR(20),
    doc_number VARCHAR(15),
    phone VARCHAR(15),
    email VARCHAR(150),
    responsable_name VARCHAR(50),
    status BIT DEFAULT 1
);

PRINT 'Base de datos AgroConecta y tablas creadas correctamente.';

select * from Supplier
select * from Client
