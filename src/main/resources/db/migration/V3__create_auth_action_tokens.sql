CREATE TABLE auth_action_tokens (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID NOT NULL,

    token_hash VARCHAR(64) NOT NULL UNIQUE,

    token_type VARCHAR(30) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    expires_at TIMESTAMPTZ NOT NULL,

    consumed_at TIMESTAMPTZ,

    revoked_at TIMESTAMPTZ,

    CONSTRAINT fk_auth_action_tokens_user
        FOREIGN KEY (user_id)
        REFERENCES auth_users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_auth_action_tokens_type
        CHECK (token_type IN (
            'EMAIL_VERIFICATION',
            'PASSWORD_RESET',
            'ACCOUNT_REACTIVATION'
        ))
);

CREATE UNIQUE INDEX uq_auth_action_tokens_active
    ON auth_action_tokens(user_id, token_type)
    WHERE consumed_at IS NULL
      AND revoked_at IS NULL;

CREATE INDEX idx_auth_action_tokens_user_id
    ON auth_action_tokens(user_id);