CREATE TABLE games (
                       app_id INT NOT NULL,
                       name VARCHAR(500) NOT NULL,
                       positive_reviews BIGINT NOT NULL,
                       negative_reviews BIGINT NOT NULL,
                       total_reviews BIGINT NOT NULL,
                       PRIMARY KEY (app_id)
) ENGINE=InnoDB;