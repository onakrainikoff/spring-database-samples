CREATE TABLE IF NOT EXISTS element_groups (
    id timeuuid,
    updated_at timestamp,
    version bigint,
    name text,
    type text,
    PRIMARY KEY (id)
);