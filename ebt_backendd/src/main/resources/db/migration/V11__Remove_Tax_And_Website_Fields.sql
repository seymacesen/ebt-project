-- Remove tax_number and website columns from companies table
ALTER TABLE companies DROP COLUMN IF EXISTS tax_number;
ALTER TABLE companies DROP COLUMN IF EXISTS website;
