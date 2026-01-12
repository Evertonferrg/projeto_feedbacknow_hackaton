INSERT INTO roles (name) VALUES ('ROLE_ADMIN') ON CONFLICT (name) DO NOTHING;
INSERT INTO roles (name) VALUES ('ROLE_USER') ON CONFLICT (name) DO NOTHING;

-- 2. Inserir o utilizador Admin
-- A password 'admin123' em BCrypt é: $2a$10$8.UnVuG9HHgffUDAlk8qfOuVGkqRzgVymGe07xd00DMxs.TVuHOn2
-- Se quiser mudar a password depois, o Spring Security cuidará disso.
INSERT INTO users (username, password, enabled)
VALUES ('admin', '$2a$10$3SkqDP06NHnWUGDyvdm2Xe0EdEkf4zIUzMLe2tAxWY/HUGzeaUzhW', true)
ON CONFLICT (username) DO NOTHING;

-- 3. Associar o utilizador admin à Role ADMIN
INSERT INTO user_roles (user_id, role_id)
SELECT u.id, r.id
FROM users u, roles r
WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN'
ON CONFLICT DO NOTHING;