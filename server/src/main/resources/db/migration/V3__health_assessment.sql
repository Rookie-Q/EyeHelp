-- 健康自评结果：score 由答案中“是”的数量 × 5 计算
CREATE TABLE health_assessments (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    score INT NOT NULL,
    level VARCHAR(10) NOT NULL,
    answers TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_health_assessments_user_created ON health_assessments (user_id, created_at DESC);
