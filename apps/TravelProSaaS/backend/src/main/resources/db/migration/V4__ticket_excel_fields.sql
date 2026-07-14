-- Adds the fields agencies actually track in their ticket Excel sheets:
-- sector (free text), C/O, Issue From (consolidator), and EXO# (internal serial).

ALTER TABLE booking
    ADD COLUMN sector       VARCHAR(255) NULL AFTER passenger_name,
    ADD COLUMN care_of      VARCHAR(255) NULL AFTER sector,
    ADD COLUMN issued_from  VARCHAR(255) NULL AFTER care_of,
    ADD COLUMN exo_number   VARCHAR(50)  NULL AFTER issued_from;
