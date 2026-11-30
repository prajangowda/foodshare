-- Migration V2: Food Image Upload, Creation Timestamp, and Automatic Expiration

-- 1. Add image_url to donation table if not exists
ALTER TABLE donation ADD COLUMN IF NOT EXISTS image_url VARCHAR(1000);

-- 2. Add created_at to donation table if not exists
ALTER TABLE donation ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;

-- 3. Set default UTC timestamp for any legacy donation records that lack created_at
UPDATE donation SET created_at = NOW() AT TIME ZONE 'UTC' WHERE created_at IS NULL;

-- 4. Mark existing available donations older than 24 hours as EXPIRED
UPDATE donation 
SET status = 'EXPIRED' 
WHERE status = 'AVAILABLE' 
  AND created_at <= (NOW() AT TIME ZONE 'UTC' - INTERVAL '24 hours');
