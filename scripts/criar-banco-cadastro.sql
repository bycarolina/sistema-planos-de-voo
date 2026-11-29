SELECT 'CREATE DATABASE cadastro_voo OWNER pas_user'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_database WHERE datname = 'cadastro_voo'
)
\gexec