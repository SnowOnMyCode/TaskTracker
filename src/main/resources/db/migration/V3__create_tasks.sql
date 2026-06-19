CREATE TABLE tasks (
    id          BIGINT          AUTO_INCREMENT PRIMARY KEY,
    title       VARCHAR(100)    NOT NULL,
    description VARCHAR(1000),
    status      VARCHAR(20)     NOT NULL,
    priority    VARCHAR(20)     NOT NULL,
    due_date    DATE,
    project_id  BIGINT          NOT NULL,
    assignee_id BIGINT,
    created_at  TIMESTAMP       NOT NULL,
    CONSTRAINT fk_task_project  FOREIGN KEY (project_id)  REFERENCES projects(id),
    CONSTRAINT fk_task_assignee FOREIGN KEY (assignee_id) REFERENCES users(id)
);