TRUNCATE TABLE todo RESTART IDENTITY CASCADE;

INSERT INTO todo (id, description, expiration_date, is_done)
VALUES ('1fcc470d-a691-4d0d-9a23-b8b455c5f586', 'test task1', '2025-11-25 12:59:10', false),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f576', 'test task2', '2025-11-25 12:59:10', true),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f566', 'test task3', '2025-11-25 12:59:10', false),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f556', 'test task4', '2025-11-25 12:59:10', true),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f546', 'test task5', '2025-11-25 12:59:10', false),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f536', 'test task6', '2025-11-25 12:59:10', true),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f526', 'test task7', '2025-11-25 12:59:10', false),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f516', 'test task8', '2025-11-25 12:59:10', true),
       ('1fcc470d-a691-4d0d-9a23-b8b455c5f506', 'test task9', '2025-11-25 12:59:10', false);
