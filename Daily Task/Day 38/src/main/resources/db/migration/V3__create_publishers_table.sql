CREATE TABLE publishers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL,
    city VARCHAR(100) NOT NULL,
    CONSTRAINT uk_publishers_email UNIQUE (email)
);

CREATE INDEX idx_publishers_email ON publishers(email);