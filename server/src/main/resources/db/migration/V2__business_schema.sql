-- 业务表：视力记录、预约、消息、反馈、打卡、内容

CREATE TABLE vision_records (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    measured_at TIMESTAMPTZ NOT NULL,
    visual_acuity_left DOUBLE PRECISION NOT NULL,
    visual_acuity_right DOUBLE PRECISION NOT NULL,
    corrected_vision_left DOUBLE PRECISION,
    corrected_vision_right DOUBLE PRECISION,
    axial_length_left DOUBLE PRECISION,
    axial_length_right DOUBLE PRECISION,
    intraocular_pressure_left DOUBLE PRECISION,
    intraocular_pressure_right DOUBLE PRECISION,
    source VARCHAR(20) NOT NULL DEFAULT 'MANUAL',
    note VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_vision_records_user_measured ON vision_records(user_id, measured_at DESC);

CREATE TABLE appointments (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    location VARCHAR(120) NOT NULL,
    hospital VARCHAR(120) NOT NULL,
    physician VARCHAR(60) NOT NULL,
    type VARCHAR(40) NOT NULL,
    contact_number VARCHAR(30) NOT NULL,
    family_member VARCHAR(40) NOT NULL,
    note VARCHAR(500),
    scheduled_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    idempotency_key VARCHAR(64),
    cancel_reason VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_appointments_user_scheduled ON appointments(user_id, scheduled_at DESC);
CREATE INDEX idx_appointments_status ON appointments(status);
CREATE UNIQUE INDEX uq_appointments_idempotency
    ON appointments(user_id, idempotency_key)
    WHERE idempotency_key IS NOT NULL;

CREATE TABLE messages (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(40) NOT NULL,
    title VARCHAR(120) NOT NULL,
    content TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    read_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_messages_user_created ON messages(user_id, created_at DESC);

CREATE TABLE feedback (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    type VARCHAR(20) NOT NULL,
    content VARCHAR(1000) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    reply TEXT,
    handled_by BIGINT REFERENCES managers(id) ON DELETE SET NULL,
    handled_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_feedback_status_created ON feedback(status, created_at DESC);

CREATE TABLE clock_in_tasks (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    title VARCHAR(120) NOT NULL,
    description VARCHAR(500),
    target_minutes INTEGER NOT NULL DEFAULT 10,
    reminder_time VARCHAR(5),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_clock_in_tasks_user ON clock_in_tasks(user_id);

CREATE TABLE clock_in_records (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    task_id BIGINT NOT NULL REFERENCES clock_in_tasks(id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    duration_minutes INTEGER NOT NULL,
    completed_at TIMESTAMPTZ NOT NULL,
    note VARCHAR(200),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_clock_in_records_user_completed ON clock_in_records(user_id, completed_at DESC);

CREATE TABLE articles (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(160) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    content TEXT NOT NULL,
    cover_url VARCHAR(300),
    category VARCHAR(40),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    published_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_articles_status_published ON articles(status, published_at DESC);

CREATE TABLE prescriptions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    effect VARCHAR(500) NOT NULL,
    component TEXT NOT NULL,
    usage_text VARCHAR(500) NOT NULL,
    dosage VARCHAR(120),
    fit_people VARCHAR(200),
    note VARCHAR(500),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE vision_standards (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type VARCHAR(40) NOT NULL,
    title VARCHAR(160) NOT NULL,
    content TEXT NOT NULL,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
