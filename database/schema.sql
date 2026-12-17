-- The tables of the water supply system (SQLite).-- The program creates them by itself (class Database); this file documents them.
CREATE TABLE IF NOT EXISTS users (
    id        TEXT PRIMARY KEY,
    name      TEXT NOT NULL,
    phone     TEXT,
    password  TEXT NOT NULL,      -- SHA-256 hash, never the plain password
    role      TEXT NOT NULL,      -- RESIDENT, ADMIN or WORKER
    trade     TEXT,               -- workers only
    available INTEGER,            -- workers only: 1 = free, 0 = busy
    address   TEXT                -- residents only
);
CREATE TABLE IF NOT EXISTS reports (
    id          INTEGER PRIMARY KEY,
    resident_id TEXT NOT NULL,
    location    TEXT NOT NULL,
    type        TEXT NOT NULL,    -- LEAKAGE, NO_WATER or LOW_PRESSURE
    severity    INTEGER NOT NULL, -- 1 to 5
    households  INTEGER NOT NULL,
    reported_at TEXT NOT NULL,
    status      TEXT NOT NULL,    -- SUBMITTED, ASSIGNED, IN_PROGRESS or RESOLVED
    priority    REAL
);
CREATE TABLE IF NOT EXISTS assignments (
    report_id   INTEGER PRIMARY KEY,
    worker_id   TEXT NOT NULL,
    assigned_at TEXT NOT NULL
);
CREATE TABLE IF NOT EXISTS records (
    report_id INTEGER NOT NULL,
    note      TEXT NOT NULL,
    date      TEXT NOT NULL
);
