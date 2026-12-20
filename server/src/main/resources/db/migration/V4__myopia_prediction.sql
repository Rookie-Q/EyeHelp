-- 近视预测记录：服务端根据初始年龄、初始度数、干预手段与用眼习惯推算年度进展
CREATE TABLE myopia_predictions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    initial_age INT NOT NULL,
    initial_degree INT NOT NULL,
    intervention VARCHAR(32) NOT NULL,
    habit_level VARCHAR(16) NOT NULL,
    annual_progression INT NOT NULL,
    predicted_degree_next_year INT NOT NULL,
    predicted_degree_at18 INT NOT NULL,
    risk_level VARCHAR(8) NOT NULL,
    baseline_series TEXT NOT NULL,
    predicted_series TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_myopia_predictions_user_created ON myopia_predictions (user_id, created_at DESC);
