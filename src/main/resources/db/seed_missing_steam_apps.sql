INSERT INTO steam_apps (app_id, name)
VALUES
    (271590, 'Grand Theft Auto V Legacy'),
    (252950, 'Rocket League®'),
    (1281930, 'tModLoader')
    AS incoming
ON DUPLICATE KEY UPDATE
                     name = incoming.name;