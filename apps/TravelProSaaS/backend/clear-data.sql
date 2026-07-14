-- Wipes all agency business data for a fresh test, keeping the schema and the
-- platform admin login intact. Deletes children before parents to satisfy FKs.

SET FOREIGN_KEY_CHECKS = 0;

TRUNCATE TABLE payment;
TRUNCATE TABLE ledger_entry;
TRUNCATE TABLE booking;
TRUNCATE TABLE supplier;
TRUNCATE TABLE customer;
TRUNCATE TABLE app_user;
TRUNCATE TABLE tenant;

SET FOREIGN_KEY_CHECKS = 1;
