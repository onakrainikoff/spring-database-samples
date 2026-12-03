--- Create table for Counter entity
create table counters(
    id bigint generated always as identity primary key,
    created_at timestamptz not null default clock_timestamp(),
    updated_at timestamptz not null default clock_timestamp(),
    name varchar(500) not null,
    value bigint not null default 0
);
create unique index udx_counters_name on counters (name);

-- Add trigger to `counters` table for auto-setting updated_at column
CREATE TRIGGER trg_counters_updated_at
BEFORE UPDATE ON counters
FOR EACH ROW
WHEN (OLD.* IS DISTINCT FROM NEW.*)
EXECUTE FUNCTION set_updated_at_column();