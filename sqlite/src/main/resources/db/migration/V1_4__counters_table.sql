-- Creat table for Counter entity
create table counters(
    `key` text not null primary key,
    created_at text not null,
    updated_at text not null,
    value bigint not null
)