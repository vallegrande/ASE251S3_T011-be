
IF NOT EXISTS (SELECT name FROM sys.databases WHERE name = 'Agrimarket')
BEGIN
    CREATE DATABASE Agrimarket;
END;
GO

USE Agrimarket;
GO



-- =====================================================
-- TABLAS MAESTRAS (con auditoría)
-- =====================================================

-- 1. PERSON
CREATE TABLE person (
    person_id INT IDENTITY(1,1) PRIMARY KEY,
    document_type VARCHAR(20) NOT NULL,
    document_number VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(25) NOT NULL,
    last_name VARCHAR(25) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(200) NOT NULL,
    registration_date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    is_active BIT NOT NULL DEFAULT 1,
    -- Auditoría
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL
);
GO

-- 2. CUSTOMER (cliente)
CREATE TABLE customer (
    customer_id INT IDENTITY(1,1) PRIMARY KEY,
    customer_code VARCHAR(20) NOT NULL UNIQUE,
    total_visits INT NOT NULL DEFAULT 0,
    last_purchase_date DATE NULL,
    customer_since DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    notes VARCHAR(500) NULL,
    person_id INT NOT NULL UNIQUE,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_customer_person FOREIGN KEY (person_id) REFERENCES person(person_id)
);
GO

-- 3. SUPPLIER (proveedor) - versión mejorada
CREATE TABLE supplier (
    supplier_id INT IDENTITY(1,1) PRIMARY KEY,
    supplier_code VARCHAR(20) NOT NULL UNIQUE,
    business_name VARCHAR(100) NOT NULL,
    doc_type VARCHAR(20) NOT NULL,  -- RUC
    doc_number VARCHAR(20) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    contact_person VARCHAR(100) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL
);
GO

-- 4. BRAND (marca)
CREATE TABLE brand (
    brand_id INT IDENTITY(1,1) PRIMARY KEY,
    brand_name VARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE()
);
GO

-- 5. CATEGORY (autorelación)
CREATE TABLE category (
    category_id INT IDENTITY(1,1) PRIMARY KEY,
    category_name VARCHAR(100) NOT NULL,
    parent_category_id INT NULL,
    description VARCHAR(255) NULL,
    level INT NOT NULL DEFAULT 0,
    is_active BIT NOT NULL DEFAULT 1,
    code VARCHAR(20) NULL,
    order_display INT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_category_parent FOREIGN KEY (parent_category_id) REFERENCES category(category_id)
);
GO

-- 6. PRODUCT
CREATE TABLE product (
    product_id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(200) NOT NULL,
    active_ingredient VARCHAR(200) NULL,
    presentation VARCHAR(100) NULL,
    base_price DECIMAL(19,2) NOT NULL,
    image_url VARCHAR(500) NULL,
    description TEXT NULL,
    is_active BIT NOT NULL DEFAULT 1,
    sku VARCHAR(50) NOT NULL UNIQUE,
    category_id INT NOT NULL,
    brand_id INT NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_product_category FOREIGN KEY (category_id) REFERENCES category(category_id),
    CONSTRAINT FK_product_brand FOREIGN KEY (brand_id) REFERENCES brand(brand_id)
);
GO

-- 7. STORE (tienda)
CREATE TABLE store (
    store_id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    schedule VARCHAR(100) NOT NULL,
    latitude DECIMAL(10,8) NULL,
    longitude DECIMAL(11,8) NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE()
);
GO

-- 8. ROLE (rol)
CREATE TABLE role (
    role_id INT IDENTITY(1,1) PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(250) NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);
GO

-- 9. PERSON_ROLE (relación persona - rol, con tienda opcional para empleados)
CREATE TABLE person_role (
    person_role_id INT IDENTITY(1,1) PRIMARY KEY,
    assignment_date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    person_id INT NOT NULL,
    role_id INT NOT NULL,
    store_id INT NULL,
    CONSTRAINT FK_personrole_person FOREIGN KEY (person_id) REFERENCES person(person_id),
    CONSTRAINT FK_personrole_role FOREIGN KEY (role_id) REFERENCES role(role_id),
    CONSTRAINT FK_personrole_store FOREIGN KEY (store_id) REFERENCES store(store_id)
);
GO

-- =====================================================
-- TABLAS TRANSACCIONALES (sin auditoría completa, solo fechas de creación/actualización simples)
-- =====================================================

-- 10. ORDER (pedido)
CREATE TABLE [order] (
    order_id INT IDENTITY(1,1) PRIMARY KEY,
    order_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    status VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    delivery_type VARCHAR(20) NOT NULL,
    delivery_address VARCHAR(255) NULL,
    delivery_person_id INT NULL,
    delivery_date DATETIME2 NULL,
    total_amount DECIMAL(19,2) NOT NULL,
    store_id INT NOT NULL,
    customer_id INT NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_order_store FOREIGN KEY (store_id) REFERENCES store(store_id),
    CONSTRAINT FK_order_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT FK_order_delivery_person FOREIGN KEY (delivery_person_id) REFERENCES person(person_id)
);
GO

-- 11. ORDER_DETAIL
CREATE TABLE order_detail (
    order_detail_id INT IDENTITY(1,1) PRIMARY KEY,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(19,2) NOT NULL,
    product_id INT NOT NULL,
    order_id INT NOT NULL,
    CONSTRAINT FK_od_product FOREIGN KEY (product_id) REFERENCES product(product_id),
    CONSTRAINT FK_od_order FOREIGN KEY (order_id) REFERENCES [order](order_id)
);
GO

-- 12. PAYMENT
CREATE TABLE payment (
    payment_id INT IDENTITY(1,1) PRIMARY KEY,
    amount DECIMAL(19,2) NOT NULL,
    payment_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    method VARCHAR(50) NOT NULL,
    installment_quantity INT NOT NULL DEFAULT 1,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'pagado',
    order_id INT NOT NULL UNIQUE,
    CONSTRAINT FK_payment_order FOREIGN KEY (order_id) REFERENCES [order](order_id)
);
GO

-- 13. INSTALLMENT (cuota)
CREATE TABLE installment (
    installment_id INT IDENTITY(1,1) PRIMARY KEY,
    installment_number INT NOT NULL,
    installment_amount DECIMAL(19,2) NOT NULL,
    due_date DATE NOT NULL,
    payment_date DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    payment_id INT NOT NULL,
    CONSTRAINT FK_installment_payment FOREIGN KEY (payment_id) REFERENCES payment(payment_id)
);
GO

-- 14. INVENTORY (stock por tienda)
CREATE TABLE inventory (
    inventory_id INT IDENTITY(1,1) PRIMARY KEY,
    current_stock INT NOT NULL DEFAULT 0,
    minimum_stock INT NOT NULL DEFAULT 0,
    last_update DATETIME2 NOT NULL DEFAULT GETDATE(),
    store_id INT NOT NULL,
    product_id INT NOT NULL,
    CONSTRAINT FK_inventory_store FOREIGN KEY (store_id) REFERENCES store(store_id),
    CONSTRAINT FK_inventory_product FOREIGN KEY (product_id) REFERENCES product(product_id)
);
GO

-- 15. PURCHASE_ORDER (orden de compra a proveedor)
CREATE TABLE purchase_order (
    purchase_order_id INT IDENTITY(1,1) PRIMARY KEY,
    issue_date DATE NOT NULL DEFAULT CAST(GETDATE() AS DATE),
    expected_delivery_date DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'emitida',
    total_amount DECIMAL(19,2) NULL,
    store_id INT NOT NULL,
    supplier_id INT NOT NULL,
    CONSTRAINT FK_po_store FOREIGN KEY (store_id) REFERENCES store(store_id),
    CONSTRAINT FK_po_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id)
);
GO

-- 16. PURCHASE_ORDER_DETAIL
CREATE TABLE purchase_order_detail (
    purchase_order_detail_id INT IDENTITY(1,1) PRIMARY KEY,
    quantity INT NOT NULL,
    purchase_price DECIMAL(19,2) NOT NULL,
    product_id INT NOT NULL,
    purchase_order_id INT NOT NULL,
    CONSTRAINT FK_pod_product FOREIGN KEY (product_id) REFERENCES product(product_id),
    CONSTRAINT FK_pod_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_order(purchase_order_id)
);
GO

-- 17. ADVISORY (asesoría técnica)
CREATE TABLE advisory (
    advisory_id INT IDENTITY(1,1) PRIMARY KEY,
    advisory_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    topic VARCHAR(255) NOT NULL,
    notes TEXT NULL,
    type VARCHAR(50) NOT NULL,
    customer_id INT NOT NULL,
    technician_id INT NOT NULL,
    CONSTRAINT FK_advisory_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT FK_advisory_technician FOREIGN KEY (technician_id) REFERENCES person(person_id)
);
GO

-- =====================================================
-- DATOS INICIALES DE PRUEBA (para poder probar los CRUD)
-- =====================================================

-- Roles
INSERT INTO role (role_name, description) VALUES
('admin', 'Administrador del sistema con todos los permisos'),
('cliente', 'Cliente final (agricultor)'),
('vendedor', 'Empleado de tienda que atiende pedidos'),
('tecnico', 'Ingeniero o técnico que brinda asesorías'),
('repartidor', 'Personal de delivery');
GO

-- Marcas
INSERT INTO brand (brand_name) VALUES
('Bayer'), ('Syngenta'), ('Farmgro'), ('TQC'), ('Serfi'), ('Adama'), ('Silvestre'), ('PSW'), ('GDM Vidas'), ('Molinos'), ('Certifex'), ('Hortisgreen');
GO

-- Tiendas (3 sucursales en San Vicente de Cañete)
INSERT INTO store (name, address, phone, schedule, latitude, longitude) VALUES
('Agrimarket Centro', 'Av. San Vicente N° 123, Cañete', '01-2345678', 'Lun-Sáb 8am-6pm', -13.075, -76.383),
('Agrimarket Sur', 'Carretera Panamericana Sur Km 145, Cañete', '01-8765432', 'Lun-Dom 8am-8pm', -13.090, -76.390),
('Agrimarket Norte', 'Jr. Los Agricultores 456, Cañete', '01-4567890', 'Lun-Sáb 9am-5pm', -13.060, -76.378);
GO

-- Categorías (ejemplo)
INSERT INTO category (category_name, parent_category_id, description, level, code, order_display, is_active) VALUES
('Protección de Cultivos', NULL, 'Productos para control de plagas y enfermedades', 0, 'PROT', 1, 1),
('Nutrición Vegetal', NULL, 'Fertilizantes y bioestimulantes', 0, 'NUTR', 2, 1),
('Fungicidas', 1, 'Control de hongos', 1, 'FUNG', 1, 1),
('Insecticidas', 1, 'Control de insectos', 1, 'INSE', 2, 1),
('Fertilizantes', 2, 'Abonos y fertilizantes', 1, 'FERT', 1, 1);
GO

-- Proveedor de ejemplo (Supplier)
INSERT INTO supplier (supplier_code, business_name, doc_type, doc_number, phone, email, contact_person, is_active) VALUES
('SUP-001', 'Agroquímicos del Sur S.A.C.', 'RUC', '20601234567', '014567890', 'ventas@agrodelsur.com', 'Juan Perez', 1),
('SUP-002', 'Bayer Perú S.A.', 'RUC', '20500123456', '015556667', 'peru@bayer.com', 'Maria Lopez', 1);
GO

-- Persona de prueba (admin)
INSERT INTO person (document_type, document_number, first_name, last_name, email, phone, address, registration_date, is_active) VALUES
('DNI', '12345678', 'Admin', 'Principal', 'admin@agrimarket.com', '999111222', 'Oficina Central', GETDATE(), 1);
GO

-- Asignar rol admin a esa persona
INSERT INTO person_role (person_id, role_id, store_id) VALUES
(1, (SELECT role_id FROM role WHERE role_name = 'admin'), NULL);
GO

-- Cliente de prueba (persona + customer)
INSERT INTO person (document_type, document_number, first_name, last_name, email, phone, address, registration_date, is_active) VALUES
('DNI', '87654321', 'Maria', 'Rojas', 'maria.rojas@agricultor.com', '987654321', 'Fundo San Isidro, Cañete', GETDATE(), 1);
INSERT INTO customer (customer_code, person_id, total_visits, customer_since, notes) VALUES
('CLT-001', 2, 0, GETDATE(), 'Cliente nuevo, cultiva uvas');
GO

-- Producto de ejemplo
INSERT INTO product (name, active_ingredient, presentation, base_price, sku, category_id, brand_id, is_active) VALUES
('Abafin 1.8 EC', 'Abamectina 1.8%', '1 Litro', 65.00, 'ABF-001', 4, 1, 1),
('Amistar Xtra', 'Azoxistrobina + Ciproconazol', '1 Litro', 250.00, 'AMX-001', 3, 2, 1);
GO

-- Inventario inicial (stock en cada tienda para los productos)
INSERT INTO inventory (current_stock, minimum_stock, store_id, product_id) VALUES
(100, 10, 1, 1),
(50, 5, 2, 1),
(200, 20, 3, 1),
(80, 8, 1, 2),
(30, 5, 2, 2),
(120, 15, 3, 2);
GO

PRINT 'Base de datos Agrimarket creada y poblada con datos de prueba.';
GO