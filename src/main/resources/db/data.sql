MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('a1b2c3d4-0001-0001-0001-000000000001', 'Laura Martínez',   '+57 310 111 2233', 'laura.martinez@ejemplo.com',   DATEADD('DAY', -28, CURRENT_DATE), 'NEW');
MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('a1b2c3d4-0002-0002-0002-000000000002', 'Carlos Rodríguez', '+57 320 444 5566', 'carlos.rodriguez@ejemplo.com', DATEADD('DAY', -21, CURRENT_DATE), 'IN_CONVERSATION');
MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('a1b2c3d4-0003-0003-0003-000000000003', 'Ana Gómez',        '+57 300 777 8899', NULL,                          DATEADD('DAY', -14, CURRENT_DATE), 'IN_CONVERSATION');
MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('a1b2c3d4-0004-0004-0004-000000000004', 'Pedro Sánchez',    NULL,               'pedro.sanchez@ejemplo.com',   DATEADD('DAY',  -7, CURRENT_DATE), 'CLOSED');
MERGE INTO contacts (id, full_name, phone, email, entry_date, status) KEY(id) VALUES
    ('a1b2c3d4-0005-0005-0005-000000000005', 'María Torres',     '+57 315 222 3344', 'maria.torres@ejemplo.com',    DATEADD('DAY',  -2, CURRENT_DATE), 'NEW');
