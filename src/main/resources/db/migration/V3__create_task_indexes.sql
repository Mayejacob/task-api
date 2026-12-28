CREATE INDEX idx_tasks_project_id_status
    ON tasks (project_id, status);

CREATE INDEX idx_tasks_project_id_due_date
    ON tasks (project_id, due_date);