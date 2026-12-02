-- Creat table for KeyValue entity
create table key_values(
    `key` text not null primary key,
    created_at bigint not null,
    updated_at bigint not null,
    expires_at bigint,
    value TEXT not null
) WITHOUT ROWID;
CREATE INDEX idx_key_value_expires_at on key_values (expires_at);