-- ============================================================
-- StayEasy — PostgreSQL Schema (Fixed)
-- Run this to RESET and recreate all tables cleanly.
--
-- Usage:
--   psql -U postgres -d stayeasy_db -f schema.sql
-- ============================================================

-- Drop tables in correct order (FK constraints)
DROP TABLE IF EXISTS bookings    CASCADE;
DROP TABLE IF EXISTS pg_listings CASCADE;
DROP TABLE IF EXISTS users       CASCADE;

-- ── users ────────────────────────────────────────────────────
CREATE TABLE users (
    id         BIGSERIAL       PRIMARY KEY,
    name       VARCHAR(100)    NOT NULL,
    email      VARCHAR(150)    NOT NULL UNIQUE,
    password   VARCHAR(255)    NOT NULL,
    role       VARCHAR(10)     NOT NULL DEFAULT 'USER',
    active     BOOLEAN         NOT NULL DEFAULT TRUE,
    phone      VARCHAR(20),
    created_at TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role  ON users(role);

-- ── pg_listings ───────────────────────────────────────────────
CREATE TABLE pg_listings (
    id           BIGSERIAL       PRIMARY KEY,
    title        VARCHAR(200)    NOT NULL,
    city         VARCHAR(100)    NOT NULL,
    area         VARCHAR(100)    NOT NULL,
    address      TEXT            NOT NULL,
    rent         NUMERIC(10,2)   NOT NULL,
    room_type    VARCHAR(10)     NOT NULL,
    facilities   TEXT,
    description  TEXT,
    image_url    VARCHAR(500),
    status       VARCHAR(10)     NOT NULL DEFAULT 'PENDING',
    admin_remark TEXT,
    owner_id     BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at   TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_pg_status ON pg_listings(status);
CREATE INDEX idx_pg_owner  ON pg_listings(owner_id);
CREATE INDEX idx_pg_city   ON pg_listings(city);

-- ── bookings ─────────────────────────────────────────────────
CREATE TABLE bookings (
    id           BIGSERIAL       PRIMARY KEY,
    user_id      BIGINT          NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    pg_id        BIGINT          NOT NULL REFERENCES pg_listings(id) ON DELETE CASCADE,
    booking_date DATE            NOT NULL,
    status       VARCHAR(15)     NOT NULL DEFAULT 'PENDING',
    message      TEXT,
    created_at   TIMESTAMP       NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_booking_user ON bookings(user_id);
CREATE INDEX idx_booking_pg   ON bookings(pg_id);

-- ── Seed: Admin ───────────────────────────────────────────────
-- Password: admin123
INSERT INTO users (name, email, password, role, active)
VALUES (
    'Admin',
    'admin@stayeasy.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lHDW',
    'ADMIN', TRUE
);

-- ── Seed: Demo Owner ─────────────────────────────────────────
-- Password: owner123
INSERT INTO users (name, email, password, role, active, phone)
VALUES (
    'Ramesh Kumar',
    'owner@stayeasy.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lHDW',
    'OWNER', TRUE, '9876543210'
);

-- ── Seed: Demo User ──────────────────────────────────────────
-- Password: user123
INSERT INTO users (name, email, password, role, active)
VALUES (
    'Priya Sharma',
    'user@stayeasy.com',
    '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lHDW',
    'USER', TRUE
);

-- ── Seed: Sample Approved PGs ────────────────────────────────
DO $$
DECLARE owner_id BIGINT;
BEGIN
    SELECT id INTO owner_id FROM users WHERE email = 'owner@stayeasy.com';

    INSERT INTO pg_listings
        (title, city, area, address, rent, room_type, facilities, description, status, owner_id)
    VALUES
    (
        'Green Valley PG for Men',
        'Bangalore', 'Koramangala',
        '5th Block, Koramangala, Bangalore - 560034',
        8500, 'SINGLE', 'WiFi,Food,AC,Laundry,CCTV',
        'Well-maintained PG with homely food. Walking distance to metro.',
        'APPROVED', owner_id
    ),
    (
        'Comfort Stay for Ladies',
        'Pune', 'Kothrud',
        'Near Karve Nagar, Kothrud, Pune - 411038',
        7000, 'DOUBLE', 'WiFi,Food,AC,Hot Water,Power Backup',
        'Safe PG exclusively for working women. All utilities included.',
        'APPROVED', owner_id
    ),
    (
        'Budget PG near IT Park',
        'Hyderabad', 'Gachibowli',
        'Near Cyber Towers, Gachibowli, Hyderabad - 500032',
        5500, 'TRIPLE', 'WiFi,Food,Parking,CCTV',
        'Affordable PG perfect for IT professionals and students.',
        'APPROVED', owner_id
    ),
    (
        'Royal Residency PG',
        'Mumbai', 'Andheri West',
        'Lokhandwala Complex, Andheri West, Mumbai - 400053',
        12000, 'SINGLE', 'WiFi,AC,Gym,Parking,CCTV,Hot Water',
        'Premium PG with gym and 24/7 security. Near Western Line station.',
        'APPROVED', owner_id
    ),
    (
        'Sunrise PG Hostel',
        'Chennai', 'Anna Nagar',
        '2nd Avenue, Anna Nagar, Chennai - 600040',
        6500, 'DOUBLE', 'WiFi,Food,Laundry,Power Backup',
        'Comfortable PG with home-cooked meals and great connectivity.',
        'APPROVED', owner_id
    );
END $$;

-- ── Verify ───────────────────────────────────────────────────
SELECT 'Users: '     || COUNT(*) FROM users;
SELECT 'PG Listings: '|| COUNT(*) FROM pg_listings;

-- Test the search query manually:
-- SELECT * FROM pg_listings
-- WHERE status = 'APPROVED'
-- AND (city ILIKE '%bangalore%');