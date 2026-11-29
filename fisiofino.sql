CREATE TABLE Patient (
    id_patient SERIAL PRIMARY KEY,
    given_name VARCHAR(100),
    family_name VARCHAR(100),
    nif VARCHAR(20) UNIQUE,
    birth_date DATE,
    gender VARCHAR(50),
    address VARCHAR(200),
    city VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    telephone VARCHAR(20),
    email VARCHAR(100)
);

CREATE TABLE Disease (
    snomed_code VARCHAR(50) PRIMARY KEY,
    name_disease VARCHAR(200)
);

CREATE TABLE Patient_disease (
    id_diagnosis SERIAL PRIMARY KEY,
    id_patient INT REFERENCES Patient(id_patient),
    snomed_code VARCHAR(50) REFERENCES Disease(snomed_code),
    status VARCHAR(100),
    treatment TEXT
);