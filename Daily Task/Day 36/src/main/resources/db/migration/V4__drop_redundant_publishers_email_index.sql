-- Drop redundant index on publishers.email (UNIQUE constraint uk_publishers_email already creates an index in MySQL)
DROP INDEX idx_publishers_email ON publishers;
