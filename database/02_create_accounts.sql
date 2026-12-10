
CREATE TABLE accounts (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_type VARCHAR(20) NOT NULL,
    account_number VARCHAR(10) NOT NULL UNIQUE,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    balance NUMERIC(15,2) NOT NULL DEFAULT 0,
    gmf_exempt BOOLEAN NOT NULL DEFAULT FALSE,
    customer_id BIGINT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP,

    CONSTRAINT fk_account_customer
        FOREIGN KEY (customer_id)
        REFERENCES customers(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_account_type
        CHECK (account_type IN ('SAVINGS', 'CHECKING')),

    CONSTRAINT chk_account_status
        CHECK (status IN ('ACTIVE', 'INACTIVE', 'CANCELLED')),

    CONSTRAINT chk_account_number
        CHECK (
            (account_type = 'SAVINGS' AND account_number ~ '^53[0-9]{8}$')
            OR
            (account_type = 'CHECKING' AND account_number ~ '^33[0-9]{8}$')
        ),

    CONSTRAINT chk_savings_balance
        CHECK (account_type <> 'SAVINGS' OR balance >= 0)
);
