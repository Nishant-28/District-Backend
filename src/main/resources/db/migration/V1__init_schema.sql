CREATE TABLE users (
    id UUID PRIMARY KEY,
    email VARCHAR(255) UNIQUE NOT NULL,
    name VARCHAR(255),
    workos_id VARCHAR(255) UNIQUE,
    role VARCHAR(20) DEFAULT 'USER',
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE venues (
    id UUID PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    city VARCHAR(255),
    state VARCHAR(255),
    country VARCHAR(255),
    pincode INT
);

CREATE TABLE auditoriums (
    id UUID PRIMARY KEY,
    venue_id UUID REFERENCES venues(id),
    name VARCHAR(255),
    capacity INT
);

CREATE TABLE shows (
    id UUID PRIMARY KEY,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    duration_minutes INT,
    language VARCHAR(255),
    genre VARCHAR(50),
    release_date DATE,
    rating VARCHAR(10),
    poster_url VARCHAR(255),
    trailer_url VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE
);

CREATE TABLE screenings (
    id UUID PRIMARY KEY,
    show_id UUID REFERENCES shows(id),
    auditorium_id UUID REFERENCES auditoriums(id),
    starts_at TIMESTAMP NOT NULL,
    ends_at TIMESTAMP,
    external_show_code VARCHAR(255),
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT NOW()
);

CREATE TABLE seats (
    id UUID PRIMARY KEY,
    auditorium_id UUID REFERENCES auditoriums(id),
    row_label VARCHAR(10),
    seat_number INT,
    seat_type VARCHAR(20)
);

CREATE TABLE bookings (
    id UUID PRIMARY KEY,
    user_id UUID REFERENCES users(id) NOT NULL,
    screening_id UUID REFERENCES screenings(id) NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_amount DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT NOW(),
    version BIGINT DEFAULT 0
);

CREATE TABLE seat_instances (
    id UUID PRIMARY KEY,
    screening_id UUID REFERENCES screenings(id),
    seat_id UUID REFERENCES seats(id),
    booking_id UUID REFERENCES bookings(id),
    status VARCHAR(20),
    price DECIMAL(10,2),
    hold_expires_at TIMESTAMP,
    version BIGINT DEFAULT 0
);

CREATE TABLE payments (
    id UUID PRIMARY KEY,
    booking_id UUID REFERENCES bookings(id) NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    gateway_ref VARCHAR(255) UNIQUE,
    created_at TIMESTAMP DEFAULT NOW(),
    updated_at TIMESTAMP DEFAULT NOW()
);

-- Indexes
CREATE INDEX idx_users_workos_id ON users(workos_id);
CREATE INDEX idx_bookings_user_id ON bookings(user_id);
CREATE INDEX idx_bookings_screening_id ON bookings(screening_id);
CREATE INDEX idx_seat_instances_booking_id ON seat_instances(booking_id);
CREATE UNIQUE INDEX seat_instance_unique ON seat_instances(screening_id, seat_id);
