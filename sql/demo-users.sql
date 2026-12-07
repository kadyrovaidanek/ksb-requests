-- Только для тестирования на собственной БД
CREATE EXTENSION IF NOT EXISTS pgcrypto;

BEGIN;

INSERT INTO public.users (
    login, password, department, role,
    last_name, first_name, patronymic
)
VALUES
(
    'demo_analyst',
    crypt('87654321', gen_salt('bf', 10)),
    'ИТ',
    'analyst',
    'Тестовый', 'Аналитик', NULL
),
(
    'adinai_employee',
    crypt('adinai123', gen_salt('bf', 10)),
    'Кредитный отдел',
    'employee',
    'Исаева', 'Адинай', 'Каныбековна'
),
(
    'aidanek_employee',
    crypt('aidanek123', gen_salt('bf', 10)),
    'ИТ',
    'employee',
    'Кадырова', 'Айданек', 'Мухтаровна'
)
ON CONFLICT (login) DO NOTHING;

COMMIT;