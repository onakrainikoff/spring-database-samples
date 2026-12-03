--- Create table for ElementGroup entity
create table element_groups(
    id bigint generated always as identity primary key,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp(),
    version bigint not null default 0,
    type integer not null,
    name varchar(500) not null
);
create unique index udx_element_groups_name on element_groups (name);
create index idx_element_groups_type on element_groups (type);

-- Add trigger to `element_groups` table for auto-updating version and updated_at columns
CREATE TRIGGER trg_element_groups_version_and_updated_at
BEFORE UPDATE ON element_groups
FOR EACH ROW
WHEN (OLD.* IS DISTINCT FROM NEW.*)
EXECUTE FUNCTION update_version_and_updated_at_columns();