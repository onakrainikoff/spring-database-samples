-- Create table for Element entity
create table elements(
    id integer not null primary key autoincrement,
    created_at timestamp not null,
    updated_at timestamp not null,
    version bigint not null,
    element_group integer not null,
    name text not null,
    metadata text not null,
    constraint elements_to_element_groups foreign key (element_group) references element_groups(id)
);
create index idx_elements_name on elements (name);