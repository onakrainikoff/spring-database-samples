-- Create table for ElementGroup entity
create table element_groups(
    id integer not null primary key autoincrement,
    created_at timestamp not null,
    updated_at timestamp not null,
    version bigint not null,
    type text not null,
    name text not null
);
create unique index udx_element_groups_name on element_groups (name);
create index idx_element_groups_type on element_groups (type);