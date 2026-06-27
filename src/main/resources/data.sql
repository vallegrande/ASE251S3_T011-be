USE master;

IF EXISTS (SELECT name FROM sys.databases WHERE name = 'Agrimarket')
    DROP DATABASE Agrimarket;

CREATE DATABASE Agrimarket;

USE Agrimarket;

-- ========================================================
-- TABLAS MAESTRAS
-- ========================================================

CREATE TABLE ubigeo (
    ubigeo_id INT IDENTITY(1,1) PRIMARY KEY,
    department VARCHAR(50) NOT NULL,
    province VARCHAR(50) NOT NULL,
    district VARCHAR(50) NOT NULL,
    full_name AS (department + ' - ' + province + ' - ' + district) PERSISTED,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

CREATE TABLE role (
    role_id INT IDENTITY(1,1) PRIMARY KEY,
    role_name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(250) NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

CREATE TABLE store (
    store_id INT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(200) NOT NULL,
    ubigeo_id INT NULL,
    phone VARCHAR(20) NOT NULL,
    schedule VARCHAR(100) NOT NULL,
    latitude FLOAT NULL,
    longitude FLOAT NULL,
    location GEOGRAPHY NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_store_ubigeo FOREIGN KEY (ubigeo_id) REFERENCES ubigeo(ubigeo_id)
);

CREATE TABLE brand (
    brand_id INT IDENTITY(1,1) PRIMARY KEY,
    brand_name VARCHAR(100) NOT NULL UNIQUE,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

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

CREATE TABLE supplier (
    supplier_id INT IDENTITY(1,1) PRIMARY KEY,
    supplier_code VARCHAR(20) NOT NULL UNIQUE,
    business_name VARCHAR(100) NOT NULL,
    doc_type VARCHAR(20) NOT NULL,
    doc_number VARCHAR(20) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    address VARCHAR(200) NOT NULL,
    ubigeo_id INT NULL,
    contact_person VARCHAR(100) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_supplier_ubigeo FOREIGN KEY (ubigeo_id) REFERENCES ubigeo(ubigeo_id)
);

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
    metadata NVARCHAR(MAX) NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_product_category FOREIGN KEY (category_id) REFERENCES category(category_id),
    CONSTRAINT FK_product_brand FOREIGN KEY (brand_id) REFERENCES brand(brand_id),
    CONSTRAINT CHK_product_metadata_isjson CHECK (metadata IS NULL OR ISJSON(metadata)=1)
);

CREATE TABLE [user] (
    user_id INT IDENTITY(1,1) PRIMARY KEY,
    user_code VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(25) NOT NULL,
    last_name VARCHAR(25) NOT NULL,
    doc_type VARCHAR(20) NOT NULL,
    doc_number VARCHAR(20) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(200) NOT NULL,
    ubigeo_id INT NULL,
    password VARCHAR(255) NOT NULL,
    role_id INT NOT NULL,
    store_id INT NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_user_role FOREIGN KEY (role_id) REFERENCES role(role_id),
    CONSTRAINT FK_user_store FOREIGN KEY (store_id) REFERENCES store(store_id),
    CONSTRAINT FK_user_ubigeo FOREIGN KEY (ubigeo_id) REFERENCES ubigeo(ubigeo_id)
);

CREATE TABLE customer (
    customer_id INT IDENTITY(1,1) PRIMARY KEY,
    customer_code VARCHAR(20) NOT NULL UNIQUE,
    doc_type VARCHAR(20) NOT NULL,
    doc_number VARCHAR(20) NOT NULL UNIQUE,
    first_name VARCHAR(25) NOT NULL,
    last_name VARCHAR(25) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    phone VARCHAR(20) NOT NULL,
    address VARCHAR(200) NOT NULL,
    ubigeo_id INT NULL,
    password VARCHAR(255) NULL,
    total_visits INT NOT NULL DEFAULT 0,
    last_purchase_date DATE NULL,
    customer_since DATE NOT NULL DEFAULT CONVERT(DATE, GETDATE()),
    notes VARCHAR(500) NULL,
    is_active BIT NOT NULL DEFAULT 1,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    deleted_at DATETIME2 NULL,
    restored_at DATETIME2 NULL,
    CONSTRAINT FK_customer_ubigeo FOREIGN KEY (ubigeo_id) REFERENCES ubigeo(ubigeo_id)
);

-- ========================================================
-- TABLAS TRANSACCIONALES
-- ========================================================

CREATE TABLE inventory (
    inventory_id INT IDENTITY(1,1) PRIMARY KEY,
    current_stock INT NOT NULL DEFAULT 0,
    minimum_stock INT NOT NULL DEFAULT 0,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    store_id INT NOT NULL,
    product_id INT NOT NULL,
    CONSTRAINT FK_inventory_store FOREIGN KEY (store_id) REFERENCES store(store_id),
    CONSTRAINT FK_inventory_product FOREIGN KEY (product_id) REFERENCES product(product_id)
);

CREATE TABLE cart (
    cart_id INT IDENTITY(1,1) PRIMARY KEY,
    session_token VARCHAR(255) NULL,
    total_amount DECIMAL(19,2) NOT NULL DEFAULT 0,
    customer_id INT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    updated_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_cart_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
);

CREATE TABLE cart_item (
    cart_item_id INT IDENTITY(1,1) PRIMARY KEY,
    cart_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(19,2) NOT NULL,
    added_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    CONSTRAINT FK_cartitem_cart FOREIGN KEY (cart_id) REFERENCES cart(cart_id) ON DELETE CASCADE,
    CONSTRAINT FK_cartitem_product FOREIGN KEY (product_id) REFERENCES product(product_id)
);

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
    CONSTRAINT FK_order_delivery_person FOREIGN KEY (delivery_person_id) REFERENCES [user](user_id),
    CONSTRAINT CHK_order_status CHECK (status IN ('pendiente', 'pagado', 'enviado', 'entregado', 'cancelado')),
    CONSTRAINT CHK_order_delivery_type CHECK (delivery_type IN ('delivery', 'recogida'))
);

CREATE TABLE order_detail (
    order_detail_id INT IDENTITY(1,1) PRIMARY KEY,
    quantity INT NOT NULL,
    unit_price DECIMAL(19,2) NOT NULL,
    product_id INT NOT NULL,
    order_id INT NOT NULL,
    CONSTRAINT FK_od_product FOREIGN KEY (product_id) REFERENCES product(product_id),
    CONSTRAINT FK_od_order FOREIGN KEY (order_id) REFERENCES [order](order_id),
    CONSTRAINT CHK_quantity_positive CHECK (quantity > 0)
);

CREATE TABLE payment (
    payment_id INT IDENTITY(1,1) PRIMARY KEY,
    amount DECIMAL(19,2) NOT NULL,
    payment_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    method VARCHAR(50) NOT NULL,
    installment_quantity INT NOT NULL DEFAULT 1,
    payment_status VARCHAR(20) NOT NULL DEFAULT 'pagado',
    order_id INT NOT NULL UNIQUE,
    CONSTRAINT FK_payment_order FOREIGN KEY (order_id) REFERENCES [order](order_id),
    CONSTRAINT CHK_payment_status CHECK (payment_status IN ('pagado', 'parcial', 'pendiente')),
    CONSTRAINT CHK_installment_quantity CHECK (installment_quantity >= 1)
);

CREATE TABLE installment (
    installment_id INT IDENTITY(1,1) PRIMARY KEY,
    installment_number INT NOT NULL,
    installment_amount DECIMAL(19,2) NOT NULL,
    due_date DATE NOT NULL,
    payment_date DATE NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'pendiente',
    payment_id INT NOT NULL,
    CONSTRAINT FK_installment_payment FOREIGN KEY (payment_id) REFERENCES payment(payment_id),
    CONSTRAINT CHK_installment_status CHECK (status IN ('pendiente', 'pagada', 'vencida'))
);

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

CREATE TABLE purchase_order_detail (
    purchase_order_detail_id INT IDENTITY(1,1) PRIMARY KEY,
    quantity INT NOT NULL,
    purchase_price DECIMAL(19,2) NOT NULL,
    product_id INT NOT NULL,
    purchase_order_id INT NOT NULL,
    CONSTRAINT FK_pod_product FOREIGN KEY (product_id) REFERENCES product(product_id),
    CONSTRAINT FK_pod_po FOREIGN KEY (purchase_order_id) REFERENCES purchase_order(purchase_order_id)
);

CREATE TABLE advisory (
    advisory_id INT IDENTITY(1,1) PRIMARY KEY,
    advisory_date DATETIME2 NOT NULL DEFAULT GETDATE(),
    topic VARCHAR(255) NOT NULL,
    notes TEXT NULL,
    type VARCHAR(50) NOT NULL,
    customer_id INT NOT NULL,
    technician_id INT NOT NULL,
    CONSTRAINT FK_advisory_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT FK_advisory_technician FOREIGN KEY (technician_id) REFERENCES [user](user_id),
    CONSTRAINT CHK_advisory_type CHECK (type IN ('presencial', 'virtual', 'telefonica'))
);

-- ========================================================
-- INDICES
-- ========================================================

CREATE INDEX IX_product_category ON product(category_id);
CREATE INDEX IX_product_brand ON product(brand_id);
CREATE INDEX IX_order_customer ON [order](customer_id);
CREATE INDEX IX_order_store ON [order](store_id);
CREATE INDEX IX_inventory_product ON inventory(product_id);
CREATE INDEX IX_inventory_store ON inventory(store_id);
CREATE INDEX IX_cart_customer_id ON cart(customer_id);
CREATE INDEX IX_cart_session_token ON cart(session_token);

-- ========================================================
-- INSERCIONES
-- ========================================================

INSERT INTO ubigeo (department, province, district) VALUES
('Lima', 'Lima', 'Lima'),
('Lima', 'Lima', 'San Isidro'),
('Lima', 'Lima', 'Miraflores'),
('Lima', 'Cañete', 'San Vicente de Cañete'),
('Lima', 'Cañete', 'Imperial'),
('Lima', 'Cañete', 'Nuevo Imperial'),
('Lima', 'Cañete', 'Quilmaná'),
('Lima', 'Cañete', 'San Luis'),
('Lima', 'Cañete', 'Lunahuaná');

INSERT INTO role (role_name, description) VALUES
('ADMIN', 'Administrador del sistema - control total'),
('VENDEDOR', 'Empleado de tienda que atiende pedidos'),
('DELIVERY', 'Personal de reparto a domicilio'),
('ASESOR', 'Ingeniero o técnico que brinda asesorías agrícolas');

INSERT INTO brand (brand_name) VALUES
('Bayer'), ('Syngenta'), ('Farmgro'), ('TQC'), ('Serfi'), ('Adama'),
('Silvestre'), ('PSW'), ('GDM Vidas'), ('Molinos'), ('Certifex'), ('Hortisgreen');

INSERT INTO category (category_name, parent_category_id, description, level, code, order_display, is_active) VALUES
('Protección de Cultivos', NULL, 'Productos para control de plagas y enfermedades', 0, 'PROT', 1, 1),
('Nutrición Vegetal', NULL, 'Fertilizantes y bioestimulantes para cultivos', 0, 'NUTR', 2, 1),
('Fungicidas', 1, 'Control de hongos en cultivos', 1, 'FUNG', 1, 1),
('Insecticidas', 1, 'Control de insectos y plagas', 1, 'INSE', 2, 1),
('Fertilizantes', 2, 'Abonos y fertilizantes para el suelo', 1, 'FERT', 1, 1),
('Bioestimulantes', 2, 'Estimulantes del crecimiento vegetal', 1, 'BIO', 2, 1);

INSERT INTO store (name, address, ubigeo_id, phone, schedule, latitude, longitude, location) VALUES
('Agrimarket Centro', 'Av. San Vicente N° 123', 4, '01-2345678', 'Lun-Sáb 8am-6pm', -13.0750, -76.3830, geography::Point(-13.0750, -76.3830, 4326)),
('Agrimarket Sur', 'Carretera Panamericana Sur Km 145', 4, '01-8765432', 'Lun-Dom 8am-8pm', -13.0900, -76.3900, geography::Point(-13.0900, -76.3900, 4326));

INSERT INTO supplier (supplier_code, business_name, doc_type, doc_number, phone, email, address, ubigeo_id, contact_person, is_active) VALUES
('PROV-001', 'Corporación Molinos del Perú S.A.', 'RUC', '20554433221', '01-7112233', 'contacto@molinos.com.pe', 'Av. Industrial 450, Lima', 1, 'Ing. Manuel Torres', 1);

INSERT INTO product (name, active_ingredient, presentation, base_price, description, sku, category_id, brand_id, is_active) VALUES
('Abafin 1.8 EC', 'Abamectina', '1 Litro', 65.00, 'Insecticida acaricida de acción traslaminar', 'ABF-001', (SELECT category_id FROM category WHERE category_name = 'Insecticidas'), (SELECT brand_id FROM brand WHERE brand_name = 'Bayer'), 1),
('Amistar Xtra', 'Azoxistrobina + Ciproconazol', '1 Litro', 250.00, 'Fungicida sistémico de amplio espectro', 'AMX-001', (SELECT category_id FROM category WHERE category_name = 'Fungicidas'), (SELECT brand_id FROM brand WHERE brand_name = 'Syngenta'), 1),
('Confidor 350 SC', 'Imidacloprid', '1 Litro', 120.00, 'Insecticida sistémico para control de plagas', 'CNF-001', (SELECT category_id FROM category WHERE category_name = 'Insecticidas'), (SELECT brand_id FROM brand WHERE brand_name = 'Bayer'), 1),
('Urea Agrícola', 'Nitrógeno', '50 Kg', 110.00, 'Fertilizante nitrogenado', 'URE-001', (SELECT category_id FROM category WHERE category_name = 'Fertilizantes'), (SELECT brand_id FROM brand WHERE brand_name = 'Molinos'), 1);

INSERT INTO [user] (user_code, first_name, last_name, doc_type, doc_number, email, phone, address, ubigeo_id, password, role_id, store_id, is_active) VALUES
('USR-001', 'Carlos', 'Admin', 'DNI', '12345678', 'admin@agrimarket.com', '999111222', 'Oficina Central Cañete', 4, 'admin123', (SELECT role_id FROM role WHERE role_name = 'ADMIN'), 1, 1),
('USR-002', 'Ana', 'Ventas', 'DNI', '23456789', 'ana.ventas@agrimarket.com', '999111223', 'Jr. Bolognesi 234', 4, 'vendedor123', (SELECT role_id FROM role WHERE role_name = 'VENDEDOR'), 1, 1);

INSERT INTO customer (customer_code, doc_type, doc_number, first_name, last_name, email, phone, address, ubigeo_id, is_active) VALUES
('CLT-001', 'DNI', '12345670', 'Juan', 'Perez', 'juan1@agricultor.com', '987654321', 'Fundo San Juan', 4, 1),
('CLT-002', 'DNI', '87654321', 'Maria', 'Rojas', 'maria1@agricultor.com', '987654322', 'Fundo Santa Maria', 5, 1),
('CLT-003', 'DNI', '11223344', 'Carlos', 'Lopez', 'carlos1@agricultor.com', '987654323', 'Fundo Los Pinos', 6, 1);

INSERT INTO inventory (product_id, store_id, current_stock, minimum_stock) VALUES
(1, 1, 100, 10),
(2, 1, 45, 8),
(3, 1, 80, 15),
(4, 1, 60, 20);

SELECT 'Base de datos Agrimarket creada exitosamente' AS Mensaje;