-- Insert test data for business logic tables
-- This migration adds sample allocation rules, pricing rules, and invoices

-- Insert sample allocation rules
INSERT INTO allocation_rules (rule_name, description, rule_type, priority, is_active, min_capacity, max_capacity, capacity_threshold, price_multiplier, discount_percentage, advance_booking_days, max_booking_days, created_at, updated_at) VALUES
('Standard Capacity Rule', 'Standard capacity allocation rule for normal requests', 'CAPACITY_BASED', 1, true, 100.0, 1000.0, 500.0, 1.0000, 0.00, 1, 30, NOW(), NOW()),
('Bulk Discount Rule', 'Special pricing for bulk capacity requests', 'BULK_DISCOUNT', 2, true, 500.0, 2000.0, 1000.0, 0.9000, 10.00, 3, 60, NOW(), NOW()),
('Priority Customer Rule', 'Priority allocation for approved companies', 'PRIORITY_BASED', 3, true, 50.0, 500.0, 200.0, 1.2000, 5.00, 1, 45, NOW(), NOW()),
('Seasonal Pricing Rule', 'Seasonal pricing adjustments', 'SEASONAL', 4, true, 100.0, 1500.0, 750.0, 1.1500, 0.00, 7, 90, NOW(), NOW())
ON CONFLICT (rule_name) DO NOTHING;

-- Insert sample pricing rules
INSERT INTO pricing_rules (rule_name, description, pricing_type, base_price, price_per_unit, min_quantity, max_quantity, discount_percentage, bulk_discount_threshold, bulk_discount_percentage, is_active, valid_from, valid_until, location_id, company_id, created_at, updated_at) VALUES
('Standard Pricing', 'Standard pricing for capacity requests', 'PER_UNIT', 50.00, 25.00, 100.0, 1000.0, 0.00, 500.0, 5.00, true, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year', 
 (SELECT id FROM locations WHERE name = 'Test Location A'), (SELECT id FROM companies WHERE name = 'Test Shipper Company'), NOW(), NOW()),
('Bulk Pricing', 'Special pricing for bulk orders', 'VOLUME_DISCOUNT', 100.00, 20.00, 500.0, 2000.0, 10.00, 1000.0, 15.00, true, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year',
 (SELECT id FROM locations WHERE name = 'Test Location B'), (SELECT id FROM companies WHERE name = 'Test Shipper Company'), NOW(), NOW()),
('Premium Pricing', 'Premium pricing for priority customers', 'FIXED_PRICE', 200.00, NULL, 50.0, 500.0, 5.00, NULL, NULL, true, CURRENT_DATE, CURRENT_DATE + INTERVAL '1 year',
 (SELECT id FROM locations WHERE name = 'Test Location A'), (SELECT id FROM companies WHERE name = 'Test Carrier Company'), NOW(), NOW())
ON CONFLICT (rule_name) DO NOTHING;

-- Insert sample invoices
INSERT INTO invoices (invoice_number, invoice_date, due_date, status, subtotal, tax_amount, discount_amount, total_amount, currency, notes, payment_terms, company_id, location_id, created_at, updated_at) VALUES
('INV-2024-001', CURRENT_DATE, CURRENT_DATE + INTERVAL '30 days', 'SENT', 1250.00, 225.00, 50.00, 1425.00, 'TRY', 'Test invoice for capacity request', 'Net 30', 
 (SELECT id FROM companies WHERE name = 'Test Shipper Company'), (SELECT id FROM locations WHERE name = 'Test Location A'), NOW(), NOW()),
('INV-2024-002', CURRENT_DATE, CURRENT_DATE + INTERVAL '30 days', 'DRAFT', 800.00, 144.00, 0.00, 944.00, 'TRY', 'Draft invoice for location B', 'Net 30',
 (SELECT id FROM companies WHERE name = 'Test Shipper Company'), (SELECT id FROM locations WHERE name = 'Test Location B'), NOW(), NOW())
ON CONFLICT (invoice_number) DO NOTHING;

-- Insert sample invoice items
INSERT INTO invoice_items (invoice_id, capacity_request_id, description, quantity, unit_price, discount_percentage, discount_amount, tax_percentage, tax_amount, line_total, notes, created_at, updated_at) VALUES
((SELECT id FROM invoices WHERE invoice_number = 'INV-2024-001'), 
 (SELECT id FROM capacity_requests WHERE location_id = (SELECT id FROM locations WHERE name = 'Test Location A') LIMIT 1),
 'Capacity Request - Test Location A', 500.0, 25.00, 2.00, 25.00, 18.00, 225.00, 1250.00, 'Standard capacity allocation', NOW(), NOW()),
((SELECT id FROM invoices WHERE invoice_number = 'INV-2024-002'),
 (SELECT id FROM capacity_requests WHERE location_id = (SELECT id FROM locations WHERE name = 'Test Location B') LIMIT 1),
 'Capacity Request - Test Location B', 800.0, 20.00, 0.00, 0.00, 18.00, 144.00, 800.00, 'Bulk capacity allocation', NOW(), NOW())
ON CONFLICT DO NOTHING;

-- Update existing capacity requests with pricing information
UPDATE capacity_requests 
SET unit_price = 25.00, 
    total_price = 12500.00, 
    discount_percentage = 2.00, 
    discount_amount = 250.00, 
    final_price = 12250.00,
    pricing_notes = 'Standard pricing applied'
WHERE location_id = (SELECT id FROM locations WHERE name = 'Test Location A');

UPDATE capacity_requests 
SET unit_price = 20.00, 
    total_price = 16000.00, 
    discount_percentage = 0.00, 
    discount_amount = 0.00, 
    final_price = 16000.00,
    pricing_notes = 'Bulk pricing applied'
WHERE location_id = (SELECT id FROM locations WHERE name = 'Test Location B');

