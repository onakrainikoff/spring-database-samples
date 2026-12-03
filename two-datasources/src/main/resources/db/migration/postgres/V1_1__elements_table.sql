--- Create table for Element entity
create table elements(
    id bigint generated always as identity primary key,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp(),
    version bigint not null default 0,
    name varchar(500) not null,
    metadata jsonb not null default '{}'::jsonb
);
create index idx_elements_name on elements (name);