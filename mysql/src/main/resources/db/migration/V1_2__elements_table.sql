-- Create table for Element entity
create table elements(
    id bigint auto_increment primary key,
    created_at timestamp(6) not null default current_timestamp(6),
    updated_at timestamp(6) not null default current_timestamp(6) on update current_timestamp(6),
    version bigint not null default 0,
    element_group bigint not null,
    name varchar(500) not null,
    metadata json not null default (json_object()),
    tags json not null default (json_array()),
    properties json not null default (json_object()),
    constraint elements_to_element_groups foreign key (element_group) references element_groups(id)
);
create index idx_elements_name on elements (name);

-- Add trigger to `elements` table for auto-updating version columns
CREATE TRIGGER trg_elements_version
BEFORE UPDATE ON elements
FOR EACH ROW
BEGIN
    IF NOT (OLD.element_group <=> NEW.element_group AND OLD.name <=> NEW.name AND OLD.metadata <=> NEW.metadata AND OLD.tags <=> NEW.tags) THEN
        SET NEW.version = OLD.version + 1;
    END IF;
END;