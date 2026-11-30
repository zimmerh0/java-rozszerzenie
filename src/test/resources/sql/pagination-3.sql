INSERT INTO users (id, email, password) VALUES (1, 'user1@mail.com', '123');
INSERT INTO patients (id, user_id, id_card_no, first_name, last_name, phone_number, birthday) VALUES (1, 1, 'ABC1', 'Anne', 'Smith', '123456789', '2000-01-02');
INSERT INTO doctors (id, user_id, first_name, last_name, specialization) VALUES (1, 1, 'John', 'Smith', 'Cardiologist');
INSERT INTO users (id, email, password) VALUES (2, 'user2@mail.com', '123');
INSERT INTO patients (id, user_id, id_card_no, first_name, last_name, phone_number, birthday) VALUES (2, 2, 'ABC2', 'Anne', 'Smith', '123456789', '2000-01-02');
INSERT INTO doctors (id, user_id, first_name, last_name, specialization) VALUES (2, 2, 'John', 'Smith', 'Cardiologist');
INSERT INTO users (id, email, password) VALUES (3, 'user3@mail.com', '123');
INSERT INTO patients (id, user_id, id_card_no, first_name, last_name, phone_number, birthday) VALUES (3, 3, 'ABC3', 'Anne', 'Smith', '123456789', '2000-01-02');
INSERT INTO doctors (id, user_id, first_name, last_name, specialization) VALUES (3, 3, 'John', 'Smith', 'Cardiologist');
