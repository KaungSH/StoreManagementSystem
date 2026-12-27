-- Existing databases may have created stores.manager as NOT NULL.
-- Permit stores to exist without an assigned manager.
ALTER TABLE stores MODIFY COLUMN manager VARCHAR(50) NULL;
