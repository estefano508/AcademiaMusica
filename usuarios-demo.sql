BEGIN;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE TABLE IF NOT EXISTS usuarios (
 username varchar(50) PRIMARY KEY, password_hash text NOT NULL,
 nombre_completo text NOT NULL, rol text NOT NULL, correo text UNIQUE, cedula text UNIQUE
);
INSERT INTO usuarios(username,password_hash,nombre_completo,rol,correo,cedula) VALUES
 ('admin',crypt('ClaveAdmin26!',gen_salt('bf',10)),'Alex Rivera','ADMIN','admin@example.org','0200000001'),
 ('secretaria',crypt('ClaveMusic26!',gen_salt('bf',10)),'Mia Sol','SECRETARIA','mia@example.org','0200000002')
 ON CONFLICT DO NOTHING;
COMMIT;
