-- Acrescenta o vídeo do YouTube aos projetos. Não apaga nem altera nenhum projeto.
-- Pode ser executado mais de uma vez.

ALTER TABLE projects ADD COLUMN IF NOT EXISTS video_url VARCHAR(2048);
