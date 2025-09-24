-- Insert test data for allocation summaries table
-- This migration adds sample allocation summary data for testing

-- Insert test allocation summaries for Test Shipper Company
INSERT INTO allocation_summaries (
    summary_date, 
    company_id, 
    total_requests, 
    approved_requests, 
    rejected_requests, 
    error_requests, 
    total_allocated_capacity, 
    total_rejected_capacity, 
    total_amount, 
    total_discount_amount, 
    final_amount, 
    is_processed, 
    processing_notes, 
    created_at, 
    updated_at
) VALUES 
-- Bugün için özet
(CURRENT_DATE, 
 (SELECT id FROM companies WHERE name = 'Test Shipper Company'), 
 3, 2, 1, 0, 
 1300.00, 500.00, 
 32500.00, 250.00, 32250.00, 
 true, 'Test data - Daily summary', 
 NOW(), NOW()),

-- Dün için özet
(CURRENT_DATE - INTERVAL '1 day', 
 (SELECT id FROM companies WHERE name = 'Test Shipper Company'), 
 2, 1, 1, 0, 
 800.00, 500.00, 
 20000.00, 0.00, 20000.00, 
 true, 'Test data - Yesterday summary', 
 NOW(), NOW()),

-- 2 gün önce için özet
(CURRENT_DATE - INTERVAL '2 days', 
 (SELECT id FROM companies WHERE name = 'Test Shipper Company'), 
 1, 1, 0, 0, 
 500.00, 0.00, 
 12250.00, 0.00, 12250.00, 
 true, 'Test data - 2 days ago summary', 
 NOW(), NOW());

-- Insert test allocation summaries for Test Carrier Company (if exists)
INSERT INTO allocation_summaries (
    summary_date, 
    company_id, 
    total_requests, 
    approved_requests, 
    rejected_requests, 
    error_requests, 
    total_allocated_capacity, 
    total_rejected_capacity, 
    total_amount, 
    total_discount_amount, 
    final_amount, 
    is_processed, 
    processing_notes, 
    created_at, 
    updated_at
) 
SELECT 
    CURRENT_DATE, 
    id, 
    5, 4, 1, 0, 
    2500.00, 300.00, 
    62500.00, 1250.00, 61250.00, 
    true, 'Test data - Carrier daily summary', NOW(), NOW()
FROM companies 
WHERE name = 'Test Carrier Company' 
AND NOT EXISTS (
    SELECT 1 FROM allocation_summaries 
    WHERE company_id = companies.id AND summary_date = CURRENT_DATE
);
