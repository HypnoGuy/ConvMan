CREATE TABLE conventions (
    id BIGINT NOT NULL AUTO_INCREMENT,
    code VARCHAR(6) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    tickets_on_sale_date DATE NULL,
    tickets_off_sale_date DATE NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    version BIGINT NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uq_conventions_code UNIQUE (code),
    CONSTRAINT chk_conventions_code_format CHECK (REGEXP_LIKE(code, '^[A-Z0-9]{6}$', 'c')),
    CONSTRAINT chk_conventions_date_range CHECK (end_date >= start_date),
    CONSTRAINT chk_conventions_ticket_sale_date_range CHECK (
        (tickets_off_sale_date IS NULL OR tickets_on_sale_date IS NOT NULL)
        AND (tickets_on_sale_date IS NULL OR tickets_on_sale_date <= end_date)
        AND (
            tickets_off_sale_date IS NULL
            OR (
                tickets_off_sale_date >= tickets_on_sale_date
                AND tickets_off_sale_date <= end_date
            )
        )
    ),
    INDEX idx_conventions_start_date (start_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO conventions (code, start_date, end_date, tickets_on_sale_date, tickets_off_sale_date)
VALUES
    ('UKHC27', '2027-11-19', '2027-11-21', '2026-11-16', '2027-11-21'),
    ('UKHC26', '2026-11-13', '2026-11-15', '2025-12-01', '2026-11-15');
