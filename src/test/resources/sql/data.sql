INSERT INTO players (id, user_name, email, password, profile_picture, points)
VALUES
    ('11111111-1111-1111-1111-111111111112', 'JohnDoeTestMan', 'johnTest@example.com', 'password1234', 'johnTest.png', 160)
ON CONFLICT (id) DO NOTHING;