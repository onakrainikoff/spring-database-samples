-- Create table for Counter entity
create table counters(
    `key` text not null primary key,
    created_at timestamp not null,
    updated_at timestamp not null,
    value bigint not null
)