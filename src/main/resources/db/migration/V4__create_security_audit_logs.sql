CREATE TABLE security_audit_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),

    user_id UUID,

    event_type VARCHAR(100) NOT NULL,

    ip_address INET,

    user_agent TEXT,

    session_id UUID,

    details JSONB,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    correlation_id UUID,

    CONSTRAINT fk_security_audit_logs_user
        FOREIGN KEY (user_id)
        REFERENCES auth_users(id)
        ON DELETE SET NULL
);

CREATE INDEX idx_security_audit_logs_user_id
    ON security_audit_logs(user_id);

CREATE INDEX idx_security_audit_logs_event_type
    ON security_audit_logs(event_type);

CREATE INDEX idx_security_audit_logs_created_at
    ON security_audit_logs(created_at);