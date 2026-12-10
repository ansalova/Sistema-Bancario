
CREATE TABLE bank_transactions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transaction_type VARCHAR(20) NOT NULL,
    amount NUMERIC(15,2) NOT NULL,
    description VARCHAR(255),
    transaction_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_transaction_type
        CHECK (
            transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'TRANSFER')
        ),

    CONSTRAINT chk_transaction_amount
        CHECK (amount > 0)
);

CREATE TABLE movements (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    account_id BIGINT NOT NULL,
    transaction_id BIGINT NOT NULL,
    movement_type VARCHAR(10) NOT NULL,
    amount NUMERIC(15,2) NOT NULL,
    movement_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_movement_account
        FOREIGN KEY (account_id)
        REFERENCES accounts(id)
        ON DELETE RESTRICT,

    CONSTRAINT fk_movement_transaction
        FOREIGN KEY (transaction_id)
        REFERENCES bank_transactions(id)
        ON DELETE RESTRICT,

    CONSTRAINT chk_movement_type
        CHECK (movement_type IN ('CREDIT', 'DEBIT')),

    CONSTRAINT chk_movement_amount
        CHECK (amount > 0)
);
