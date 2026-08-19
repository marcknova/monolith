CREATE TABLE dealers (
                         id UUID PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         subdomain VARCHAR(255) UNIQUE NOT NULL,
                         plan VARCHAR(50) NOT NULL,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);