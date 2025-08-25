-- Create Person-derived Client table
CREATE TABLE client (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    gender VARCHAR(255) NOT NULL,
    age INTEGER NOT NULL CHECK (age >= 0),
    identification VARCHAR(255) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(255) NOT NULL,
    password VARCHAR(255) NOT NULL,
    status BOOLEAN NOT NULL
);

-- Create Account table with reference to Client
CREATE TABLE account (
    account_number VARCHAR(255) PRIMARY KEY,
    account_type VARCHAR(255) NOT NULL,
    initial_balance NUMERIC(38,2) NOT NULL CHECK (initial_balance >= 0),
    current_balance NUMERIC(38,2) NOT NULL CHECK (current_balance >= 0),
    status BOOLEAN NOT NULL,
    client_id BIGINT REFERENCES client(id)
);

-- Create Movement table with reference to Account
CREATE TABLE movement (
    id BIGSERIAL PRIMARY KEY,
    date TIMESTAMP NOT NULL,
    type VARCHAR(255) NOT NULL,
    amount NUMERIC(38,2) NOT NULL,
    balance NUMERIC(38,2) NOT NULL,
    account_number VARCHAR(255) REFERENCES account(account_number)
);

-- Sample Data
INSERT INTO client (name, gender, age, identification, address, phone, password, status)
VALUES 
('Jose Lema', 'M', 35, '098254785', 'Otavalo sn y principal', '098254785', '1234', true),
('Marianela Montalvo', 'F', 32, '097548965', 'Amazonas y NNUU', '097548965', '5678', true),
('Juan Osorio', 'M', 28, '098874587', '13 junio y Equinoccial', '098874587', '1245', true);

INSERT INTO account (account_number, account_type, initial_balance, current_balance, status, client_id)
VALUES 
('478758', 'Ahorro', 2000, 2000, true, 1),
('225487', 'Corriente', 100, 100, true, 2),
('495878', 'Ahorro', 0, 0, true, 3),
('496825', 'Ahorro', 540, 540, true, 2);
