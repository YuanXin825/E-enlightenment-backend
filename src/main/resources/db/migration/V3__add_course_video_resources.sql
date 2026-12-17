CREATE TABLE course_resources (
    id UUID PRIMARY KEY,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title VARCHAR(160) NOT NULL,
    provider VARCHAR(20) NOT NULL
        CHECK (provider IN ('BILIBILI', 'DOUYIN', 'OTHER')),
    source_url TEXT NOT NULL,
    embed_url TEXT,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (course_id, sort_order)
);

CREATE INDEX idx_course_resources_course_order ON course_resources (course_id, sort_order);
