-- Migração da tabela projects para o modelo da página /projects.
--
-- NÃO execute se a tabela já tem os campos novos (title_pt etc.): os projetos cadastrados seriam apagados.
--
-- APAGA todos os projetos existentes. Execute uma única vez, no SQL Editor do Supabase:
--   1. Pare todo back-end ligado a este banco.
--   2. Faça backup da tabela projects. Este script foi testado em H2, não em PostgreSQL.
--   3. Execute este arquivo inteiro.
--   4. Suba o back-end novo. Nunca mais suba uma branch com o modelo antigo contra este banco.
--
-- Se rodar de novo, o primeiro comando falha e nada é apagado.

BEGIN;

-- Trava contra repetição: a constraint só pode ser criada uma vez.
ALTER TABLE projects ADD CONSTRAINT projects_migrated_20261222 CHECK (id > 0);

DELETE FROM projects;

ALTER TABLE projects DROP COLUMN IF EXISTS titulo;
ALTER TABLE projects DROP COLUMN IF EXISTS tecnologias;
ALTER TABLE projects DROP COLUMN IF EXISTS descricao;

-- Só existem se o back-end novo subiu antes desta migração.
ALTER TABLE projects DROP COLUMN IF EXISTS title_pt;
ALTER TABLE projects DROP COLUMN IF EXISTS title_en;
ALTER TABLE projects DROP COLUMN IF EXISTS description_pt;
ALTER TABLE projects DROP COLUMN IF EXISTS description_en;
ALTER TABLE projects DROP COLUMN IF EXISTS technologies;
ALTER TABLE projects DROP COLUMN IF EXISTS category;
ALTER TABLE projects DROP COLUMN IF EXISTS status;
ALTER TABLE projects DROP COLUMN IF EXISTS project_year;
ALTER TABLE projects DROP COLUMN IF EXISTS image_url;
ALTER TABLE projects DROP COLUMN IF EXISTS repo_url;
ALTER TABLE projects DROP COLUMN IF EXISTS demo_url;

ALTER TABLE projects ADD COLUMN title_pt VARCHAR(120) NOT NULL;
ALTER TABLE projects ADD COLUMN title_en VARCHAR(120) NOT NULL;
ALTER TABLE projects ADD COLUMN description_pt VARCHAR(600) NOT NULL;
ALTER TABLE projects ADD COLUMN description_en VARCHAR(600) NOT NULL;
ALTER TABLE projects ADD COLUMN technologies VARCHAR(255) ARRAY NOT NULL;
ALTER TABLE projects ADD COLUMN category VARCHAR(20) NOT NULL;
ALTER TABLE projects ADD COLUMN status VARCHAR(20) NOT NULL;
ALTER TABLE projects ADD COLUMN project_year INTEGER NOT NULL;
ALTER TABLE projects ADD COLUMN image_url VARCHAR(2048);
ALTER TABLE projects ADD COLUMN repo_url VARCHAR(2048);
ALTER TABLE projects ADD COLUMN demo_url VARCHAR(2048);

COMMIT;
