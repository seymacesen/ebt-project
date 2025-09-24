-- Update companies table schema to match new Company entity
-- This migration adds new fields and removes old ones

-- Add new columns
ALTER TABLE companies ADD COLUMN IF NOT EXISTS description VARCHAR(500);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS tax_number VARCHAR(20);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS address VARCHAR(500);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS phone VARCHAR(20);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS website VARCHAR(200);
ALTER TABLE companies ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT true;
ALTER TABLE companies ADD COLUMN IF NOT EXISTS is_verified BOOLEAN NOT NULL DEFAULT false;

-- Add unique constraint for tax_number
ALTER TABLE companies ADD CONSTRAINT uk_company_tax_number UNIQUE (tax_number);

-- Remove old columns that are no longer needed
ALTER TABLE companies DROP COLUMN IF EXISTS password;
ALTER TABLE companies DROP COLUMN IF EXISTS status;
ALTER TABLE companies DROP COLUMN IF EXISTS approval_date;
ALTER TABLE companies DROP COLUMN IF EXISTS approved_by;

-- Update company_type check constraint to include all new types
ALTER TABLE companies DROP CONSTRAINT IF EXISTS companies_company_type_check;
ALTER TABLE companies ADD CONSTRAINT companies_company_type_check 
    CHECK (company_type IN ('CARRIER', 'SHIPPER', 'BROKER', 'WAREHOUSE', 'LOGISTICS'));

-- Create indexes for new fields
CREATE INDEX IF NOT EXISTS idx_companies_is_active ON companies(is_active);
CREATE INDEX IF NOT EXISTS idx_companies_is_verified ON companies(is_verified);
CREATE INDEX IF NOT EXISTS idx_companies_tax_number ON companies(tax_number);
