-- Insert test data for development
-- This migration adds sample companies, locations, and capacity requests

-- Insert test companies
INSERT INTO companies (name, email, password, company_type, status, approval_date, approved_by, created_at, updated_at) VALUES
('Test Shipper Company', 'shipper@test.com', '$2a$10$dummy.hash.for.testing', 'SHIPPER', 'APPROVED', NOW(), 'admin', NOW(), NOW()),
('Test Carrier Company', 'carrier@test.com', '$2a$10$dummy.hash.for.testing', 'CARRIER', 'APPROVED', NOW(), 'admin', NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

-- Insert test locations
INSERT INTO locations (name, company_id, address, max_capacity, status, approved_by, approval_date, created_at, updated_at) VALUES
('Test Location A', (SELECT id FROM companies WHERE name = 'Test Shipper Company'), 'Test Address 1, Test City', 1000.0, 'APPROVED', 'admin', NOW(), NOW(), NOW()),
        ('Test Location B', (SELECT id FROM companies WHERE name = 'Test Shipper Company'), 'Test Address 2, Test City', 1500.0, 'APPROVED', 'admin', NOW(), NOW(), NOW())
ON CONFLICT (name) DO NOTHING;

-- Insert test capacity requests
INSERT INTO capacity_requests (location_id, request_date, requested_capacity, status, approved_by, approval_date, created_at, updated_at) VALUES
        ((SELECT id FROM locations WHERE name = 'Test Location A'), ((CURRENT_DATE + INTERVAL '1 day')), 500.0, 'PENDING', NULL, NULL, NOW(), NOW()),
        ((SELECT id FROM locations WHERE name = 'Test Location B'), ((CURRENT_DATE + INTERVAL '1 day')), 800.0, 'APPROVED', 'admin', NOW(), NOW(), NOW())
ON CONFLICT (location_id, request_date) DO NOTHING;
