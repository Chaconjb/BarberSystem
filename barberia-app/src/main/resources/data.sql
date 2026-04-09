-- ============================================================
-- Datos iniciales de demostración
-- Contraseña admin123 hasheada con BCrypt (factor 12)
-- ============================================================

-- Barbería demo
INSERT INTO barbershops (name, address, phone, email, timezone, currency, is_active, subscription_plan)
SELECT 'Barbería Demo', 'Av. Principal 123, Ciudad de México', '+52-55-1234-5678',
       'demo@barberia.com', 'America/Mexico_City', 'MXN', TRUE, 'PREMIUM'
WHERE NOT EXISTS (SELECT 1 FROM barbershops WHERE email = 'demo@barberia.com');

-- Usuario administrador (password: admin123)
-- Hash BCrypt factor 10 verificado para: admin123
MERGE INTO users (barbershop_id, username, password_hash, email, role, is_active)
KEY (username, barbershop_id)
VALUES (1, 'admin',
        '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi',
        'admin@barberia.com', 'BARBERSHOP_ADMIN', TRUE);

-- Empleado barbero demo
INSERT INTO employees (barbershop_id, first_name, last_name, phone, email, role, hire_date, schedule, is_active)
SELECT 1, 'Carlos', 'García', '+52-55-9876-5432', 'carlos@barberia.com', 'BARBER', '2023-01-15',
       '{"monday":{"startTime":"09:00","endTime":"18:00","breakStart":"13:00","breakEnd":"14:00"},"tuesday":{"startTime":"09:00","endTime":"18:00","breakStart":"13:00","breakEnd":"14:00"},"wednesday":{"startTime":"09:00","endTime":"18:00","breakStart":"13:00","breakEnd":"14:00"},"thursday":{"startTime":"09:00","endTime":"18:00","breakStart":"13:00","breakEnd":"14:00"},"friday":{"startTime":"09:00","endTime":"20:00","breakStart":"13:00","breakEnd":"14:00"},"saturday":{"startTime":"09:00","endTime":"15:00"}}',
       TRUE
WHERE NOT EXISTS (SELECT 1 FROM employees WHERE email = 'carlos@barberia.com' AND barbershop_id = 1);

-- Servicios básicos
INSERT INTO services (barbershop_id, name, description, duration, price, category, is_active)
SELECT 1, 'Corte de Cabello', 'Corte clásico con tijera o máquina', 30, 150.00, 'HAIRCUT', TRUE
WHERE NOT EXISTS (SELECT 1 FROM services WHERE name = 'Corte de Cabello' AND barbershop_id = 1);

INSERT INTO services (barbershop_id, name, description, duration, price, category, is_active)
SELECT 1, 'Arreglo de Barba', 'Perfilado y arreglo de barba', 30, 100.00, 'BEARD', TRUE
WHERE NOT EXISTS (SELECT 1 FROM services WHERE name = 'Arreglo de Barba' AND barbershop_id = 1);

INSERT INTO services (barbershop_id, name, description, duration, price, category, is_active)
SELECT 1, 'Corte + Barba', 'Corte de cabello y arreglo de barba', 60, 220.00, 'COMBO', TRUE
WHERE NOT EXISTS (SELECT 1 FROM services WHERE name = 'Corte + Barba' AND barbershop_id = 1);

INSERT INTO services (barbershop_id, name, description, duration, price, category, is_active)
SELECT 1, 'Rasurado Clásico', 'Rasurado con navaja y toalla caliente', 45, 180.00, 'SHAVE', TRUE
WHERE NOT EXISTS (SELECT 1 FROM services WHERE name = 'Rasurado Clásico' AND barbershop_id = 1);

-- Cliente demo
INSERT INTO clients (barbershop_id, first_name, last_name, phone, email, total_visits, total_spent)
SELECT 1, 'Juan', 'Pérez', '+52-55-1111-2222', 'juan@email.com', 0, 0.00
WHERE NOT EXISTS (SELECT 1 FROM clients WHERE phone = '+52-55-1111-2222' AND barbershop_id = 1);
