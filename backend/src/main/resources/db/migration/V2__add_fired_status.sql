-- Adds a distinct fired state so fired employees are not treated as pending registrations.
ALTER TABLE users
    ADD COLUMN is_fired BOOLEAN NOT NULL DEFAULT FALSE;
