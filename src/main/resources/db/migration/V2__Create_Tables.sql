-- V2__Create_Tables.sql
-- Create main tables for Sweet Gift Application

-- Table: sweet (base table for inheritance)
CREATE TABLE IF NOT EXISTS sweet (
    id BIGINT PRIMARY KEY DEFAULT nextval('sweet_id_seq'),
    name VARCHAR(100) NOT NULL,
    manufacturer VARCHAR(100) NOT NULL,
    weight DOUBLE PRECISION NOT NULL,
    sugar_content DOUBLE PRECISION NOT NULL,
    calories DOUBLE PRECISION NOT NULL,
    candy_type VARCHAR(50) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: chocolate_candy
CREATE TABLE IF NOT EXISTS chocolate_candy (
    id BIGINT PRIMARY KEY,
    cocoa_percentage DOUBLE PRECISION NOT NULL,
    chocolate_type VARCHAR(50) NOT NULL,
    filling_type VARCHAR(100),
    FOREIGN KEY (id) REFERENCES sweet(id) ON DELETE CASCADE
);

-- Table: hard_candy
CREATE TABLE IF NOT EXISTS hard_candy (
    id BIGINT PRIMARY KEY,
    flavor VARCHAR(50) NOT NULL,
    hardness_level INTEGER NOT NULL CHECK (hardness_level >= 1 AND hardness_level <= 10),
    shape VARCHAR(50),
    FOREIGN KEY (id) REFERENCES sweet(id) ON DELETE CASCADE
);

-- Table: jelly_candy
CREATE TABLE IF NOT EXISTS jelly_candy (
    id BIGINT PRIMARY KEY,
    gelatin_percentage DOUBLE PRECISION NOT NULL,
    jell_type VARCHAR(50) NOT NULL,
    has_sugar_coating BOOLEAN NOT NULL,
    fruit_type VARCHAR(100),
    FOREIGN KEY (id) REFERENCES sweet(id) ON DELETE CASCADE
);

-- Table: nougat_candy
CREATE TABLE IF NOT EXISTS nougat_candy (
    id BIGINT PRIMARY KEY,
    milk_percentage DOUBLE PRECISION NOT NULL,
    nut_percentage DOUBLE PRECISION NOT NULL,
    nut_type VARCHAR(50) NOT NULL,
    coating VARCHAR(50),
    FOREIGN KEY (id) REFERENCES sweet(id) ON DELETE CASCADE
);

-- Table: marmalade_candy
CREATE TABLE IF NOT EXISTS marmalade_candy (
    id BIGINT PRIMARY KEY,
    fruit_base VARCHAR(50) NOT NULL,
    pectin_percentage DOUBLE PRECISION NOT NULL,
    is_gelified BOOLEAN NOT NULL,
    coating VARCHAR(50),
    FOREIGN KEY (id) REFERENCES sweet(id) ON DELETE CASCADE
);

-- Table: gift
CREATE TABLE IF NOT EXISTS gift (
    id BIGINT PRIMARY KEY DEFAULT nextval('gift_id_seq'),
    gift_name VARCHAR(100) NOT NULL,
    max_weight DOUBLE PRECISION NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table: gift_sweets (many-to-many relationship)
CREATE TABLE IF NOT EXISTS gift_sweets (
    gift_id BIGINT NOT NULL,
    sweet_id BIGINT NOT NULL,
    PRIMARY KEY (gift_id, sweet_id),
    FOREIGN KEY (gift_id) REFERENCES gift(id) ON DELETE CASCADE,
    FOREIGN KEY (sweet_id) REFERENCES sweet(id) ON DELETE CASCADE
);

-- Create indexes for better query performance
CREATE INDEX idx_sweet_candy_type ON sweet(candy_type);
CREATE INDEX idx_sweet_manufacturer ON sweet(manufacturer);
CREATE INDEX idx_sweet_sugar_content ON sweet(sugar_content);
CREATE INDEX idx_sweet_calories ON sweet(calories);
CREATE INDEX idx_gift_name ON gift(gift_name);
CREATE INDEX idx_gift_created_at ON gift(created_at);
CREATE INDEX idx_gift_sweets_gift_id ON gift_sweets(gift_id);
CREATE INDEX idx_gift_sweets_sweet_id ON gift_sweets(sweet_id);

-- Create audit log table
CREATE TABLE IF NOT EXISTS audit_log (
    id BIGSERIAL PRIMARY KEY,
    entity_type VARCHAR(50) NOT NULL,
    entity_id BIGINT NOT NULL,
    action VARCHAR(50) NOT NULL,
    old_value TEXT,
    new_value TEXT,
    changed_by VARCHAR(100),
    changed_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_action ON audit_log(action);
CREATE INDEX idx_audit_log_timestamp ON audit_log(changed_at);

-- Create views for reporting
CREATE OR REPLACE VIEW v_gift_summary AS
SELECT 
    g.id,
    g.gift_name,
    COUNT(DISTINCT gs.sweet_id) as sweet_count,
    SUM(s.weight) as total_weight,
    g.max_weight,
    (g.max_weight - SUM(s.weight)) as remaining_capacity,
    AVG(s.sugar_content) as avg_sugar_content,
    AVG(s.calories) as avg_calories,
    g.created_at
FROM gift g
LEFT JOIN gift_sweets gs ON g.id = gs.gift_id
LEFT JOIN sweet s ON gs.sweet_id = s.id
GROUP BY g.id, g.gift_name, g.max_weight, g.created_at;

-- Seed initial data
INSERT INTO sweet (name, manufacturer, weight, sugar_content, calories, candy_type, description) 
VALUES 
    ('Alpen Gold', 'Nestlé', 100.0, 45.0, 530.0, 'CHOCOLATE', 'Premium milk chocolate'),
    ('Lindor', 'Lindor', 125.0, 50.0, 540.0, 'CHOCOLATE', 'Smooth chocolate truffle'),
    ('Halls', 'Halls', 50.0, 85.0, 390.0, 'HARD_CANDY', 'Mint flavored hard candy'),
    ('Marmalade Mix', 'Haribo', 200.0, 70.0, 320.0, 'JELLY_CANDY', 'Assorted fruit jellies');
