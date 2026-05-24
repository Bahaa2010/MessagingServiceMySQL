CREATE TABLE sessions (
    id varchar(255) PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    is_favorite BOOLEAN DEFAULT FALSE,
    is_deleted BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP,
    modified_at TIMESTAMP
);

create INDEX idx_sessions_user_id ON sessions(user_id);

CREATE TABLE messages (
    session_id VARCHAR(255) NOT NULL,
    message_order BIGINT NOT NULL,
    content TEXT,
    context TEXT,
    sender varchar(255) NOT NULL,
    created_at TIMESTAMP,
    PRIMARY KEY (session_id, message_order),
    CONSTRAINT fk_messages_session FOREIGN KEY (session_id) references sessions(id) ON DELETE RESTRICT
);

CREATE INDEX idx_messages_session_id ON messages(session_id);