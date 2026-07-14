-- C/O and Issue From are not free text: they map to the booking's already-linked
-- Customer and Supplier records (customer_id / supplier_id). Drop the redundant
-- free-text columns that duplicated (and conflicted with) that relationship.

ALTER TABLE booking
    DROP COLUMN care_of,
    DROP COLUMN issued_from;
