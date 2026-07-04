MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('bbbbbbbb-0001-0001-0001-000000000001', 'Test Contact NEW',             '+57 300 000 0001', 'new@test.com',     DATEADD('DAY', -3, CURRENT_DATE), 'NEW');
MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('bbbbbbbb-0002-0002-0002-000000000002', 'Test Contact IN_CONVERSATION', '+57 300 000 0002', NULL,              DATEADD('DAY', -2, CURRENT_DATE), 'IN_CONVERSATION');
MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('bbbbbbbb-0003-0003-0003-000000000003', 'Test Contact CLOSED',          NULL,               'closed@test.com', DATEADD('DAY', -1, CURRENT_DATE), 'CLOSED');
