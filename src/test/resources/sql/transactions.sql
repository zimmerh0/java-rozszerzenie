INSERT INTO users (id, email, password) VALUES
(101, 'original@mail.com', 'originalPassword'),
(102, 'doctor@mail.com', '123');

INSERT INTO doctors (id, user_id, first_name, last_name, specialization) VALUES
(201, 102, 'John', 'Smith', 'Cardiologist');

INSERT INTO facilities (id, name, city, postal_code, street, building_number) VALUES
(401, 'Existing clinic', 'Warsaw', '00-001', 'Test Street', '10'),
(402, 'New clinic', 'Warsaw', '00-001', 'Test Street', '11');

INSERT INTO doctor_facilities (doctor_id, facility_id) VALUES (201, 401);
