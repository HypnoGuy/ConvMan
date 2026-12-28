RENAME TABLE `Convention` TO `conventions`;

ALTER TABLE conventions
    CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

ALTER TABLE conventions
    ADD COLUMN created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    ADD COLUMN updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0,
    ADD CONSTRAINT uq_conventions_code UNIQUE (code),
    ADD CONSTRAINT chk_conventions_code_length CHECK (CHAR_LENGTH(code) = 6),
    ADD CONSTRAINT chk_conventions_date_range CHECK (end_date >= start_date),
    ADD CONSTRAINT chk_conventions_ticket_sale_date_range CHECK (
        tickets_on_sale_date IS NULL
        OR tickets_off_sale_date IS NULL
        OR tickets_off_sale_date >= tickets_on_sale_date
    ),
    ADD INDEX idx_conventions_start_date (start_date);
