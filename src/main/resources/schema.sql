CREATE TABLE accounts (
    id       BIGINT PRIMARY KEY,
    owner_id VARCHAR(64)    NOT NULL,
    name     VARCHAR(128)   NOT NULL,
    balance  DECIMAL(19, 2) NOT NULL
);
