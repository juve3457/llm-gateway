CREATE TABLE tenants (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    api_key VARCHAR(128) NOT NULL UNIQUE,
    rpm_limit INT NOT NULL,
    daily_budget_usd NUMERIC(10, 4) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE semantic_cache_entries (
    id BIGSERIAL PRIMARY KEY,
    prompt_text TEXT NOT NULL,
    embedding_json TEXT NOT NULL,
    response_text TEXT NOT NULL,
    model_used VARCHAR(100) NOT NULL,
    prompt_tokens INT NOT NULL,
    completion_tokens INT NOT NULL,
    hit_count INT NOT NULL DEFAULT 0,
    expires_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE gateway_requests (
    id BIGSERIAL PRIMARY KEY,
    tenant_id BIGINT NOT NULL REFERENCES tenants(id) ON DELETE CASCADE,
    prompt_text TEXT NOT NULL,
    model_requested VARCHAR(100) NOT NULL,
    model_used VARCHAR(100) NOT NULL,
    cache_status VARCHAR(20) NOT NULL,
    similarity_score DOUBLE PRECISION,
    fallback_used BOOLEAN NOT NULL DEFAULT FALSE,
    prompt_tokens INT NOT NULL,
    completion_tokens INT NOT NULL,
    estimated_cost_usd NUMERIC(10, 6) NOT NULL,
    saved_cost_usd NUMERIC(10, 6) NOT NULL,
    latency_ms BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT gateway_requests_cache_status_check
        CHECK (cache_status IN ('HIT', 'MISS'))
);
