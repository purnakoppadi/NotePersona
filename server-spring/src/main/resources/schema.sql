-- NotePersona PostgreSQL Schema (Spring Boot / Multi-User Production)
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  name VARCHAR(120) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  coding_language VARCHAR(20) NOT NULL DEFAULT 'Java',
  default_style VARCHAR(20) NOT NULL DEFAULT 'cheat_sheet',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);

CREATE TABLE IF NOT EXISTS style_profiles (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  subject VARCHAR(20) NOT NULL,
  custom_instructions TEXT NOT NULL DEFAULT '',
  updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  CONSTRAINT uq_style_profiles_user_subject UNIQUE (user_id, subject)
);

CREATE TABLE IF NOT EXISTS notes (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  subject VARCHAR(20) NOT NULL,
  style VARCHAR(20) NOT NULL DEFAULT 'cheat_sheet',
  coding_language VARCHAR(20),
  title VARCHAR(255) NOT NULL,
  raw_input TEXT NOT NULL,
  generated_json TEXT NOT NULL,
  tags TEXT NOT NULL DEFAULT '[]',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  last_revised_at TIMESTAMPTZ
);

CREATE INDEX IF NOT EXISTS idx_notes_user_subject ON notes (user_id, subject);
CREATE INDEX IF NOT EXISTS idx_notes_user_revision ON notes (user_id, last_revised_at ASC NULLS FIRST, created_at ASC);
