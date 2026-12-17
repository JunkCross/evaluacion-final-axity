-- =========================================
-- DML - datos iniciales
-- Password de los empleados: emp123
-- =========================================

INSERT INTO employee (employee_number, full_name, birth_date, phone, password, role) VALUES
('EMP001', 'Alan Martinez Lopez', '1998-04-12', '5512345678', '$2a$10$Nz6MqHfyJRFbQSljTZh0NuCvFH4rOazj39E3sqk3kUOtqUPSzpwQi', 'EMPLOYEE'),
('EMP002', 'Maria Fernanda Ruiz', '1995-09-30', '5587654321', '$2a$10$Nz6MqHfyJRFbQSljTZh0NuCvFH4rOazj39E3sqk3kUOtqUPSzpwQi', 'EMPLOYEE');

INSERT INTO category (name, description, daily_rate) VALUES
('Economico', 'Autos compactos, bajo consumo de gasolina', 550.00),
('Sedan', 'Autos medianos para 5 pasajeros, cajuela amplia', 800.00),
('SUV', 'Camionetas para familia o carretera', 1200.00);

INSERT INTO customer (full_name, address, birth_date, phone) VALUES
('Juan Perez Garcia', 'Av. Insurgentes Sur 1234, CDMX', '1990-01-15', '5511112222'),
('Laura Sanchez Torres', 'Calle Reforma 45, Puebla', '1987-06-20', '2223334444'),
('Carlos Hernandez Diaz', 'Blvd. Lopez Mateos 890, Guadalajara', '2000-11-03', '3335556666');

INSERT INTO vehicle (plate, brand, model, vehicle_year, color, seats, transmission, daily_rate, status, condition_notes, category_id) VALUES
('ABC-123-A', 'Nissan', 'March', 2022, 'Blanco', 5, 'MANUAL', 550.00, 'DISPONIBLE', 'Sin detalles', 1),
('ABC-124-A', 'Chevrolet', 'Aveo', 2023, 'Gris', 5, 'AUTOMATICA', 600.00, 'DISPONIBLE', 'Rayon leve en puerta trasera', 1),
('XYZ-456-B', 'Toyota', 'Corolla', 2023, 'Negro', 5, 'AUTOMATICA', 850.00, 'DISPONIBLE', 'Sin detalles', 2),
('XYZ-457-B', 'Honda', 'City', 2021, 'Rojo', 5, 'AUTOMATICA', 800.00, 'MANTENIMIENTO', 'Falla en frenos, en taller', 2),
('SUV-789-C', 'Mazda', 'CX-5', 2024, 'Azul', 5, 'AUTOMATICA', 1300.00, 'RENTADO', 'Sin detalles', 3),
('SUV-790-C', 'Kia', 'Sportage', 2022, 'Blanco', 5, 'AUTOMATICA', 1200.00, 'DISPONIBLE', 'Sin detalles', 3);

-- una renta activa (vehiculo 5 esta RENTADO) y una finalizada
INSERT INTO rental (customer_id, vehicle_id, employee_id, start_date, end_date, return_date, daily_rate, estimated_total, final_total, status, start_notes, return_notes) VALUES
(1, 5, 1, CURRENT_DATE - 2, CURRENT_DATE + 3, NULL, 1300.00, 6500.00, NULL, 'ACTIVA', 'Tanque lleno', NULL),
(2, 3, 2, CURRENT_DATE - 10, CURRENT_DATE - 7, CURRENT_DATE - 7, 850.00, 2550.00, 2550.00, 'FINALIZADA', 'Sin detalles', 'Entregado sin problemas');
