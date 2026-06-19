CREATE TABLE attachments (
                             id           BIGINT AUTO_INCREMENT PRIMARY KEY,
                             file_name    VARCHAR(255) NOT NULL,
                             content_type VARCHAR(100) NOT NULL,
                             file_size    BIGINT       NOT NULL,
                             file_data    BLOB         NOT NULL,
                             task_id      BIGINT       NOT NULL,
                             uploaded_at  TIMESTAMP    NOT NULL,
                             CONSTRAINT fk_attachment_task FOREIGN KEY (task_id) REFERENCES tasks(id)
);