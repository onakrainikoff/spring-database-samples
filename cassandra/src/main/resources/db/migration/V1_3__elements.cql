CREATE TABLE IF NOT EXISTS elements (
    element_group_id timeuuid,
    id timeuuid,
    updated_at timestamp,
    version bigint,
    name text,
    metadata text,
    properties map<text, text>,
    tags list<text>,
    PRIMARY KEY ((element_group_id), id)
);
CREATE INDEX IF NOT EXISTS idx_elements_updated_at_sai ON elements (updated_at) USING 'sai';