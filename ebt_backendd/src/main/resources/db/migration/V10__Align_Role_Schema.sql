-- Align roles table schema with Role entity
-- Rename column is_system -> is_system_role if needed

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'roles'
          AND column_name = 'is_system'
    ) AND NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'roles'
          AND column_name = 'is_system_role'
    ) THEN
        EXECUTE 'ALTER TABLE roles RENAME COLUMN is_system TO is_system_role';
    END IF;
END
$$;



