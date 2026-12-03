-- The team writes ahead and lets a post go online at a chosen time. A scheduled piece keeps its
-- status until then, so nothing public has to know about the schedule.
ALTER TABLE articles ADD COLUMN scheduled_at TIMESTAMPTZ;
ALTER TABLE announcements ADD COLUMN scheduled_at TIMESTAMPTZ;

-- Read every minute: only the few rows still waiting are indexed.
CREATE INDEX articles_scheduled_idx ON articles (scheduled_at) WHERE scheduled_at IS NOT NULL;
CREATE INDEX announcements_scheduled_idx ON announcements (scheduled_at) WHERE scheduled_at IS NOT NULL;
