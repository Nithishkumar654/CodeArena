ALTER TABLE users
ADD CONSTRAINT chk_users_username_format
CHECK (username ~ '^[a-z0-9_]{3,20}$');