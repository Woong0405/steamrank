CREATE TABLE steam_apps (
                            app_id INT NOT NULL,
                            name VARCHAR(500) NOT NULL,
                            PRIMARY KEY (app_id)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;