-- Insert test data for User Management system
-- This migration adds sample roles, permissions, and users for testing

-- Insert default permissions
INSERT INTO permissions (name, description, resource, action, is_active, is_system) VALUES
('USER_CREATE', 'Create new users', 'USER', 'CREATE', true, true),
('USER_READ', 'Read user information', 'USER', 'READ', true, true),
('USER_UPDATE', 'Update user information', 'USER', 'UPDATE', true, true),
('USER_DELETE', 'Delete users', 'USER', 'DELETE', true, true),
('ROLE_CREATE', 'Create new roles', 'ROLE', 'CREATE', true, true),
('ROLE_READ', 'Read role information', 'ROLE', 'READ', true, true),
('ROLE_UPDATE', 'Update role information', 'ROLE', 'UPDATE', true, true),
('ROLE_DELETE', 'Delete roles', 'ROLE', 'DELETE', true, true),
('PERMISSION_CREATE', 'Create new permissions', 'PERMISSION', 'CREATE', true, true),
('PERMISSION_READ', 'Read permission information', 'PERMISSION', 'READ', true, true),
('PERMISSION_UPDATE', 'Update permission information', 'PERMISSION', 'UPDATE', true, true),
('PERMISSION_DELETE', 'Delete permissions', 'PERMISSION', 'DELETE', true, true),
('COMPANY_CREATE', 'Create new companies', 'COMPANY', 'CREATE', true, true),
('COMPANY_READ', 'Read company information', 'COMPANY', 'READ', true, true),
('COMPANY_UPDATE', 'Update company information', 'COMPANY', 'UPDATE', true, true),
('COMPANY_DELETE', 'Delete companies', 'COMPANY', 'DELETE', true, true),
('LOCATION_CREATE', 'Create new locations', 'LOCATION', 'CREATE', true, true),
('LOCATION_READ', 'Read location information', 'LOCATION', 'READ', true, true),
('LOCATION_UPDATE', 'Update location information', 'LOCATION', 'UPDATE', true, true),
('LOCATION_DELETE', 'Delete locations', 'LOCATION', 'DELETE', true, true),
('CAPACITY_REQUEST_CREATE', 'Create capacity requests', 'CAPACITY_REQUEST', 'CREATE', true, true),
('CAPACITY_REQUEST_READ', 'Read capacity request information', 'CAPACITY_REQUEST', 'READ', true, true),
('CAPACITY_REQUEST_UPDATE', 'Update capacity requests', 'CAPACITY_REQUEST', 'UPDATE', true, true),
('CAPACITY_REQUEST_DELETE', 'Delete capacity requests', 'CAPACITY_REQUEST', 'DELETE', true, true),
('CAPACITY_REQUEST_APPROVE', 'Approve capacity requests', 'CAPACITY_REQUEST', 'APPROVE', true, true),
('CAPACITY_REQUEST_REJECT', 'Reject capacity requests', 'CAPACITY_REQUEST', 'REJECT', true, true);

-- Insert default roles
INSERT INTO roles (name, description, is_active, is_system) VALUES
('SUPER_ADMIN', 'Super Administrator with full access', true, true),
('ADMIN', 'Administrator with company-level access', true, true),
('MANAGER', 'Manager with team-level access', true, true),
('OPERATOR', 'Operator with basic access', true, true),
('CARRIER_USER', 'Carrier company user', true, true),
('SHIPPER_USER', 'Shipper company user', true, true),
('BROKER_USER', 'Broker company user', true, true),
('WAREHOUSE_USER', 'Warehouse company user', true, true),
('LOGISTICS_USER', 'Logistics company user', true, true);

-- Assign all permissions to CARRIER role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'CARRIER';

-- Assign limited permissions to SHIPPER role
INSERT INTO role_permissions (role_id, permission_id)
SELECT r.id, p.id
FROM roles r, permissions p
WHERE r.name = 'SHIPPER' 
  AND (p.resource = 'CAPACITY_REQUEST' OR p.resource = 'LOCATION')
  AND p.action IN ('CREATE', 'READ', 'UPDATE');

-- Align with schema: users table does not have is_active or is_verified columns
INSERT INTO users (username, email, password_hash, first_name, last_name, status, is_email_verified)
VALUES ('admin', 'admin@ebt.com', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDa', 'System', 'Administrator', 'ACTIVE', true);

-- Assign SUPER_ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'SUPER_ADMIN';
