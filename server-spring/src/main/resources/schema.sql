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
  category VARCHAR(40),
  style VARCHAR(20) NOT NULL DEFAULT 'cheat_sheet',
  coding_language VARCHAR(20),
  title VARCHAR(255) NOT NULL,
  raw_input TEXT NOT NULL,
  generated_json TEXT NOT NULL,
  tags TEXT NOT NULL DEFAULT '[]',
  created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
  last_revised_at TIMESTAMPTZ,
  platform VARCHAR(20),
  problem_url VARCHAR(500),
  difficulty VARCHAR(40),
  solved_at TIMESTAMPTZ
);

-- For databases that already have the notes table. Old notes keep these columns empty.
ALTER TABLE notes ADD COLUMN IF NOT EXISTS category VARCHAR(40);
ALTER TABLE notes ADD COLUMN IF NOT EXISTS platform VARCHAR(20);
ALTER TABLE notes ADD COLUMN IF NOT EXISTS problem_url VARCHAR(500);
ALTER TABLE notes ADD COLUMN IF NOT EXISTS difficulty VARCHAR(40);
ALTER TABLE notes ADD COLUMN IF NOT EXISTS solved_at TIMESTAMPTZ;

CREATE INDEX IF NOT EXISTS idx_notes_user_subject ON notes (user_id, subject);
CREATE INDEX IF NOT EXISTS idx_notes_user_revision ON notes (user_id, last_revised_at ASC NULLS FIRST, created_at ASC);

CREATE TABLE IF NOT EXISTS platform_accounts (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  platform VARCHAR(20) NOT NULL,
  username VARCHAR(100) NOT NULL,
  track_from TIMESTAMPTZ,
  last_synced_at TIMESTAMPTZ,
  last_error VARCHAR(500),
  CONSTRAINT uq_platform_accounts_user_platform UNIQUE (user_id, platform)
);

-- For databases that already have the platform_accounts table
ALTER TABLE platform_accounts ADD COLUMN IF NOT EXISTS track_from TIMESTAMPTZ;

CREATE TABLE IF NOT EXISTS solved_problems (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  platform VARCHAR(20) NOT NULL,
  slug VARCHAR(255) NOT NULL,
  title VARCHAR(255) NOT NULL,
  url VARCHAR(500) NOT NULL,
  difficulty VARCHAR(40),
  topics TEXT,
  solved_at TIMESTAMPTZ NOT NULL,
  note_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
  note_id UUID,
  error VARCHAR(500),
  CONSTRAINT uq_solved_problems_user_platform_slug UNIQUE (user_id, platform, slug)
);
