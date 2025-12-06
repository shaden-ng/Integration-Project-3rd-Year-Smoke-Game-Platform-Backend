
/*
 Players
*/
INSERT INTO players (id, user_name, email, password, profile_picture, points)
VALUES
    ('11111111-1111-1111-1111-111111111111', 'JohnDoe', 'john@example.com', 'password123', 'john.png', 150),
    ('22222222-2222-2222-2222-222222222222', 'AliceP', 'alice@example.com', 'alicepass', 'alice.png', 200),
    ('33333333-3333-3333-3333-333333333333', 'BobB', 'bob@example.com', 'bobpass', 'bob.png', 50);

/*
 Games
*/
INSERT INTO games (id, name, description, price, url,min_players,max_players)
VALUES
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', 'Super Mario', 'Classic platformer game', 29.99, 'https://example.com/mario',1,1),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'Zelda', 'Epic adventure game', 59.99, 'https://example.com/zelda',1,1),
    ('cccc3333-3333-3333-3333-cccccccccccc', 'Minecraft', 'Creative sandbox game', 19.99, 'https://example.com/minecraft',1,10),
    ('dddd4444-4444-4444-4444-dddddddddddd', 'Among Us', 'Multiplayer social deduction game', 4.99, 'https://example.com/amongus',1,5),
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Fortnite', 'Battle royale game', 0.00, 'https://example.com/fortnite',1,100);

/*
 Library Items
*/
INSERT INTO library_items (id, player_id, game_id, purchase_time, score, play_time, is_favourite)
VALUES
    ('11111111-0000-1111-0000-111111111111', '11111111-1111-1111-1111-111111111111', 'aaaa1111-1111-1111-1111-aaaaaaaaaaaa', '2025-01-01 12:00:00', '1000', 120, TRUE),
    ('22222222-0000-1111-0000-222222222222', '11111111-1111-1111-1111-111111111111', 'bbbb2222-2222-2222-2222-bbbbbbbbbbbb', '2025-02-15 15:30:00', '500', 90, FALSE),
    ('33333333-0000-1111-0000-333333333333', '22222222-2222-2222-2222-222222222222', 'cccc3333-3333-3333-3333-cccccccccccc', '2025-03-10 10:20:00', '1200', 200, TRUE),
    ('44444444-0000-1111-0000-444444444444', '33333333-3333-3333-3333-333333333333', 'dddd4444-4444-4444-4444-dddddddddddd', '2025-04-05 14:45:00', '300', 50, FALSE),
    ('54444444-0000-1111-0000-444444444445', '33333333-3333-3333-3333-333333333333', 'aaaa1111-1111-1111-1111-aaaaaaaaaaaa', '2025-05-10 13:40:00', '1100', 100, TRUE),
    ('64444444-0000-1111-0000-444444444446', '33333333-3333-3333-3333-333333333333', 'bbbb2222-2222-2222-2222-bbbbbbbbbbbb', '2025-02-10 12:25:00', '3000', 200, FALSE),
    ('55555555-0000-1111-0000-555555555555', '22222222-2222-2222-2222-222222222222', 'eeee5555-5555-5555-5555-eeeeeeeeeeee', '2025-05-01 09:15:00', '800', 100, TRUE);

INSERT INTO baskets (id, player_id)
VALUES ('22222222-0000-1111-0000-222222222200',
        '11111111-1111-1111-1111-111111111111')