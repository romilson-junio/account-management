CREATE TABLE account (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    document VARCHAR(14) NOT NULL,
    balance DECIMAL(19,2) NOT NULL,
    created_at DATETIME2 NOT NULL,
    CONSTRAINT uk_account_document UNIQUE (document)
);

CREATE TABLE transactions (
    id BIGINT IDENTITY(1,1) PRIMARY KEY,
    source_account_id BIGINT NOT NULL,
    target_account_id BIGINT NOT NULL,
    amount DECIMAL(19,2) NOT NULL,
    created_at DATETIME2 NOT NULL,
    CONSTRAINT fk_transactions_source_account FOREIGN KEY (source_account_id) REFERENCES account (id),
    CONSTRAINT fk_transactions_target_account FOREIGN KEY (target_account_id) REFERENCES account (id)
);

CREATE INDEX idx_transactions_source_account ON transactions (source_account_id);
CREATE INDEX idx_transactions_target_account ON transactions (target_account_id);
