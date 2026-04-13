--liquibase formatted sql

-- Reviewer-friendly sample data for immediate login and smoke tests.
--changeset ayan:007-seed-initial-data
INSERT INTO users (id, name, email, password)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'Test User', 'test@example.com', crypt('password123', gen_salt('bf', 12))),
    ('22222222-2222-2222-2222-222222222222', 'Teammate User', 'teammate@example.com', crypt('password123', gen_salt('bf', 12)))
ON CONFLICT (id) DO NOTHING;

INSERT INTO projects (id, name, description, owner_id)
VALUES
    ('33333333-3333-3333-3333-333333333333', 'TaskFlow Launch', 'Seeded project for reviewer smoke-testing.', '11111111-1111-1111-1111-111111111111')
ON CONFLICT (id) DO NOTHING;

INSERT INTO tasks (id, title, description, status, priority, project_id, assignee_id, created_by_id, due_date)
VALUES
    ('44444444-4444-4444-4444-444444444444', 'Design auth flow', 'Finalize JWT authentication and registration flow.', 'todo', 'high', '33333333-3333-3333-3333-333333333333', '11111111-1111-1111-1111-111111111111', '11111111-1111-1111-1111-111111111111', CURRENT_DATE + 2),
    ('55555555-5555-5555-5555-555555555555', 'Implement project endpoints', 'Ship project CRUD and visibility checks.', 'in_progress', 'medium', '33333333-3333-3333-3333-333333333333', '22222222-2222-2222-2222-222222222222', '11111111-1111-1111-1111-111111111111', CURRENT_DATE + 5),
    ('66666666-6666-6666-6666-666666666666', 'Write deployment docs', 'Document dockerized startup and reviewer credentials.', 'done', 'low', '33333333-3333-3333-3333-333333333333', NULL, '11111111-1111-1111-1111-111111111111', NULL)
ON CONFLICT (id) DO NOTHING;
--rollback DELETE FROM tasks WHERE id IN ('44444444-4444-4444-4444-444444444444', '55555555-5555-5555-5555-555555555555', '66666666-6666-6666-6666-666666666666');
--rollback DELETE FROM projects WHERE id = '33333333-3333-3333-3333-333333333333';
--rollback DELETE FROM users WHERE id IN ('11111111-1111-1111-1111-111111111111', '22222222-2222-2222-2222-222222222222');
