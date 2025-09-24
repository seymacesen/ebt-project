-- Delete all existing roles except CARRIER_USER and SHIPPER_USER
DELETE FROM user_roles WHERE role_id IN (
    SELECT id FROM roles WHERE name NOT IN ('CARRIER_USER', 'SHIPPER_USER')
);

DELETE FROM role_permissions WHERE role_id IN (
    SELECT id FROM roles WHERE name NOT IN ('CARRIER_USER', 'SHIPPER_USER')
);

DELETE FROM roles WHERE name NOT IN ('CARRIER_USER', 'SHIPPER_USER');

-- Rename roles
UPDATE roles SET name = 'CARRIER', description = 'Ana taşıyıcı şirket' WHERE name = 'CARRIER_USER';
UPDATE roles SET name = 'SHIPPER', description = 'Gönderici şirket' WHERE name = 'SHIPPER_USER';

-- Create default CARRIER user if not exists
INSERT INTO users (username, email, password_hash, first_name, last_name, status, is_email_verified)
SELECT 'carrier', 'carrier@ebt.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'EBT', 'Carrier', 'ACTIVE', true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'carrier');

-- Assign CARRIER role to carrier user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'carrier' AND r.name = 'CARRIER'
AND NOT EXISTS (
    SELECT 1 FROM user_roles ur 
    WHERE ur.user_id = u.id AND ur.role_id = r.id
);
