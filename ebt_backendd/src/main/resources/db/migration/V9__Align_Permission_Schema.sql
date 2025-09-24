-- Align permissions table schema with Permission entity
-- Rename column is_system -> is_system_permission if needed

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'permissions'
          AND column_name = 'is_system'
    ) AND NOT EXISTS (
        SELECT 1
        FROM information_schema.columns
        WHERE table_name = 'permissions'
          AND column_name = 'is_system_permission'
    ) THEN
        EXECUTE 'ALTER TABLE permissions RENAME COLUMN is_system TO is_system_permission';
    END IF;
END
$$;



