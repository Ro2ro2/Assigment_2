CREATE TABLE IF NOT EXISTS allowance_cycle (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    amount REAL NOT NULL,
    start_date TEXT NOT NULL,
    end_date TEXT NOT NULL,
    remaining_balance REAL NOT NULL,
    is_active INTEGER DEFAULT 1
);

CREATE TABLE IF NOT EXISTS daily_limit (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cycle_id INTEGER NOT NULL,
    value REAL NOT NULL,
    FOREIGN KEY (cycle_id) REFERENCES allowance_cycle(id)
);

CREATE TABLE IF NOT EXISTS expense (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cycle_id INTEGER NOT NULL,
    amount REAL NOT NULL,
    category TEXT NOT NULL,
    timestamp TEXT NOT NULL,
    FOREIGN KEY (cycle_id) REFERENCES allowance_cycle(id)
);

CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY,
    name TEXT,
    pin_hash TEXT
);