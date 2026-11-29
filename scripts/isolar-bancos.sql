\set ON_ERROR_STOP on

\connect postgres

SELECT 'CREATE ROLE gestao_user LOGIN PASSWORD ''gestao_password'''
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles WHERE rolname = 'gestao_user'
)
\gexec

SELECT 'CREATE ROLE cadastro_user LOGIN PASSWORD ''cadastro_password'''
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles WHERE rolname = 'cadastro_user'
)
\gexec

SELECT 'CREATE DATABASE cadastro_voo OWNER cadastro_user'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_database WHERE datname = 'cadastro_voo'
)
\gexec

ALTER DATABASE planos_voo OWNER TO gestao_user;
ALTER DATABASE cadastro_voo OWNER TO cadastro_user;

REVOKE ALL ON DATABASE planos_voo FROM PUBLIC;
REVOKE ALL ON DATABASE cadastro_voo FROM PUBLIC;

GRANT CONNECT ON DATABASE planos_voo TO gestao_user;
GRANT CONNECT ON DATABASE cadastro_voo TO cadastro_user;

\connect planos_voo

SELECT format(
    'ALTER TABLE %I.%I OWNER TO gestao_user',
    schemaname, tablename
)
FROM pg_tables
WHERE schemaname = 'public'
\gexec

GRANT USAGE, CREATE ON SCHEMA public TO gestao_user;

\connect cadastro_voo

SELECT format(
    'ALTER TABLE %I.%I OWNER TO cadastro_user',
    schemaname, tablename
)
FROM pg_tables
WHERE schemaname = 'public'
\gexec

GRANT USAGE, CREATE ON SCHEMA public TO cadastro_user;

\connect postgres

SELECT 'CREATE ROLE registro_user LOGIN PASSWORD ''registro_password'''
WHERE NOT EXISTS (
    SELECT 1 FROM pg_roles WHERE rolname = 'registro_user'
) \gexec

SELECT 'CREATE DATABASE registro_voo OWNER registro_user'
WHERE NOT EXISTS (
    SELECT 1 FROM pg_database WHERE datname = 'registro_voo'
) \gexec

ALTER DATABASE registro_voo OWNER TO registro_user;

REVOKE ALL ON DATABASE registro_voo FROM PUBLIC;

GRANT CONNECT ON DATABASE registro_voo TO registro_user;

\connect registro_voo

GRANT USAGE, CREATE ON SCHEMA public TO registro_user;
