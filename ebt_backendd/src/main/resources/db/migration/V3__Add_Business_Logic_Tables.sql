-- Migration V3: Add Business Logic Tables
-- This migration adds tables for allocation rules, pricing rules, invoices, and invoice items

-- First, ensure the update_updated_at_column function exists
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

-- Add pricing columns to capacity_requests table
ALTER TABLE capacity_requests ADD COLUMN IF NOT EXISTS unit_price DECIMAL(10,2);
ALTER TABLE capacity_requests ADD COLUMN IF NOT EXISTS total_price DECIMAL(10,2);
ALTER TABLE capacity_requests ADD COLUMN IF NOT EXISTS discount_percentage DECIMAL(5,2) DEFAULT 0.00;
ALTER TABLE capacity_requests ADD COLUMN IF NOT EXISTS discount_amount DECIMAL(10,2) DEFAULT 0.00;
ALTER TABLE capacity_requests ADD COLUMN IF NOT EXISTS final_price DECIMAL(10,2);
ALTER TABLE capacity_requests ADD COLUMN IF NOT EXISTS pricing_notes VARCHAR(500);

-- Create allocation_rules table
CREATE TABLE IF NOT EXISTS allocation_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(1000),
    rule_type VARCHAR(50) NOT NULL CHECK (rule_type IN ('CAPACITY_BASED', 'TIME_BASED', 'PRIORITY_BASED', 'PRICING_BASED', 'COMPANY_TYPE_BASED', 'LOCATION_BASED', 'SEASONAL', 'SPECIAL_OFFER', 'BULK_DISCOUNT', 'LOYALTY_BASED')),
    priority INTEGER NOT NULL,
    is_active BOOLEAN NOT NULL DEFAULT true,
    min_capacity DECIMAL(10,2),
    max_capacity DECIMAL(10,2),
    capacity_threshold DECIMAL(10,2),
    price_multiplier DECIMAL(10,4) DEFAULT 1.0000,
    fixed_price DECIMAL(10,2),
    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    advance_booking_days INTEGER,
    max_booking_days INTEGER,
    cancellation_policy VARCHAR(500),
    special_conditions VARCHAR(1000),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Create pricing_rules table
CREATE TABLE IF NOT EXISTS pricing_rules (
    id BIGSERIAL PRIMARY KEY,
    rule_name VARCHAR(255) NOT NULL UNIQUE,
    description VARCHAR(1000),
    pricing_type VARCHAR(50) NOT NULL CHECK (pricing_type IN ('FIXED_PRICE', 'PER_UNIT', 'TIERED_PRICING', 'VOLUME_DISCOUNT', 'TIME_BASED', 'SEASONAL', 'DYNAMIC', 'NEGOTIATED', 'AUCTION_BASED', 'SUBSCRIPTION')),
    base_price DECIMAL(10,2) NOT NULL,
    price_per_unit DECIMAL(10,2),
    min_quantity DECIMAL(10,2),
    max_quantity DECIMAL(10,2),
    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    bulk_discount_threshold DECIMAL(10,2),
    bulk_discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    is_active BOOLEAN NOT NULL DEFAULT true,
    valid_from DATE NOT NULL,
    valid_until DATE,
    special_conditions VARCHAR(1000),
    location_id BIGINT REFERENCES locations(id) ON DELETE CASCADE,
    company_id BIGINT REFERENCES companies(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Create invoices table
CREATE TABLE IF NOT EXISTS invoices (
    id BIGSERIAL PRIMARY KEY,
    invoice_number VARCHAR(255) NOT NULL UNIQUE,
    invoice_date DATE NOT NULL,
    due_date DATE NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'SENT', 'VIEWED', 'PARTIAL_PAID', 'PAID', 'OVERDUE', 'CANCELLED', 'DISPUTED', 'REFUNDED')),
    subtotal DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    tax_amount DECIMAL(12,2) DEFAULT 0.00,
    discount_amount DECIMAL(12,2) DEFAULT 0.00,
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(3) NOT NULL DEFAULT 'TRY',
    notes VARCHAR(1000),
    payment_terms VARCHAR(500),
    payment_method VARCHAR(100),
    paid_amount DECIMAL(12,2) DEFAULT 0.00,
    paid_date DATE,
    company_id BIGINT NOT NULL REFERENCES companies(id) ON DELETE CASCADE,
    location_id BIGINT REFERENCES locations(id) ON DELETE CASCADE,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Create invoice_items table
CREATE TABLE IF NOT EXISTS invoice_items (
    id BIGSERIAL PRIMARY KEY,
    invoice_id BIGINT NOT NULL REFERENCES invoices(id) ON DELETE CASCADE,
    capacity_request_id BIGINT REFERENCES capacity_requests(id) ON DELETE SET NULL,
    description VARCHAR(500) NOT NULL,
    quantity DECIMAL(10,2) NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    discount_percentage DECIMAL(5,2) DEFAULT 0.00,
    discount_amount DECIMAL(10,2) DEFAULT 0.00,
    tax_percentage DECIMAL(5,2) DEFAULT 0.00,
    tax_amount DECIMAL(10,2) DEFAULT 0.00,
    line_total DECIMAL(12,2) NOT NULL,
    notes VARCHAR(500),
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_allocation_rules_type ON allocation_rules(rule_type);
CREATE INDEX IF NOT EXISTS idx_allocation_rules_priority ON allocation_rules(priority);
CREATE INDEX IF NOT EXISTS idx_allocation_rules_active ON allocation_rules(is_active);
CREATE INDEX IF NOT EXISTS idx_pricing_rules_type ON pricing_rules(pricing_type);
CREATE INDEX IF NOT EXISTS idx_pricing_rules_valid_from ON pricing_rules(valid_from);
CREATE INDEX IF NOT EXISTS idx_pricing_rules_location ON pricing_rules(location_id);
CREATE INDEX IF NOT EXISTS idx_pricing_rules_company ON pricing_rules(company_id);
CREATE INDEX IF NOT EXISTS idx_invoices_number ON invoices(invoice_number);
CREATE INDEX IF NOT EXISTS idx_invoices_status ON invoices(status);
CREATE INDEX IF NOT EXISTS idx_invoices_company ON invoices(company_id);
CREATE INDEX IF NOT EXISTS idx_invoices_due_date ON invoices(due_date);
CREATE INDEX IF NOT EXISTS idx_invoice_items_invoice ON invoice_items(invoice_id);

-- Create triggers for updated_at timestamps
CREATE TRIGGER update_allocation_rules_updated_at BEFORE UPDATE ON allocation_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_pricing_rules_updated_at BEFORE UPDATE ON pricing_rules
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_invoices_updated_at BEFORE UPDATE ON invoices
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_invoice_items_updated_at BEFORE UPDATE ON invoice_items
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

