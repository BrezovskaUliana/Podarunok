-- V1__Init_Schema.sql
-- Initialize database schema for Sweet Gift Application

-- Create extension if not exists
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Create sequences
CREATE SEQUENCE IF NOT EXISTS sweet_id_seq START 1;
CREATE SEQUENCE IF NOT EXISTS gift_id_seq START 1;

-- Print init info
SELECT 'Database schema initialization started...' as status;
