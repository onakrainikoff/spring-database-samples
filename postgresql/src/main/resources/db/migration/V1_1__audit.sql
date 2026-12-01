-- Create function for setting actual updated_at column
-- Using:
--  CREATE TRIGGER trg_<table_name>_updated_at
--      BEFORE UPDATE ON <table_name>
--      FOR EACH ROW
--      WHEN (OLD.* IS DISTINCT FROM NEW.*)
--      EXECUTE FUNCTION set_updated_at_column();
CREATE OR REPLACE FUNCTION set_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = clock_timestamp();
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;



-- Create function for incrementing version column
-- Use:
--  CREATE TRIGGER trg_<table_name>_version
--      BEFORE UPDATE ON <table_name>
--      FOR EACH ROW
--      WHEN (OLD.* IS DISTINCT FROM NEW.*)
--      EXECUTE FUNCTION increment_version_column();
CREATE OR REPLACE FUNCTION increment_version_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.version := OLD.version + 1;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Create united function for updating version and updated_at
-- Use:
--  CREATE TRIGGER trg_<table_name>_version_and_updated_at
--      BEFORE UPDATE ON <table_name>
--      FOR EACH ROW
--      WHEN (OLD.* IS DISTINCT FROM NEW.*)
--      EXECUTE FUNCTION update_version_and_updated_at_columns();
CREATE OR REPLACE FUNCTION update_version_and_updated_at_columns()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at := clock_timestamp();
    NEW.version    := OLD.version + 1;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;
