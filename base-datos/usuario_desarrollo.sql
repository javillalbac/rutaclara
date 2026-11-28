-- Usuario de desarrollo local para la aplicacion (clave de prueba)
CREATE USER IF NOT EXISTS 'rutaclara'@'localhost' IDENTIFIED BY 'rutaclara_dev';
CREATE USER IF NOT EXISTS 'rutaclara'@'127.0.0.1' IDENTIFIED BY 'rutaclara_dev';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON entregas_um.* TO 'rutaclara'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON entregas_um.* TO 'rutaclara'@'127.0.0.1';
