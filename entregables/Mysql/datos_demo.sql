
USE bd_biblioteca;

-- ============================================
-- DATOS DE DEMOSTRACION
-- SISTEMA DE GESTION DE BIBLIOTECA
-- ============================================

-- 1. ROLES
INSERT IGNORE INTO roles (nombre)
VALUES
('ADMINISTRADOR'),
('BIBLIOTECARIO');

-- 2. CATEGORIAS
INSERT IGNORE INTO categorias (nombre, descripcion)
VALUES
('Programación', 'Libros de desarrollo de software'),
('Bases de Datos', 'Libros de SQL y NoSQL'),
('Redes', 'Infraestructura y telecomunicaciones');

-- 3. USUARIO ADMINISTRADOR
-- Password inicial: 123456
-- PasswordMigrationRunner la convierte a BCrypt.

INSERT IGNORE INTO usuarios
(nombre, apellido, email, password, id_rol)
SELECT
'Omar',
'Pérez',
'admin@biblioteca.com',
'123456',
id_rol
FROM roles
WHERE nombre = 'ADMINISTRADOR';

-- 4. LIBROS
INSERT IGNORE INTO libros
(isbn, titulo, autor, ejemplares_disponibles, id_categoria)
SELECT
'978-0134685991',
'Effective Java',
'Joshua Bloch',
5,
id_categoria
FROM categorias
WHERE nombre = 'Programación';

INSERT IGNORE INTO libros
(isbn, titulo, autor, ejemplares_disponibles, id_categoria)
SELECT
'978-0596009205',
'Head First Java',
'Kathy Sierra',
3,
id_categoria
FROM categorias
WHERE nombre = 'Programación';

INSERT IGNORE INTO libros
(isbn, titulo, autor, ejemplares_disponibles, id_categoria)
SELECT
'978-0133970777',
'Fundamentals of Database Systems',
'Ramez Elmasri',
4,
id_categoria
FROM categorias
WHERE nombre = 'Bases de Datos';

-- 5. LECTORES
INSERT IGNORE INTO lectores
(dni, nombre, apellido, email, telefono, estado)
VALUES
('74859632', 'Carlos', 'Mendoza',
 'cmendoza@correo.com', '987123456', 'ACTIVO'),

('71234568', 'Lucía', 'Torres',
 'ltorres@correo.com', '912345678', 'ACTIVO');

-- ============================================
-- VERIFICACION DE DATOS
-- ============================================

SELECT * FROM roles;
SELECT * FROM usuarios;
SELECT * FROM categorias;
SELECT * FROM libros;
SELECT * FROM lectores;
