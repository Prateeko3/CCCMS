-- PostgreSQL initialization script for CCCMS
-- This script runs automatically when the container starts

-- Additional configuration (optional)
-- Enhance default settings for better performance
ALTER SYSTEM SET shared_buffers = '256MB';
ALTER SYSTEM SET effective_cache_size = '1GB';
ALTER SYSTEM SET maintenance_work_mem = '64MB';
ALTER SYSTEM SET work_mem = '16MB';

-- Create extensions (optional)
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Verify databases and users created
SELECT datname FROM pg_database WHERE datname IN ('cccmsdb');
SELECT usename FROM pg_user WHERE usename IN ('cccmsuser');
