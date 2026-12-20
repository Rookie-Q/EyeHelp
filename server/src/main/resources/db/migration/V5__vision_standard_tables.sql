-- 视力标准静态表格：表头与行数据以 JSON 文本保存，供客户端按 code 取用
CREATE TABLE vision_standard_tables (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code VARCHAR(40) NOT NULL UNIQUE,
    title VARCHAR(160) NOT NULL,
    headers TEXT NOT NULL,
    rows TEXT NOT NULL,
    sort_order INT NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
