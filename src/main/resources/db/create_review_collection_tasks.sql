CREATE TABLE review_collection_tasks (
                                         app_id INT NOT NULL,
                                         status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
                                         attempt_count INT NOT NULL DEFAULT 0,
                                         last_attempt_at DATETIME(6) NULL,
                                         next_attempt_at DATETIME(6) NULL,
                                         last_error VARCHAR(1000) NULL,
                                         PRIMARY KEY (app_id),
                                         INDEX idx_review_tasks_due (
        status,
        next_attempt_at,
        app_id
    )
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_0900_ai_ci;