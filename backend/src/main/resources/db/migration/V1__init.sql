create table Convention (
    id bigint auto_increment primary key,
    code char(6) not null,
    start_date date not null,
    end_date date not null,
    tickets_on_sale_date date null,
    tickets_off_sale_date date null
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_520_ci;

