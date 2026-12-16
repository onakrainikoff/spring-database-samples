-- Create table for Settings entity
create table settings(
    id bigint auto_increment primary key,
    created_at timestamp(6) not null default current_timestamp(6),
    updated_at timestamp(6) not null default current_timestamp(6) on update current_timestamp(6),
    properties json not null default (json_object())
);