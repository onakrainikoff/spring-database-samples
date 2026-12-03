--- Create table for Element entity
create table elements(
    id bigint generated always as identity primary key,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp(),
    version bigint not null default 0,
    element_group bigint not null,
    name varchar(500) not null,
    properties hstore not null default ''::hstore ,
    metadata jsonb not null default '{}'::jsonb,
    tags varchar[] not null default '{}',
    constraint elements_to_element_groups foreign key (element_group) references element_groups(id)
);
create index idx_elements_name on elements (name);

-- Add trigger to `elements` table for auto-updating version and updated_at columns
CREATE TRIGGER trg_elements_version_and_updated_at
BEFORE UPDATE ON elements
FOR EACH ROW
WHEN (OLD.* IS DISTINCT FROM NEW.*)
EXECUTE FUNCTION update_version_and_updated_at_columns();