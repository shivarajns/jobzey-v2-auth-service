
CREATE TABLE auth_users (
    id UUID PRIMARY KEY,

    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,

    roles TEXT[] NOT NULL,

    status VARCHAR(30) NOT NULL,

    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    last_login_at TIMESTAMPTZ,
    password_changed_at TIMESTAMPTZ,
    deactivated_at TIMESTAMPTZ,

    CONSTRAINT chk_auth_users_status
        CHECK (status IN (
            'PENDING_VERIFICATION',
            'ACTIVE',
            'DISABLED',
            'DELETION_PENDING'
        )),

    CONSTRAINT chk_auth_users_roles
        CHECK (
            cardinality(roles) > 0
            AND roles <@ ARRAY['USER', 'RECRUITER', 'ADMIN']::TEXT[]
        )
);
