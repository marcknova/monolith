CREATE TABLE leads (
    id          UUID                     PRIMARY KEY,
    vehicle_id  UUID                     NOT NULL,
    dealer_id   UUID                     NOT NULL,
    first_name  VARCHAR(100)             NOT NULL,
    last_name   VARCHAR(100)             NOT NULL,
    email       VARCHAR(255)             NOT NULL,
    phone       VARCHAR(30),
    message     TEXT,
    status      VARCHAR(20)              NOT NULL DEFAULT 'NEW',
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_leads_status CHECK (status IN ('NEW', 'CONTACTED', 'QUALIFIED', 'LOST', 'CONVERTED'))
);

CREATE INDEX idx_leads_dealer_id            ON leads (dealer_id);
CREATE INDEX idx_leads_vehicle_id           ON leads (vehicle_id);
CREATE INDEX idx_leads_status               ON leads (status);
CREATE UNIQUE INDEX idx_leads_email_vehicle ON leads (email, vehicle_id);
