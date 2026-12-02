-- Creat table for Counter entity
create table counters(
    `key` text not null primary key,
    created_at bigint not null,
    updated_at bigint not null,
    value bigint not null
)