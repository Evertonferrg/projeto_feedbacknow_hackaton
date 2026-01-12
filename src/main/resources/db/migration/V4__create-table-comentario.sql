CREATE TABLE comentario (
    id BIGSERIAL PRIMARY KEY,
    post_id VARCHAR(255) NOT NULL,
    user_id VARCHAR(255),
    user_name VARCHAR(255),
    texto TEXT NOT NULL,
    sentimento VARCHAR(255) NOT NULL,
    probabilidade DOUBLE PRECISION,
    origem VARCHAR(255),
    criado_em TIMESTAMP
);

-- Tabela auxiliar para a lista de topFeatures (@ElementCollection)
CREATE TABLE comentario_top_features (
    comentario_id BIGINT NOT NULL,
    top_feature VARCHAR(255),
    CONSTRAINT fk_comentario_features FOREIGN KEY (comentario_id) REFERENCES comentario (id)
);