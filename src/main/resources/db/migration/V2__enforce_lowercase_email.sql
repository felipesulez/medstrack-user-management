UPDATE users SET email = lower(trim(email));

ALTER TABLE users
    ADD CONSTRAINT users_email_lowercase CHECK (email = lower(email));
