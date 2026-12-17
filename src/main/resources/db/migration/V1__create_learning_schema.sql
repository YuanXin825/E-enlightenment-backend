CREATE TABLE parent_accounts (
    id UUID PRIMARY KEY,
    email VARCHAR(320) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(80) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_login_at TIMESTAMPTZ
);

CREATE TABLE learners (
    id UUID PRIMARY KEY,
    nickname VARCHAR(60) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE subjects (
    id UUID PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    name VARCHAR(80) NOT NULL,
    description VARCHAR(500) NOT NULL DEFAULT '',
    sort_order INTEGER NOT NULL DEFAULT 0,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO subjects (id, code, name, sort_order) VALUES
    ('a57d4d0c-3870-4ea4-a000-000000000001', 'ENGLISH', '英语', 10),
    ('a57d4d0c-3870-4ea4-a000-000000000002', 'MATHEMATICS', '数学', 20),
    ('a57d4d0c-3870-4ea4-a000-000000000003', 'SCIENCE', '科学', 30),
    ('a57d4d0c-3870-4ea4-a000-000000000004', 'GENERAL_KNOWLEDGE', '通识', 40);

CREATE TABLE courses (
    id UUID PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    subject_id UUID NOT NULL REFERENCES subjects(id),
    stage VARCHAR(60) NOT NULL,
    description VARCHAR(1000) NOT NULL DEFAULT '',
    icon VARCHAR(32) NOT NULL DEFAULT '📚',
    theme VARCHAR(24) NOT NULL DEFAULT 'green',
    cover_url TEXT,
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    sort_order INTEGER NOT NULL DEFAULT 0,
    published_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_courses_published_order
    ON courses (sort_order, created_at DESC) WHERE status = 'PUBLISHED';
CREATE INDEX idx_courses_subject_status ON courses (subject_id, status, sort_order);

CREATE TABLE lessons (
    id UUID PRIMARY KEY,
    course_id UUID NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    title VARCHAR(120) NOT NULL,
    summary VARCHAR(1000) NOT NULL DEFAULT '',
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'PUBLISHED', 'ARCHIVED')),
    sort_order INTEGER NOT NULL DEFAULT 0,
    duration_minutes INTEGER NOT NULL DEFAULT 0 CHECK (duration_minutes >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (course_id, sort_order)
);

CREATE INDEX idx_lessons_course_status_order ON lessons (course_id, status, sort_order);

CREATE TABLE learning_resources (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    title VARCHAR(160) NOT NULL,
    resource_type VARCHAR(20) NOT NULL
        CHECK (resource_type IN ('VIDEO', 'AUDIO', 'IMAGE', 'ARTICLE', 'EXTERNAL_LINK')),
    provider VARCHAR(20) NOT NULL DEFAULT 'OTHER'
        CHECK (provider IN ('BILIBILI', 'DOUYIN', 'YOUTUBE', 'SELF_HOSTED', 'OTHER')),
    source_url TEXT NOT NULL,
    embed_url TEXT,
    duration_seconds INTEGER CHECK (duration_seconds IS NULL OR duration_seconds >= 0),
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (lesson_id, sort_order)
);

CREATE INDEX idx_learning_resources_lesson_order ON learning_resources (lesson_id, sort_order);

CREATE TABLE quiz_questions (
    id UUID PRIMARY KEY,
    lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    prompt VARCHAR(1000) NOT NULL,
    explanation VARCHAR(1000) NOT NULL DEFAULT '',
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (lesson_id, sort_order)
);

CREATE TABLE quiz_options (
    id UUID PRIMARY KEY,
    question_id UUID NOT NULL REFERENCES quiz_questions(id) ON DELETE CASCADE,
    option_text VARCHAR(500) NOT NULL,
    is_correct BOOLEAN NOT NULL DEFAULT FALSE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    UNIQUE (question_id, sort_order)
);

ALTER TABLE quiz_options ADD CONSTRAINT uq_quiz_options_id_question UNIQUE (id, question_id);

CREATE UNIQUE INDEX idx_quiz_one_correct_option
    ON quiz_options (question_id) WHERE is_correct = TRUE;

CREATE TABLE quiz_attempts (
    id UUID PRIMARY KEY,
    learner_id UUID NOT NULL REFERENCES learners(id) ON DELETE CASCADE,
    lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    total_questions SMALLINT NOT NULL CHECK (total_questions > 0),
    correct_answers SMALLINT NOT NULL CHECK (correct_answers BETWEEN 0 AND total_questions),
    submitted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_quiz_attempts_learner_submitted ON quiz_attempts (learner_id, submitted_at DESC);

CREATE TABLE quiz_attempt_answers (
    id UUID PRIMARY KEY,
    attempt_id UUID NOT NULL REFERENCES quiz_attempts(id) ON DELETE CASCADE,
    question_id UUID NOT NULL REFERENCES quiz_questions(id) ON DELETE CASCADE,
    selected_option_id UUID NOT NULL,
    is_correct BOOLEAN NOT NULL,
    UNIQUE (attempt_id, question_id),
    FOREIGN KEY (selected_option_id, question_id) REFERENCES quiz_options(id, question_id)
);

CREATE TABLE lesson_progress (
    id UUID PRIMARY KEY,
    learner_id UUID NOT NULL REFERENCES learners(id) ON DELETE CASCADE,
    lesson_id UUID NOT NULL REFERENCES lessons(id) ON DELETE CASCADE,
    status VARCHAR(20) NOT NULL DEFAULT 'NOT_STARTED'
        CHECK (status IN ('NOT_STARTED', 'IN_PROGRESS', 'COMPLETED')),
    progress_percent SMALLINT NOT NULL DEFAULT 0 CHECK (progress_percent BETWEEN 0 AND 100),
    started_at TIMESTAMPTZ,
    completed_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (learner_id, lesson_id)
);

CREATE INDEX idx_lesson_progress_learner_updated ON lesson_progress (learner_id, updated_at DESC);

CREATE TABLE content_versions (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    version BIGINT NOT NULL DEFAULT 1 CHECK (version > 0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO content_versions (id, version) VALUES (1, 1);
