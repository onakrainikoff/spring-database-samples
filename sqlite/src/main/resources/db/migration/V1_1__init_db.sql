-- Enable incremental vacuum to reclaim freed pages without locking the entire DB for long
PRAGMA auto_vacuum = INCREMENTAL;
VACUUM;