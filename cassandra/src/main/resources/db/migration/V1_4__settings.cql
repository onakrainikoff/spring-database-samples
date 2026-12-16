CREATE TABLE IF NOT EXISTS settings (
    id timeuuid PRIMARY KEY,
    updated_at timestamp,
    properties map<text, text>
);