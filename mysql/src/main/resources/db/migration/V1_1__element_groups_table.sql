-- Create table for ElementGroup entity
create table element_groups(
    id bigint auto_increment primary key,
    created_at timestamp(6) not null default current_timestamp(6),
    updated_at timestamp(6) not null default current_timestamp(6) on update current_timestamp(6),
    version bigint not null default 0,
    type integer not null,
    name varchar(500) not null
);
create unique index udx_element_groups_name on element_groups (name);
create index idx_element_groups_type on element_groups (type);

-- Add trigger to `element_groups` table for auto-updating version column
CREATE TRIGGER trg_element_groups_version
BEFORE UPDATE ON element_groups
FOR EACH ROW
BEGIN
    IF NOT (OLD.type <=> NEW.type AND OLD.name <=> NEW.name) THEN
        SET NEW.version = OLD.version + 1;
    END IF;
END;