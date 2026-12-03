-- Create table for Counter entity
create table counters(
    id bigint auto_increment primary key,
    created_at timestamp(6) not null default current_timestamp(6),
    updated_at timestamp(6) not null default current_timestamp(6) on update current_timestamp(6),
    name varchar(500) not null,
    value bigint not null default 0
);
create unique index udx_counters_name on counters (name);