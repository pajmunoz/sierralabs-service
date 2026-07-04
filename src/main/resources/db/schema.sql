CREATE TABLE IF NOT EXISTS contacts (
    id         UUID         NOT NULL,
    full_name  VARCHAR(200) NOT NULL,
    phone      VARCHAR(30),
    email      VARCHAR(255),
    entry_date DATE         NOT NULL,
    status     VARCHAR(20)  NOT NULL DEFAULT 'NEW',
    CONSTRAINT pk_contacts PRIMARY KEY (id)
);

CREATE INDEX IF NOT EXISTS idx_contacts_email  ON contacts (email);
CREATE INDEX IF NOT EXISTS idx_contacts_phone  ON contacts (phone);
CREATE INDEX IF NOT EXISTS idx_contacts_status ON contacts (status);
