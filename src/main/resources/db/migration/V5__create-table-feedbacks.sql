CREATE TABLE feedbacks (
    id BIGSERIAL PRIMARY KEY,
    comentario TEXT NOT NULL,          -- O Hibernate exige esse nome exato
    sentimento VARCHAR(20) NOT NULL,
    probabilidade DOUBLE PRECISION NOT NULL,
    top_features VARCHAR(255),
    origem VARCHAR(255),
    visible BOOLEAN NOT NULL DEFAULT TRUE,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em TIMESTAMP NOT NULL,
    updated_at TIMESTAMP
);

-- Como MessageEntity também é uma @Entity, ela precisa de uma tabela:
CREATE TABLE message_entity (
    comment_id VARCHAR(255) PRIMARY KEY,
    user_id VARCHAR(255),
    username VARCHAR(255),
    text VARCHAR(255),
    sentiment VARCHAR(255),
    score DOUBLE PRECISION NOT NULL
);