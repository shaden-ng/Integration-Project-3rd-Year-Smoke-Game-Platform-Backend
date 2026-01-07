
/*
 Players
*/
INSERT INTO players (id, user_name, email, password, profile_picture, points)
VALUES ('1a756c7e-a404-4b59-a07b-c291d9c58c3f', 'admin', 'admin@kdg.be', 'secured', 'https://i.pinimg.com/474x/a9/05/2a/a9052afba4fca41eef48ef646bdbfd56.jpg', 100),
       ('7df360d3-6bea-41c3-bacd-50b285a107a7', 'vonak', 'vonak@kdg.be', 'vonak',
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTXYmusahT_n9EEx11BylSaq9KNdW5rpNG_lw&s', 19),
       ('8ec605f8-b724-405c-91fc-599f5e5b90b5', 'test', 'test@gmail.com', 'secured',
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTMmNXg7BoLM2DmjrQ-ruQBr7UGi_1jF3y3bw&s', 5),
       ('62174b16-912e-485f-957f-9535e3b121eb', 'sky', 'sky.leong@kdg.com', 'secured',
        'https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSMapQ7KqPCuvRURcvHj7sJ2D7YRNrryJVAQQ&s', 41),
        ('59521ebc-e124-481c-9a85-ff8a4bd088e1', 'sean', 'sean.imagbudu@student.kdg.be', 'secured', 'https://wallpapers.com/images/featured/miles-morales-bhbtlxz0ovcy8z8c.jpg', 100);


/*
 Games
*/
INSERT INTO games (id, name, description, price, url, min_players, max_players, banner_image, display_image, developer,
                   release_date, is_direct_url)
VALUES ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', 'Super Mario', 'Classic platformer game', 29.99,
        'https://example.com/mario', 1, 1, 'https://images.alphacoders.com/138/thumb-1920-1383813.webp',
        'https://images7.alphacoders.com/136/thumb-1920-1367207.jpeg', 'Nintendo', '1985-09-13', false),
       ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'Zelda', 'Epic adventure game', 59.99, 'https://example.com/zelda', 1,
        1, 'https://picfiles.alphacoders.com/549/thumb-1920-549004.png',
        'https://images4.alphacoders.com/130/thumb-1920-1307567.jpeg', 'Nintendo', '1986-02-21', false),
       ('cccc3333-3333-3333-3333-cccccccccccc', 'Minecraft', 'Creative sandbox game', 19.99,
        'https://example.com/minecraft', 1, 10, 'https://images2.alphacoders.com/135/thumb-1920-1353836.png',
        'https://images5.alphacoders.com/752/thumb-1920-752070.jpg', 'Mojang', '2011-11-18', false),
       ('dddd4444-4444-4444-4444-dddddddddddd', 'Among Us', 'Multiplayer social deduction game', 4.99,
        'https://example.com/amongus', 1, 5, 'https://images5.alphacoders.com/110/thumb-1920-1104367.jpg',
        'https://w0.peakpx.com/wallpaper/383/807/HD-wallpaper-among-us-amoung-us-space-killing-game-twitch.jpg',
        'InnerSloth', '2018-06-15', false),
       ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Fortnite', 'Battle royale game', 0.00, 'https://example.com/fortnite',
        1, 100, 'https://images6.alphacoders.com/903/thumb-1920-903573.jpg',
        'https://images7.alphacoders.com/903/thumb-1920-903591.png', 'Epic Games', '2017-07-25', false);


/*
 Game Screenshots
*/
INSERT INTO game_screenshots (game_id, screenshot_url)
VALUES
    -- mario screenshot
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa',
     'https://ichef.bbci.co.uk/news/1024/cpsprodpb/F98B/production/_99838836_mario976.jpg.webp'),
    -- zelda screenshots
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'https://i.imgur.com/HYDBWPC.jpeg'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
     'https://gamingbolt.com/wp-content/uploads/2014/06/WiiU_Zelda_scrn01_E3-1024x576.jpg'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
     'https://www.rpgfan.com/wp-content/uploads/2020/07/The-Legend-of-Zelda-Breath-of-the-Wild-Screenshot-122.jpg'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
     'https://www.videogameschronicle.com/files/2023/02/TLOZ_TearsOfTheKingdom_scrn_18-1440x810.jpg'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
     'https://www.rpgfan.com/wp-content/uploads/2020/07/The-Legend-of-Zelda-Breath-of-the-Wild-Screenshot-121.jpg'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
     'https://www.rpgfan.com/wp-content/uploads/2020/07/The-Legend-of-Zelda-Breath-of-the-Wild-Screenshot-119.jpg');

/*
Library Items
*/

INSERT INTO library_items (id, player_id, game_id, purchase_time, score, play_time, is_favourite, main_image)

-- test user gets TTT
SELECT '88444444-0000-1111-0000-444444444488'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       '550e8400-e29b-41d4-a716-446655440000'::uuid, -- TTT game ID
       TIMESTAMP '2025-01-15 10:00:00',
       '0',
       0,
       TRUE,
       'https://m.media-amazon.com/images/I/81t1JR00lDL.png'

-- sean gets TTT
UNION ALL
SELECT '99444444-1111-0000-1111-444444888899'::uuid,
       '59521ebc-e124-481c-9a85-ff8a4bd088e1'::uuid,
       '550e8400-e29b-41d4-a716-446655440000'::uuid, -- TTT game ID
       TIMESTAMP '2025-01-15 10:00:00',
       '0',
       0,
       TRUE,
       'https://m.media-amazon.com/images/I/81t1JR00lDL.png'


-- vonak user gets TTT
UNION ALL
SELECT '88444444-1111-0000-1111-444444888888'::uuid,
       '7df360d3-6bea-41c3-bacd-50b285a107a7'::uuid,
       '550e8400-e29b-41d4-a716-446655440000'::uuid, -- TTT game ID
       TIMESTAMP '2025-01-15 10:00:00',
       '0',
       0,
       TRUE,
       'https://m.media-amazon.com/images/I/81t1JR00lDL.png'

-- vonak user gets reversi
UNION ALL
SELECT '88444444-0000-1111-1111-444444888888'::uuid,
       '7df360d3-6bea-41c3-bacd-50b285a107a7'::uuid,
       'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, -- Reversi game ID
       TIMESTAMP '2025-01-15 10:00:00',
       '0',
       0,
       TRUE,
       'https://plays.org/screenshots/play-reversi-number-of-players.png'

-- sean user gets reversi
UNION ALL SELECT '00444444-0000-1111-1111-444444888800'::uuid,
                 '59521ebc-e124-481c-9a85-ff8a4bd088e1'::uuid,
                 'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, -- Reversi game ID
                 TIMESTAMP '2025-01-20 00:00:00', '0', 0, TRUE,
                 'https://plays.org/screenshots/play-reversi-number-of-players.png'


-- test user gets reversi
UNION ALL
SELECT '88444444-0000-0000-0011-444444888888'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       'aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa'::uuid, -- Reversi Game ID
       TIMESTAMP '2025-01-15 10:00:00',
       '0',
       0,
       TRUE,
       'https://plays.org/screenshots/play-reversi-number-of-players.png'
UNION ALL
SELECT '22222222-0000-1111-0000-222222222222'::uuid,
       '7df360d3-6bea-41c3-bacd-50b285a107a7'::uuid,
       'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'::uuid,
       TIMESTAMP '2025-02-15 15:30:00',
       '500',
       90,
       FALSE,
       'https://static.posters.cz/image/1300/toiles-the-legend-of-zelda-breath-of-the-wild-sunset-i111061.jpg'
UNION ALL
SELECT '33333333-0000-1111-0000-333333333333'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       'cccc3333-3333-3333-3333-cccccccccccc'::uuid,
       TIMESTAMP '2025-03-10 10:20:00',
       '1200',
       200,
       TRUE,
       g.display_image
FROM games g
WHERE g.id = 'cccc3333-3333-3333-3333-cccccccccccc'::uuid

UNION ALL
SELECT '44444444-0000-1111-0000-444444444444'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       'dddd4444-4444-4444-4444-dddddddddddd'::uuid,
       TIMESTAMP '2025-04-05 14:45:00',
       '300',
       50,
       FALSE,
       g.display_image
FROM games g
WHERE g.id = 'dddd4444-4444-4444-4444-dddddddddddd'::uuid
UNION ALL
SELECT '54444444-0000-1111-0000-444444444445'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       'aaaa1111-1111-1111-1111-aaaaaaaaaaaa'::uuid,
       TIMESTAMP '2025-05-10 13:40:00',
       '1100',
       100,
       TRUE,
       'https://i0.wp.com/www.3wallpapers.fr/wp-content/uploads/2013/02/Mario-and-Friends-3Wallpapers-iPhone-5.jpg?ssl=1'
UNION ALL
SELECT '64444444-0000-1111-0000-444444444446'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'::uuid,
       TIMESTAMP '2025-02-10 12:25:00',
       '3000',
       200,
       FALSE,
       'https://static.posters.cz/image/1300/toiles-the-legend-of-zelda-breath-of-the-wild-sunset-i111061.jpg'

UNION ALL
SELECT '43444444-0000-1111-0000-444444444434'::uuid,
       '1a756c7e-a404-4b59-a07b-c291d9c58c3f'::uuid,
       'dddd4444-4444-4444-4444-dddddddddddd'::uuid,
       TIMESTAMP '2025-04-05 14:45:00',
       '300',
       50,
       FALSE,
       g.display_image
FROM games g
WHERE g.id = 'dddd4444-4444-4444-4444-dddddddddddd'::uuid
UNION ALL
SELECT '55444444-0000-1111-0000-444444444455'::uuid,
       '1a756c7e-a404-4b59-a07b-c291d9c58c3f'::uuid,
       'aaaa1111-1111-1111-1111-aaaaaaaaaaaa'::uuid,
       TIMESTAMP '2025-05-10 13:40:00',
       '1100',
       100,
       TRUE,
       'https://i0.wp.com/www.3wallpapers.fr/wp-content/uploads/2013/02/Mario-and-Friends-3Wallpapers-iPhone-5.jpg?ssl=1'
UNION ALL
SELECT '66444444-0000-1111-0000-444444444466'::uuid,
       '1a756c7e-a404-4b59-a07b-c291d9c58c3f'::uuid,
       'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'::uuid,
       TIMESTAMP '2025-02-10 12:25:00',
       '3000',
       200,
       FALSE,
       'https://static.posters.cz/image/1300/toiles-the-legend-of-zelda-breath-of-the-wild-sunset-i111061.jpg'
UNION ALL
SELECT '86444444-0000-1111-0000-444444444468'::uuid,
       '1a756c7e-a404-4b59-a07b-c291d9c58c3f'::uuid,
       'eeee5555-5555-5555-5555-eeeeeeeeeeee'::uuid,
       TIMESTAMP '2025-02-10 12:25:00',
       '3002',
       0,
       FALSE,
       'https://cms-assets.unrealengine.com/cm6l5gfpm05kr07my04cqgy2x/cmiyqyj665uz207ojo1hsaapw'

UNION ALL
SELECT '55555555-0000-1111-0000-555555555555'::uuid,
       '8ec605f8-b724-405c-91fc-599f5e5b90b5'::uuid,
       'eeee5555-5555-5555-5555-eeeeeeeeeeee'::uuid,
       TIMESTAMP '2025-05-01 09:15:00',
       '800',
       100,
       TRUE,
       g.display_image
FROM games g
WHERE g.id = 'eeee5555-5555-5555-5555-eeeeeeeeeeee'::uuid;

/*
 Chess to vonak and sean libraries
*/
INSERT INTO library_items (id, player_id, game_id, purchase_time, score, play_time, is_favourite, main_image)
VALUES
    ('99990001-0000-1111-0000-999999999901'::uuid, '7df360d3-6bea-41c3-bacd-50b285a107a7'::uuid, '8496c496-a884-48ed-9bb3-7c3aa50fb8ca'::uuid, NOW(), 0, 0, TRUE, 'https://images.pexels.com/photos/163427/chess-figure-game-play-163427.jpeg'),
    ('99990002-0000-1111-0000-999999999902'::uuid, '59521ebc-e124-481c-9a85-ff8a4bd088e1'::uuid, '8496c496-a884-48ed-9bb3-7c3aa50fb8ca'::uuid, NOW(), 0, 0, TRUE, 'https://images.pexels.com/photos/163427/chess-figure-game-play-163427.jpeg');

INSERT INTO library_items (
    id,
    player_id,
    game_id,
    purchase_time,
    score,
    play_time,
    is_favourite,
    main_image
)
SELECT
    gen_random_uuid(),
    '59521ebc-e124-481c-9a85-ff8a4bd088e1'::uuid,
    g.id,
    NOW(),
    0,
    0,
    TRUE,
    CASE
        WHEN g.id = 'aaaa1111-1111-1111-1111-aaaaaaaaaaaa'
            THEN 'https://i0.wp.com/www.3wallpapers.fr/wp-content/uploads/2013/02/Mario-and-Friends-3Wallpapers-iPhone-5.jpg?ssl=1'
        WHEN g.id = 'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'
            THEN 'https://static.posters.cz/image/1300/toiles-the-legend-of-zelda-breath-of-the-wild-sunset-i111061.jpg'
        WHEN g.id = 'eeee5555-5555-5555-5555-eeeeeeeeeeee'
            THEN 'https://cms-assets.unrealengine.com/cm6l5gfpm05kr07my04cqgy2x/cmiyqyj665uz207ojo1hsaapw'
        END AS main_image
FROM games g
WHERE g.id NOT IN (
                   'cccc3333-3333-3333-3333-cccccccccccc',
                   'dddd4444-4444-4444-4444-dddddddddddd'
    )
  AND NOT EXISTS (
    SELECT 1
    FROM library_items li
    WHERE li.player_id = '59521ebc-e124-481c-9a85-ff8a4bd088e1'::uuid
      AND li.game_id = g.id
);


INSERT INTO library_item_screenshots (library_item_id, screenshot_url)
SELECT
    li.id AS library_item_id,
    gs.screenshot_url
FROM library_items li
         JOIN game_screenshots gs
              ON gs.game_id = li.game_id
WHERE li.player_id = '59521ebc-e124-481c-9a85-ff8a4bd088e1'::uuid
  AND li.game_id IN (
                     'aaaa1111-1111-1111-1111-aaaaaaaaaaaa',
                     'bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
                     'eeee5555-5555-5555-5555-eeeeeeeeeeee'
    )
  AND NOT EXISTS (
    SELECT 1
    FROM library_item_screenshots lis
    WHERE lis.library_item_id = li.id
      AND lis.screenshot_url = gs.screenshot_url
);



INSERT INTO library_item_screenshots (library_item_id, screenshot_url)

-- more random user's library item screenshot
SELECT '22222222-0000-1111-0000-222222222222'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'::uuid
UNION ALL
SELECT '33333333-0000-1111-0000-333333333333'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'cccc3333-3333-3333-3333-cccccccccccc'::uuid
UNION ALL
SELECT '44444444-0000-1111-0000-444444444444'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'dddd4444-4444-4444-4444-dddddddddddd'::uuid
UNION ALL
SELECT '54444444-0000-1111-0000-444444444445'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'aaaa1111-1111-1111-1111-aaaaaaaaaaaa'::uuid
-- a random_user's Zelda library item screenshots
UNION ALL
SELECT '64444444-0000-1111-0000-444444444446'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'::uuid
-- another random_user's library item screenshot
UNION ALL
SELECT '55555555-0000-1111-0000-555555555555'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'eeee5555-5555-5555-5555-eeeeeeeeeeee'::uuid
--admin_user--
UNION ALL
SELECT '66444444-0000-1111-0000-444444444466'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'bbbb2222-2222-2222-2222-bbbbbbbbbbbb'::uuid
UNION ALL
SELECT '43444444-0000-1111-0000-444444444434'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'dddd4444-4444-4444-4444-dddddddddddd'::uuid
UNION ALL
SELECT '55444444-0000-1111-0000-444444444455'::uuid, gs.screenshot_url
FROM game_screenshots gs
WHERE gs.game_id = 'aaaa1111-1111-1111-1111-aaaaaaaaaaaa'::uuid;

INSERT INTO baskets (id, player_id)
VALUES ('22222222-0000-1111-0000-222222222200',
        '8ec605f8-b724-405c-91fc-599f5e5b90b5');

/*
 Game Features
*/
INSERT INTO game_features (game_id, feature)
VALUES
    -- Super Mario
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', 'Classic platforming'),
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', 'Single-player gameplay'),
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', 'Iconic characters'),

    -- Zelda
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'Open-world exploration'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'Puzzle-solving'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'Epic storyline'),

    -- Minecraft
    ('cccc3333-3333-3333-3333-cccccccccccc', 'Sandbox gameplay'),
    ('cccc3333-3333-3333-3333-cccccccccccc', 'Multiplayer support'),
    ('cccc3333-3333-3333-3333-cccccccccccc', 'Creative and survival modes'),

    -- Among Us
    ('dddd4444-4444-4444-4444-dddddddddddd', 'Social deduction'),
    ('dddd4444-4444-4444-4444-dddddddddddd', 'Online multiplayer'),
    ('dddd4444-4444-4444-4444-dddddddddddd', 'Voice chat friendly'),

    -- Fortnite
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Battle royale'),
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Cross-platform play'),
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Regular live events');


/*
 Game Requirements
*/
INSERT INTO game_requirements (game_id, requirement)
VALUES
    -- Super Mario
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', 'Nintendo-compatible controller'),
    ('aaaa1111-1111-1111-1111-aaaaaaaaaaaa', '2 GB RAM'),

    -- Zelda
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', '4 GB RAM'),
    ('bbbb2222-2222-2222-2222-bbbbbbbbbbbb', 'Dedicated GPU recommended'),

    -- Minecraft
    ('cccc3333-3333-3333-3333-cccccccccccc', 'Java Runtime Environment'),
    ('cccc3333-3333-3333-3333-cccccccccccc', '4 GB RAM minimum'),

    -- Among Us
    ('dddd4444-4444-4444-4444-dddddddddddd', 'Internet connection'),
    ('dddd4444-4444-4444-4444-dddddddddddd', '2 GB RAM'),

    -- Fortnite
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Windows 10 / Console / Mobile'),
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', '8 GB RAM recommended'),
    ('eeee5555-5555-5555-5555-eeeeeeeeeeee', 'Stable internet connection');
/*
 Player Achievements
*/
INSERT INTO player_achievements (id, player_id, achievement_id, unlocked_at)
VALUES
    -- JohnDoe achievements
    ('bbbb0001-0001-0001-0001-bbbbbbbbbb01', '11111111-1111-1111-1111-111111111111',
     'aaaa0001-0001-0001-0001-aaaaaaaaa001', TIMESTAMP '2025-01-15 10:30:00'),
    ('bbbb0002-0002-0002-0002-bbbbbbbbbb02', '11111111-1111-1111-1111-111111111111',
     'aaaa0002-0002-0002-0002-aaaaaaaaa002', TIMESTAMP '2025-01-20 14:15:00'),

    -- AliceP achievements
    ('bbbb0003-0003-0003-0003-bbbbbbbbbb03', '22222222-2222-2222-2222-222222222222',
     'aaaa0001-0001-0001-0001-aaaaaaaaa001', TIMESTAMP '2025-01-10 09:00:00'),
    ('bbbb0004-0004-0004-0004-bbbbbbbbbb04', '22222222-2222-2222-2222-222222222222',
     'aaaa0003-0003-0003-0003-aaaaaaaaa003', TIMESTAMP '2025-01-22 16:45:00'),
    ('bbbb0005-0005-0005-0005-bbbbbbbbbb05', '22222222-2222-2222-2222-222222222222',
     'aaaa0005-0005-0005-0005-aaaaaaaaa005', TIMESTAMP '2025-02-01 11:20:00'),

    -- Admin achievements
    ('bbbb0006-0006-0006-0006-bbbbbbbbbb06', '1a756c7e-a404-4b59-a07b-c291d9c58c3f',
     'aaaa0001-0001-0001-0001-aaaaaaaaa001', TIMESTAMP '2025-01-05 08:00:00'),
    ('bbbb0007-0007-0007-0007-bbbbbbbbbb07', '1a756c7e-a404-4b59-a07b-c291d9c58c3f',
     'aaaa0002-0002-0002-0002-aaaaaaaaa002', TIMESTAMP '2025-01-12 12:30:00'),
    ('bbbb0008-0008-0008-0008-bbbbbbbbbb08', '1a756c7e-a404-4b59-a07b-c291d9c58c3f',
     'aaaa0006-0006-0006-0006-aaaaaaaaa006', TIMESTAMP '2025-01-25 15:00:00'),
    ('bbbb0009-0009-0009-0009-bbbbbbbbbb09', '1a756c7e-a404-4b59-a07b-c291d9c58c3f',
     'aaaa0007-0007-0007-0007-aaaaaaaaa007', TIMESTAMP '2025-01-26 00:00:00');

/*
 Notifications
*/

INSERT INTO notifications (id,
                           recipient_id,
                           sender_Id,
                           title,
                           description,
                           type,
                           is_read,
                           created_at)
VALUES
-- New achievement (unread)
('00000001-0000-0000-0000-000000000001',
 '8ec605f8-b724-405c-91fc-599f5e5b90b5',
 null,
 'Achievement unlocked!',
 'You unlocked the \"First Steps\" achievement.',
 'NEW_ACHIEVEMENT',
 FALSE,
 NOW() - INTERVAL '5 minutes'),

-- Friend request (unread)
('00000002-0000-0000-0000-000000000002',
 '8ec605f8-b724-405c-91fc-599f5e5b90b5',
 '12344321-1234-1234-1234-123432148152',
 'New friend request',
 'vonak sent you a friend request.',
 'FRIEND_REQUEST_SENT',
 FALSE,
 NOW() - INTERVAL '1 hour'),

-- Purchase confirmation (read)
('00000003-0000-0000-0000-000000000003',
 '8ec605f8-b724-405c-91fc-599f5e5b90b5',
 null,
 'Purchase successful',
 'You purchased Minecraft.',
 'PURCHASE_CONFIRMATION',
 TRUE,
 NOW() - INTERVAL '2 days'),

-- Turn change (read)
('00000004-0000-0000-0000-000000000004',
 '8ec605f8-b724-405c-91fc-599f5e5b90b5',
 null,
 'Your turn!',
 'It is your turn in Tic-Tac-Toe.',
 'TURN_CHANGE',
 TRUE,
 NOW() - INTERVAL '3 days');

/*
 Achievements
*/
INSERT INTO achievements (
    id,
    game_id,
    name,
    description,
    icon_url,
    points_reward,
    criteria_type,
    criteria_config,
    requires_progress
)
VALUES
    -- Super Mario
    (
        'aaaa0001-0001-0001-0001-aaaaaaaaa001',
        'aaaa1111-1111-1111-1111-aaaaaaaaaaaa',
        'First Steps',
        'Complete your first level in Super Mario',
        'https://example.com/icons/mario-steps.png',
        10,
        'WIN_COUNT',
        '{"targetWinCount": 1}',
        true
    ),

    -- Zelda
    (
        'aaaa0003-0003-0003-0003-aaaaaaaaa003',
        'bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
        'Victory!',
        'Defeat your first boss in Zelda',
        'https://12dimension.wordpress.com/wp-content/uploads/2020/05/botw-link-vs-lynel-2.jpg?w=1106&h=463',
        15,
        'WIN_COUNT',
        '{"targetWinCount": 1}',
        true
    ),
    (
        'aaaa0007-0007-0007-0007-aaaaaaaaa007',
        'bbbb2222-2222-2222-2222-bbbbbbbbbbbb',
        'Game Master',
        'Complete the main quest in Zelda',
        'https://static0.polygonimages.com/wordpress/wp-content/uploads/2025/04/NintendoSwitch2_ZeldaBotWNintendoSwitch2Edition_SCRN_12.png?w=1600&h=900&fit=crop',
        100,
        'WIN_COUNT',
        '{"targetWinCount": 1}',
        true
    ),

    -- Minecraft
    (
        'aaaa0002-0002-0002-0002-aaaaaaaaa002',
        'cccc3333-3333-3333-3333-cccccccccccc',
        'Game Collector',
        'Mine 1000 blocks in Minecraft',
        'https://example.com/icons/minecraft-mine.png',
        25,
        'MOVE_COUNT',
        '{"targetMoveCount": 1000}',
        true
    ),
    (
        'aaaa0006-0006-0006-0006-aaaaaaaaa006',
        'cccc3333-3333-3333-3333-cccccccccccc',
        'High Scorer',
        'Build a structure at the height limit',
        'https://example.com/icons/high-score.png',
        30,
        'CUSTOM_PATTERN',
        '{"condition": "HEIGHT_LIMIT"}',
        false
    ),

    -- Among Us
    (
        'aaaa0004-0004-0004-0004-aaaaaaaaa004',
        'dddd4444-4444-4444-4444-dddddddddddd',
        'Social Butterfly',
        'Complete all tasks as a crewmate',
        'https://example.com/icons/social.png',
        20,
        'CUSTOM_PATTERN',
        '{"role": "CREWMATE", "tasksCompleted": true}',
        false
    ),

    -- Fortnite
    (
        'aaaa0005-0005-0005-0005-aaaaaaaaa005',
        'eeee5555-5555-5555-5555-eeeeeeeeeeee',
        'Marathon Gamer',
        'Survive until the final circle 10 times',
        'https://example.com/icons/marathon.png',
        50,
        'WIN_COUNT',
        '{"targetWinCount": 10}',
        true
    );
