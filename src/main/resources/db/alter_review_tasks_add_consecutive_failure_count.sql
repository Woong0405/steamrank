ALTER TABLE review_collection_tasks
    ADD COLUMN consecutive_failure_count INT NOT NULL DEFAULT 0
    AFTER attempt_count;

UPDATE review_collection_tasks
SET consecutive_failure_count =
        CASE
            WHEN status = 'FAILED' THEN attempt_count
            ELSE 0
            END;