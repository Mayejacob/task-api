CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT uuidv7(),

    name VARCHAR(100) NOT NULL,

    description TEXT,

    status VARCHAR(30) NOT NULL,

    start_date DATE,

    end_date DATE,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);