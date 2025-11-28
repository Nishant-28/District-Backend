-- Sample Data for District Ticketing System
-- This script populates the database with test data for development

-- ============================================
-- 1. CITIES
-- ============================================
-- Create cities table if not exists (since it's not in V1 migration)
CREATE TABLE IF NOT EXISTS cities (
    id INT PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    is_deleted BOOLEAN DEFAULT FALSE
);

INSERT INTO cities (id, name, is_deleted) VALUES
(1, 'Mumbai', false),
(2, 'Delhi', false),
(3, 'Bangalore', false),
(4, 'Pune', false),
(5, 'Hyderabad', false)
ON CONFLICT (id) DO NOTHING;

-- ============================================
-- 2. VENUES (Theaters/Multiplexes)
-- ============================================
INSERT INTO venues (id, name, city, state, country, pincode) VALUES
-- Mumbai Venues
('a0000001-0000-0000-0000-000000000001', 'PVR Phoenix Mall', 'Mumbai', 'Maharashtra', 'India', 400013),
('a0000001-0000-0000-0000-000000000002', 'INOX Nariman Point', 'Mumbai', 'Maharashtra', 'India', 400021),
('a0000001-0000-0000-0000-000000000003', 'Cinepolis Viviana Mall', 'Mumbai', 'Maharashtra', 'India', 400607),

-- Delhi Venues
('a0000002-0000-0000-0000-000000000001', 'PVR Select City Walk', 'Delhi', 'Delhi', 'India', 110017),
('a0000002-0000-0000-0000-000000000002', 'Cinepolis DLF Place', 'Delhi', 'Delhi', 'India', 110024),

-- Bangalore Venues
('a0000003-0000-0000-0000-000000000001', 'PVR Forum Mall', 'Bangalore', 'Karnataka', 'India', 560076),
('a0000003-0000-0000-0000-000000000002', 'INOX Garuda Mall', 'Bangalore', 'Karnataka', 'India', 560042)
ON CONFLICT (id) DO NOTHING;

-- ============================================
-- 3. AUDITORIUMS (Screens)
-- ============================================
INSERT INTO auditoriums (id, venue_id, name, capacity) VALUES
-- PVR Phoenix Mall Mumbai (3 screens)
('b0000001-0001-0000-0000-000000000001', 'a0000001-0000-0000-0000-000000000001', 'Audi 1', 150),
('b0000001-0001-0000-0000-000000000002', 'a0000001-0000-0000-0000-000000000001', 'Audi 2', 200),
('b0000001-0001-0000-0000-000000000003', 'a0000001-0000-0000-0000-000000000001', 'Audi 3 (IMAX)', 250),

-- INOX Nariman Point Mumbai (2 screens)
('b0000001-0002-0000-0000-000000000001', 'a0000001-0000-0000-0000-000000000002', 'Screen 1', 180),
('b0000001-0002-0000-0000-000000000002', 'a0000001-0000-0000-0000-000000000002', 'Screen 2', 120),

-- Cinepolis Viviana Mall Mumbai (2 screens)
('b0000001-0003-0000-0000-000000000001', 'a0000001-0000-0000-0000-000000000003', 'Theatre 1', 160),
('b0000001-0003-0000-0000-000000000002', 'a0000001-0000-0000-0000-000000000003', 'Theatre 2', 140),

-- PVR Select City Walk Delhi (3 screens)
('b0000002-0001-0000-0000-000000000001', 'a0000002-0000-0000-0000-000000000001', 'Audi 1', 170),
('b0000002-0001-0000-0000-000000000002', 'a0000002-0000-0000-0000-000000000001', 'Audi 2', 190),
('b0000002-0001-0000-0000-000000000003', 'a0000002-0000-0000-0000-000000000001', 'Audi 3', 150),

-- Cinepolis DLF Place Delhi (2 screens)
('b0000002-0002-0000-0000-000000000001', 'a0000002-0000-0000-0000-000000000002', 'Screen 1', 200),
('b0000002-0002-0000-0000-000000000002', 'a0000002-0000-0000-0000-000000000002', 'Screen 2', 130),

-- PVR Forum Mall Bangalore (2 screens)
('b0000003-0001-0000-0000-000000000001', 'a0000003-0000-0000-0000-000000000001', 'Audi 1', 180),
('b0000003-0001-0000-0000-000000000002', 'a0000003-0000-0000-0000-000000000001', 'Audi 2', 160),

-- INOX Garuda Mall Bangalore (2 screens)
('b0000003-0002-0000-0000-000000000001', 'a0000003-0000-0000-0000-000000000002', 'Screen 1', 140),
('b0000003-0002-0000-0000-000000000002', 'a0000003-0000-0000-0000-000000000002', 'Screen 2', 120)
ON CONFLICT (id) DO NOTHING;

-- ============================================
-- 4. SEAT TEMPLATES
-- ============================================
-- Helper function to generate seats for an auditorium
-- Format: Rows A-J, Seats 1-15 per row (150 seats for smaller audis)
-- REGULAR seats: Rows A-F
-- PRIME seats: Rows G-H
-- VIP seats: Rows I-J

-- Audi 1 PVR Phoenix (150 seats: 10 rows x 15 seats)
INSERT INTO seats (id, auditorium_id, row_label, seat_number, seat_type)
SELECT
    gen_random_uuid(),
    'b0000001-0001-0000-0000-000000000001',
    row_label,
    seat_number,
    CASE
        WHEN row_label IN ('A', 'B', 'C', 'D', 'E', 'F') THEN 'REGULAR'
        WHEN row_label IN ('G', 'H') THEN 'PRIME'
        ELSE 'VIP'
    END
FROM (
    SELECT chr(ascii('A') + row) as row_label, seat as seat_number
    FROM generate_series(0, 9) as row
    CROSS JOIN generate_series(1, 15) as seat
) seats;

-- Audi 2 PVR Phoenix (200 seats: 10 rows x 20 seats)
INSERT INTO seats (id, auditorium_id, row_label, seat_number, seat_type)
SELECT
    gen_random_uuid(),
    'b0000001-0001-0000-0000-000000000002',
    row_label,
    seat_number,
    CASE
        WHEN row_label IN ('A', 'B', 'C', 'D', 'E', 'F') THEN 'REGULAR'
        WHEN row_label IN ('G', 'H') THEN 'PRIME'
        ELSE 'VIP'
    END
FROM (
    SELECT chr(ascii('A') + row) as row_label, seat as seat_number
    FROM generate_series(0, 9) as row
    CROSS JOIN generate_series(1, 20) as seat
) seats;

-- Audi 3 IMAX PVR Phoenix (250 seats: 10 rows x 25 seats)
INSERT INTO seats (id, auditorium_id, row_label, seat_number, seat_type)
SELECT
    gen_random_uuid(),
    'b0000001-0001-0000-0000-000000000003',
    row_label,
    seat_number,
    CASE
        WHEN row_label IN ('A', 'B', 'C', 'D', 'E', 'F') THEN 'REGULAR'
        WHEN row_label IN ('G', 'H') THEN 'PRIME'
        ELSE 'VIP'
    END
FROM (
    SELECT chr(ascii('A') + row) as row_label, seat as seat_number
    FROM generate_series(0, 9) as row
    CROSS JOIN generate_series(1, 25) as seat
) seats;

-- INOX Nariman Point Screen 1 (180 seats: 12 rows x 15 seats)
INSERT INTO seats (id, auditorium_id, row_label, seat_number, seat_type)
SELECT
    gen_random_uuid(),
    'b0000001-0002-0000-0000-000000000001',
    row_label,
    seat_number,
    CASE
        WHEN row_label IN ('A', 'B', 'C', 'D', 'E', 'F', 'G', 'H') THEN 'REGULAR'
        WHEN row_label IN ('I', 'J') THEN 'PRIME'
        ELSE 'VIP'
    END
FROM (
    SELECT chr(ascii('A') + row) as row_label, seat as seat_number
    FROM generate_series(0, 11) as row
    CROSS JOIN generate_series(1, 15) as seat
) seats;

-- INOX Nariman Point Screen 2 (120 seats: 10 rows x 12 seats)
INSERT INTO seats (id, auditorium_id, row_label, seat_number, seat_type)
SELECT
    gen_random_uuid(),
    'b0000001-0002-0000-0000-000000000002',
    row_label,
    seat_number,
    CASE
        WHEN row_label IN ('A', 'B', 'C', 'D', 'E', 'F') THEN 'REGULAR'
        WHEN row_label IN ('G', 'H') THEN 'PRIME'
        ELSE 'VIP'
    END
FROM (
    SELECT chr(ascii('A') + row) as row_label, seat as seat_number
    FROM generate_series(0, 9) as row
    CROSS JOIN generate_series(1, 12) as seat
) seats;

-- For remaining auditoriums, we'll use a standard 10x15 layout (150 seats)
-- This keeps the script manageable while providing diversity
INSERT INTO seats (id, auditorium_id, row_label, seat_number, seat_type)
SELECT
    gen_random_uuid(),
    audis.id,
    seat_data.row_label,
    seat_data.seat_number,
    CASE
        WHEN seat_data.row_label IN ('A', 'B', 'C', 'D', 'E', 'F') THEN 'REGULAR'
        WHEN seat_data.row_label IN ('G', 'H') THEN 'PRIME'
        ELSE 'VIP'
    END
FROM (
    SELECT id
    FROM auditoriums
    WHERE id NOT IN (
        'b0000001-0001-0000-0000-000000000001',
        'b0000001-0001-0000-0000-000000000002',
        'b0000001-0001-0000-0000-000000000003',
        'b0000001-0002-0000-0000-000000000001',
        'b0000001-0002-0000-0000-000000000002'
    )
) audis
CROSS JOIN (
    SELECT chr(ascii('A') + row) as row_label, seat as seat_number
    FROM generate_series(0, 9) as row
    CROSS JOIN generate_series(1, 15) as seat
) seat_data;

-- ============================================
-- 5. SHOWS (Movies)
-- ============================================
INSERT INTO shows (id, title, description, duration_minutes, language, genre, release_date, rating, poster_url, trailer_url, is_deleted) VALUES
('c0000000-0000-0000-0000-000000000001',
 'Inception',
 'A thief who steals corporate secrets through the use of dream-sharing technology is given the inverse task of planting an idea into the mind of a C.E.O.',
 148,
 'English',
 'Sci-Fi',
 '2010-07-16',
 'PG-13',
 'https://image.tmdb.org/t/p/w500/inception.jpg',
 'https://youtube.com/watch?v=inception',
 false),

('c0000000-0000-0000-0000-000000000002',
 'The Dark Knight',
 'When the menace known as the Joker wreaks havoc and chaos on the people of Gotham, Batman must accept one of the greatest psychological and physical tests.',
 152,
 'English',
 'Action',
 '2008-07-18',
 'PG-13',
 'https://image.tmdb.org/t/p/w500/darkknight.jpg',
 'https://youtube.com/watch?v=darkknight',
 false),

('c0000000-0000-0000-0000-000000000003',
 'Interstellar',
 'A team of explorers travel through a wormhole in space in an attempt to ensure humanity''s survival.',
 169,
 'English',
 'Sci-Fi',
 '2014-11-07',
 'PG-13',
 'https://image.tmdb.org/t/p/w500/interstellar.jpg',
 'https://youtube.com/watch?v=interstellar',
 false),

('c0000000-0000-0000-0000-000000000004',
 '3 Idiots',
 'Two friends are searching for their long lost companion. They revisit their college days and recall the memories of their friend.',
 170,
 'Hindi',
 'Comedy',
 '2009-12-25',
 'U/A',
 'https://image.tmdb.org/t/p/w500/3idiots.jpg',
 'https://youtube.com/watch?v=3idiots',
 false),

('c0000000-0000-0000-0000-000000000005',
 'Dangal',
 'Former wrestler Mahavir Singh Phogat and his two wrestler daughters struggle towards glory at the Commonwealth Games.',
 161,
 'Hindi',
 'Biography',
 '2016-12-23',
 'U/A',
 'https://image.tmdb.org/t/p/w500/dangal.jpg',
 'https://youtube.com/watch?v=dangal',
 false),

('c0000000-0000-0000-0000-000000000006',
 'KGF Chapter 2',
 'The blood-soaked land of Kolar Gold Fields has a new overlord now - Rocky, whose name strikes fear in the heart of his foes.',
 166,
 'Kannada',
 'Action',
 '2022-04-14',
 'U/A',
 'https://image.tmdb.org/t/p/w500/kgf2.jpg',
 'https://youtube.com/watch?v=kgf2',
 false),

('c0000000-0000-0000-0000-000000000007',
 'Avengers: Endgame',
 'After the devastating events of Infinity War, the Avengers assemble once more to reverse Thanos'' actions and restore balance to the universe.',
 181,
 'English',
 'Action',
 '2019-04-26',
 'PG-13',
 'https://image.tmdb.org/t/p/w500/endgame.jpg',
 'https://youtube.com/watch?v=endgame',
 false),

('c0000000-0000-0000-0000-000000000008',
 'RRR',
 'A fictional story about two legendary revolutionaries and their journey away from home before they started fighting for their country.',
 187,
 'Telugu',
 'Action',
 '2022-03-25',
 'U/A',
 'https://image.tmdb.org/t/p/w500/rrr.jpg',
 'https://youtube.com/watch?v=rrr',
 false)
ON CONFLICT (id) DO NOTHING;

-- ============================================
-- 6. SCREENINGS (Show Times)
-- ============================================
-- Note: Using timestamps for next 7 days with multiple shows per day
-- Format: Multiple time slots - 10:00, 13:30, 17:00, 20:30

-- Inception screenings across multiple venues
INSERT INTO screenings (id, show_id, auditorium_id, starts_at, ends_at, external_show_code, is_deleted, created_at) VALUES
-- Mumbai - PVR Phoenix Audi 1
('d0000001-0001-0001-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'b0000001-0001-0000-0000-000000000001',
 '2025-11-24 10:00:00', '2025-11-24 12:28:00', 'INC-PVR-PHX-A1-1000', false, NOW()),
('d0000001-0001-0001-0000-000000000002', 'c0000000-0000-0000-0000-000000000001', 'b0000001-0001-0000-0000-000000000001',
 '2025-11-24 17:00:00', '2025-11-24 19:28:00', 'INC-PVR-PHX-A1-1700', false, NOW()),
('d0000001-0001-0001-0000-000000000003', 'c0000000-0000-0000-0000-000000000001', 'b0000001-0001-0000-0000-000000000001',
 '2025-11-25 13:30:00', '2025-11-25 15:58:00', 'INC-PVR-PHX-A1-1330', false, NOW()),

-- Mumbai - INOX Nariman Point Screen 1
('d0000001-0002-0001-0000-000000000001', 'c0000000-0000-0000-0000-000000000001', 'b0000001-0002-0000-0000-000000000001',
 '2025-11-24 14:00:00', '2025-11-24 16:28:00', 'INC-INX-NAR-S1-1400', false, NOW()),
('d0000001-0002-0001-0000-000000000002', 'c0000000-0000-0000-0000-000000000001', 'b0000001-0002-0000-0000-000000000001',
 '2025-11-24 20:30:00', '2025-11-24 22:58:00', 'INC-INX-NAR-S1-2030', false, NOW()),

-- The Dark Knight screenings
-- Delhi - PVR Select City Walk
('d0000002-0001-0002-0000-000000000001', 'c0000000-0000-0000-0000-000000000002', 'b0000002-0001-0000-0000-000000000001',
 '2025-11-24 10:30:00', '2025-11-24 13:02:00', 'DK-PVR-SCW-A1-1030', false, NOW()),
('d0000002-0001-0002-0000-000000000002', 'c0000000-0000-0000-0000-000000000002', 'b0000002-0001-0000-0000-000000000001',
 '2025-11-24 18:00:00', '2025-11-24 20:32:00', 'DK-PVR-SCW-A1-1800', false, NOW()),
('d0000002-0001-0002-0000-000000000003', 'c0000000-0000-0000-0000-000000000002', 'b0000002-0001-0000-0000-000000000002',
 '2025-11-25 15:00:00', '2025-11-25 17:32:00', 'DK-PVR-SCW-A2-1500', false, NOW()),

-- Interstellar screenings
-- Mumbai - PVR Phoenix IMAX
('d0000003-0001-0003-0000-000000000001', 'c0000000-0000-0000-0000-000000000003', 'b0000001-0001-0000-0000-000000000003',
 '2025-11-24 11:00:00', '2025-11-24 13:49:00', 'INT-PVR-PHX-IMAX-1100', false, NOW()),
('d0000003-0001-0003-0000-000000000002', 'c0000000-0000-0000-0000-000000000003', 'b0000001-0001-0000-0000-000000000003',
 '2025-11-24 19:00:00', '2025-11-24 21:49:00', 'INT-PVR-PHX-IMAX-1900', false, NOW()),
('d0000003-0001-0003-0000-000000000003', 'c0000000-0000-0000-0000-000000000003', 'b0000001-0001-0000-0000-000000000003',
 '2025-11-25 16:00:00', '2025-11-25 18:49:00', 'INT-PVR-PHX-IMAX-1600', false, NOW()),

-- 3 Idiots screenings
-- Mumbai - Cinepolis Viviana
('d0000004-0003-0004-0000-000000000001', 'c0000000-0000-0000-0000-000000000004', 'b0000001-0003-0000-0000-000000000001',
 '2025-11-24 12:00:00', '2025-11-24 14:50:00', '3ID-CIN-VIV-T1-1200', false, NOW()),
('d0000004-0003-0004-0000-000000000002', 'c0000000-0000-0000-0000-000000000004', 'b0000001-0003-0000-0000-000000000001',
 '2025-11-24 18:30:00', '2025-11-24 21:20:00', '3ID-CIN-VIV-T1-1830', false, NOW()),
('d0000004-0003-0004-0000-000000000003', 'c0000000-0000-0000-0000-000000000004', 'b0000001-0003-0000-0000-000000000002',
 '2025-11-25 14:00:00', '2025-11-25 16:50:00', '3ID-CIN-VIV-T2-1400', false, NOW()),

-- Dangal screenings
-- Delhi - Cinepolis DLF
('d0000005-0002-0005-0000-000000000001', 'c0000000-0000-0000-0000-000000000005', 'b0000002-0002-0000-0000-000000000001',
 '2025-11-24 13:00:00', '2025-11-24 15:41:00', 'DNG-CIN-DLF-S1-1300', false, NOW()),
('d0000005-0002-0005-0000-000000000002', 'c0000000-0000-0000-0000-000000000005', 'b0000002-0002-0000-0000-000000000001',
 '2025-11-24 19:30:00', '2025-11-24 22:11:00', 'DNG-CIN-DLF-S1-1930', false, NOW()),

-- KGF Chapter 2 screenings
-- Bangalore - PVR Forum Mall
('d0000006-0001-0006-0000-000000000001', 'c0000000-0000-0000-0000-000000000006', 'b0000003-0001-0000-0000-000000000001',
 '2025-11-24 11:30:00', '2025-11-24 14:16:00', 'KGF-PVR-FOR-A1-1130', false, NOW()),
('d0000006-0001-0006-0000-000000000002', 'c0000000-0000-0000-0000-000000000006', 'b0000003-0001-0000-0000-000000000001',
 '2025-11-24 17:30:00', '2025-11-24 20:16:00', 'KGF-PVR-FOR-A1-1730', false, NOW()),
('d0000006-0001-0006-0000-000000000003', 'c0000000-0000-0000-0000-000000000006', 'b0000003-0001-0000-0000-000000000002',
 '2025-11-25 15:30:00', '2025-11-25 18:16:00', 'KGF-PVR-FOR-A2-1530', false, NOW()),

-- Avengers Endgame screenings
-- Bangalore - INOX Garuda
('d0000007-0002-0007-0000-000000000001', 'c0000000-0000-0000-0000-000000000007', 'b0000003-0002-0000-0000-000000000001',
 '2025-11-24 10:00:00', '2025-11-24 13:01:00', 'AVG-INX-GAR-S1-1000', false, NOW()),
('d0000007-0002-0007-0000-000000000002', 'c0000000-0000-0000-0000-000000000007', 'b0000003-0002-0000-0000-000000000001',
 '2025-11-24 16:00:00', '2025-11-24 19:01:00', 'AVG-INX-GAR-S1-1600', false, NOW()),
('d0000007-0002-0007-0000-000000000003', 'c0000000-0000-0000-0000-000000000007', 'b0000003-0002-0000-0000-000000000002',
 '2025-11-25 20:00:00', '2025-11-25 23:01:00', 'AVG-INX-GAR-S2-2000', false, NOW()),

-- RRR screenings
-- Multiple venues for this blockbuster
('d0000008-0001-0008-0000-000000000001', 'c0000000-0000-0000-0000-000000000008', 'b0000001-0001-0000-0000-000000000002',
 '2025-11-24 12:30:00', '2025-11-24 15:37:00', 'RRR-PVR-PHX-A2-1230', false, NOW()),
('d0000008-0001-0008-0000-000000000002', 'c0000000-0000-0000-0000-000000000008', 'b0000001-0001-0000-0000-000000000002',
 '2025-11-24 19:00:00', '2025-11-24 22:07:00', 'RRR-PVR-PHX-A2-1900', false, NOW()),
('d0000008-0002-0008-0000-000000000001', 'c0000000-0000-0000-0000-000000000008', 'b0000002-0001-0000-0000-000000000003',
 '2025-11-25 11:00:00', '2025-11-25 14:07:00', 'RRR-PVR-SCW-A3-1100', false, NOW()),
('d0000008-0003-0008-0000-000000000001', 'c0000000-0000-0000-0000-000000000008', 'b0000003-0001-0000-0000-000000000002',
 '2025-11-25 18:00:00', '2025-11-25 21:07:00', 'RRR-PVR-FOR-A2-1800', false, NOW())
ON CONFLICT (id) DO NOTHING;

-- ============================================
-- 7. SEAT INSTANCES
-- ============================================
-- Note: Seat instances are typically created programmatically when a screening is created.
-- However, for testing purposes, we'll create them for the first few screenings.
-- The application's ScreeningService should handle this automatically in production.

-- Generate seat instances for Inception screening at PVR Phoenix Audi 1 (10:00 AM show)
INSERT INTO seat_instances (id, screening_id, seat_id, booking_id, status, price, hold_expires_at, version)
SELECT
    gen_random_uuid(),
    'd0000001-0001-0001-0000-000000000001',
    s.id,
    NULL,
    'AVAILABLE',
    CASE
        WHEN s.seat_type = 'REGULAR' THEN 200.00
        WHEN s.seat_type = 'PRIME' THEN 300.00
        ELSE 450.00
    END,
    NULL,
    0
FROM seats s
WHERE s.auditorium_id = 'b0000001-0001-0000-0000-000000000001';

-- Generate seat instances for Inception screening at PVR Phoenix Audi 1 (5:00 PM show)
INSERT INTO seat_instances (id, screening_id, seat_id, booking_id, status, price, hold_expires_at, version)
SELECT
    gen_random_uuid(),
    'd0000001-0001-0001-0000-000000000002',
    s.id,
    NULL,
    'AVAILABLE',
    CASE
        WHEN s.seat_type = 'REGULAR' THEN 250.00
        WHEN s.seat_type = 'PRIME' THEN 350.00
        ELSE 500.00
    END,
    NULL,
    0
FROM seats s
WHERE s.auditorium_id = 'b0000001-0001-0000-0000-000000000001';

-- Generate seat instances for Interstellar IMAX screening (premium pricing)
INSERT INTO seat_instances (id, screening_id, seat_id, booking_id, status, price, hold_expires_at, version)
SELECT
    gen_random_uuid(),
    'd0000003-0001-0003-0000-000000000001',
    s.id,
    NULL,
    'AVAILABLE',
    CASE
        WHEN s.seat_type = 'REGULAR' THEN 400.00
        WHEN s.seat_type = 'PRIME' THEN 550.00
        ELSE 700.00
    END,
    NULL,
    0
FROM seats s
WHERE s.auditorium_id = 'b0000001-0001-0000-0000-000000000003';

-- Generate seat instances for a few more screenings
-- The Dark Knight at PVR Select City Walk
INSERT INTO seat_instances (id, screening_id, seat_id, booking_id, status, price, hold_expires_at, version)
SELECT
    gen_random_uuid(),
    'd0000002-0001-0002-0000-000000000001',
    s.id,
    NULL,
    'AVAILABLE',
    CASE
        WHEN s.seat_type = 'REGULAR' THEN 220.00
        WHEN s.seat_type = 'PRIME' THEN 320.00
        ELSE 470.00
    END,
    NULL,
    0
FROM seats s
WHERE s.auditorium_id = 'b0000002-0001-0000-0000-000000000001';

-- 3 Idiots at Cinepolis Viviana
INSERT INTO seat_instances (id, screening_id, seat_id, booking_id, status, price, hold_expires_at, version)
SELECT
    gen_random_uuid(),
    'd0000004-0003-0004-0000-000000000001',
    s.id,
    NULL,
    'AVAILABLE',
    CASE
        WHEN s.seat_type = 'REGULAR' THEN 180.00
        WHEN s.seat_type = 'PRIME' THEN 280.00
        ELSE 400.00
    END,
    NULL,
    0
FROM seats s
WHERE s.auditorium_id = 'b0000001-0003-0000-0000-000000000001';

-- KGF Chapter 2 at PVR Forum Mall Bangalore
INSERT INTO seat_instances (id, screening_id, seat_id, booking_id, status, price, hold_expires_at, version)
SELECT
    gen_random_uuid(),
    'd0000006-0001-0006-0000-000000000001',
    s.id,
    NULL,
    'AVAILABLE',
    CASE
        WHEN s.seat_type = 'REGULAR' THEN 230.00
        WHEN s.seat_type = 'PRIME' THEN 330.00
        ELSE 480.00
    END,
    NULL,
    0
FROM seats s
WHERE s.auditorium_id = 'b0000003-0001-0000-0000-000000000001';

-- ============================================
-- DATA SUMMARY
-- ============================================
-- Cities: 5 (Mumbai, Delhi, Bangalore, Pune, Hyderabad)
-- Venues: 7 (multiple cities)
-- Auditoriums: 15 (2-3 per venue)
-- Seats: ~2,400 seat templates (varies by auditorium)
-- Shows: 8 movies (mix of English, Hindi, Telugu, Kannada)
-- Screenings: 30+ screenings across next 2 days
-- Seat Instances: ~900 for initial screenings (more can be generated via API)
