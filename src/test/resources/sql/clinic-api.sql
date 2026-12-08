INSERT INTO users (id, email, password) VALUES
(101, 'anna@mail.com', '123'),
(102, 'other@mail.com', '123'),
(103, 'doctor@mail.com', '123'),
(104, 'patient@mail.com', '123'),
(105, 'second.doctor@mail.com', '123'),
(106, 'unassigned@mail.com', '123'),
(107, 'removable@mail.com', '123');

INSERT INTO doctors (id, user_id, first_name, last_name, specialization) VALUES
(201, 103, 'John', 'Smith', 'Dentist'),
(202, 105, 'James', 'Jones', 'Dentist');

INSERT INTO patients (id, user_id, id_card_no, first_name, last_name, phone_number, birthday) VALUES
(301, 104, 'ABC123', 'Anne', 'Smith', '123456789', '2000-01-02'),
(302, 107, 'DEF456', 'Jane', 'Jones', '123456789', '2000-01-02');

INSERT INTO facilities (id, name, city, postal_code, street, building_number) VALUES
(401, 'Clinic', 'Warsaw', '00-001', 'Test Street', '1'),
(402, 'Second clinic', 'Warsaw', '00-001', 'Test Street', '2');

INSERT INTO doctor_facilities (doctor_id, facility_id) VALUES (201, 401), (202, 401);

INSERT INTO visits (id, doctor_id, facility_id, start_date, end_date, patient_id) VALUES
(501, 201, 401, '2099-01-01 10:00:00', '2099-01-01 10:45:00', NULL),
(502, 201, 401, '2099-01-01 11:00:00', '2099-01-01 11:45:00', 301),
(503, 201, 401, '2000-01-01 10:00:00', '2000-01-01 10:45:00', NULL);
