-- Additive; preserves existing maintenance status and message.
alter table public.onoff add column if not exists expected_end_at timestamptz;
