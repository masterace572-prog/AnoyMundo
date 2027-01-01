-- Remove the discontinued KennyPvt channel completely (2026-12-31).
-- Run AFTER 20261119_two_owner_channels, 20261119_referral_single_use and
-- web/sql/real_owner_library_retention.sql. Idempotent.
--
-- Deletes every kenny-channel row (cleanup queue, library releases, app
-- releases, legacy lib rows, private Storage objects), the unused kenny
-- owner invitation and the kenny owner account itself. The kenny owner
-- never created users, keys or referrals (verified before removal), so no
-- other data references it. Then: single-owner constraints, fail-closed
-- owner-invite RPCs (signatures kept for the service role), and Anoy-only
-- release-channel authorization/cleanup planner definitions identical to
-- the edited web/sql/real_owner_library_retention.sql (publish RPCs route
-- through authorized_release_channel, so their bodies need no change).
-- Historical migration files are intentionally left untouched: this
-- migration supersedes their two-owner semantics.
begin;

-- The protection triggers block deletion of level-1 owners and used
-- referrals by design; disable them only for this one-time removal.
alter table public.users disable trigger protect_owner_identity;
alter table public.referral_code disable trigger protect_referral_lifecycle;

delete from public.library_storage_cleanup where channel = 'kenny';
delete from public.client_release where channel = 'kenny';
delete from public.app_release where channel = 'kenny';
delete from public.lib where channel = 'kenny';
select set_config('storage.allow_delete_query', 'true', false);
delete from storage.objects where bucket_id = 'loader-releases' and name like 'kenny/%';
delete from public.referral_code where owner_channel = 'kenny';
delete from public.users where owner_channel = 'kenny';

alter table public.users enable trigger protect_owner_identity;
alter table public.referral_code enable trigger protect_referral_lifecycle;

alter table public.users drop constraint if exists users_owner_channel_check;
alter table public.users add constraint users_owner_channel_check check (
  (level = 1 and owner_channel = 'anoy') or (level <> 1 and owner_channel is null)
);
alter table public.referral_code drop constraint if exists referral_owner_channel_check;
alter table public.referral_code add constraint referral_owner_channel_check check (
  level in (2, 3) and owner_channel is null
);
drop index if exists public.referral_one_owner_invite;
alter table public.client_release drop constraint if exists client_release_channel_check;
alter table public.client_release add constraint client_release_channel_check check (channel = 'anoy');
alter table public.lib drop constraint if exists lib_channel_check;
alter table public.lib add constraint lib_channel_check check (channel = 'anoy');
alter table public.app_release drop constraint if exists app_release_channel_check;
alter table public.app_release add constraint app_release_channel_check check (channel = 'anoy');
alter table public.library_storage_cleanup drop constraint if exists library_storage_cleanup_channel_check;
alter table public.library_storage_cleanup add constraint library_storage_cleanup_channel_check check (channel = 'anoy');

-- No second owner can ever be provisioned again.
create or replace function public.create_owner_invite(p_actor_id integer, p_code_hash text, p_referral text)
returns jsonb language plpgsql security definer set search_path = public, pg_temp as $$
begin
  return jsonb_build_object('ok', false, 'message', 'Owner invitation unavailable.');
end $$;

create or replace function public.register_owner_from_referral(
  p_code_hash text, p_username text, p_fullname text, p_email text, p_password_hash text, p_ip text
) returns jsonb language plpgsql security definer set search_path = public, pg_temp as $$
begin
  return jsonb_build_object('ok', false, 'message', 'This referral is invalid, expired or already used.');
end $$;

-- Anoy-only channel authorization + cleanup planner/batch definitions.
create or replace function public.authorized_release_channel(p_actor_id integer, p_release jsonb)
returns text language plpgsql security definer set search_path = public, pg_temp as $$
declare v_own text; v_channel text;
begin
  select owner_channel into v_own from public.users
    where id_users = p_actor_id and level = 1 and status = 1;
  if v_own is null or v_own <> 'anoy' or jsonb_typeof(p_release) is distinct from 'object' then
    raise exception 'Owner access required';
  end if;
  v_channel := case when p_release ? 'channel' then p_release->>'channel' else v_own end;
  if v_channel is null or v_channel <> 'anoy'
      or (p_release ? 'owner_channel' and (p_release->>'owner_channel') is distinct from v_channel) then
    raise exception 'Not your release channel';
  end if;
  return v_channel;
end $$;

-- Protect current files even if a legacy external URL refers to a managed
-- object. Match both ordinary and percent-encoded paths conservatively.
create or replace function public.library_url_references_path(p_url text, p_path text)
returns boolean language plpgsql immutable set search_path = public, pg_temp as $$
declare v_url text := lower(coalesce(p_url, '')); v_encoded text; v_byte integer;
begin
  -- Managed paths contain only ASCII. Decode valid percent escapes without
  -- accepting a malformed escape as a reason to ignore an otherwise live link.
  for v_encoded in select distinct m[1] from regexp_matches(v_url, '(%[0-9a-f]{2})', 'g') m loop
    v_byte := get_byte(decode(substr(v_encoded, 2), 'hex'), 0);
    if v_byte between 32 and 126 then v_url := replace(v_url, v_encoded, lower(chr(v_byte))); end if;
  end loop;
  return coalesce(p_path <> '' and strpos(v_url, lower(p_path)) > 0, false);
end $$;
create or replace function public.library_storage_path_is_current(p_path text)
returns boolean language sql stable security definer set search_path = public, pg_temp as $$
  select exists (select 1 from public.client_release where is_current
    and (storage_path = p_path or public.library_url_references_path(external_url, p_path)))
$$;

create or replace function public.plan_library_storage_cleanup(p_channel text default null, p_apply boolean default false)
returns jsonb language plpgsql security definer set search_path = public, storage, pg_temp as $$
declare v_paths text[]; v_inline_count integer; v_inline_bytes bigint; v_pending integer;
begin
  if p_channel is not null and p_channel <> 'anoy' then raise exception 'Unknown release channel'; end if;
  perform pg_advisory_xact_lock(hashtextextended('anoymundo.library_storage', 0));
  select coalesce(array_agg(distinct path), array[]::text[]) into v_paths from (
    select r.storage_path as path from public.client_release r
    where not r.is_current and (p_channel is null or r.channel = p_channel)
      and exists (select 1 from public.client_release live where live.channel = r.channel and live.is_current)
      and r.storage_path ~ ('^' || r.channel || '/releases/[a-f0-9-]{36}/libbgmi[.]zip$')
    union
    select o.name as path from storage.objects o
    where o.bucket_id = 'loader-releases' and o.created_at < now() - interval '24 hours'
      and (p_channel is null or split_part(o.name, '/', 1) = p_channel)
      and o.name ~ '^anoy/(pending/[a-f0-9-]{36}|releases/[a-f0-9-]{36}/libbgmi[.]zip)$'
      and not exists (select 1 from public.client_release r where r.storage_path = o.name)
  ) candidates where not public.library_storage_path_is_current(path)
    and not exists (select 1 from public.library_storage_cleanup done where done.storage_path = path and done.deleted_at is not null);
  select count(*)::integer, coalesce(sum(octet_length(r.content_base64)), 0) into v_inline_count, v_inline_bytes
    from public.client_release r where not r.is_current and r.content_base64 is not null
      and (p_channel is null or r.channel = p_channel)
      and exists (select 1 from public.client_release live where live.channel = r.channel and live.is_current);
  if p_apply then
    insert into public.library_storage_cleanup(storage_path, channel)
      select path, split_part(path, '/', 1) from unnest(v_paths) path on conflict (storage_path) do nothing;
    update public.client_release r set content_base64 = null
      where not r.is_current and r.content_base64 is not null and (p_channel is null or r.channel = p_channel)
        and exists (select 1 from public.client_release live where live.channel = r.channel and live.is_current);
  end if;
  select count(*)::integer into v_pending from public.library_storage_cleanup
    where deleted_at is null and (p_channel is null or channel = p_channel);
  return jsonb_build_object('ok', true, 'candidate_objects', cardinality(v_paths),
    'inline_copies', v_inline_count, 'inline_bytes', v_inline_bytes, 'pending', v_pending, 'applied', p_apply);
end $$;

-- Wait longer than our 60-second download signatures before removing a file.
-- Final current-reference recheck immediately before calling Storage.remove.
-- Queued paths are tombstoned by the trigger, so they cannot become current
-- after this recheck (even via a cross-channel external link).
create or replace function public.library_storage_cleanup_batch(p_channel text default null, p_limit integer default 50)
returns table(storage_path text, channel text) language sql stable security definer set search_path = public, pg_temp as $$
  select q.storage_path, q.channel from public.library_storage_cleanup q
    where q.deleted_at is null and q.delete_after <= now() and (p_channel is null or q.channel = p_channel)
      and (p_channel is null or p_channel = 'anoy')
      and not public.library_storage_path_is_current(q.storage_path)
    order by q.queued_at, q.storage_path limit greatest(1, least(coalesce(p_limit, 50), 100))
$$;

grant execute on function public.authorized_release_channel(integer, jsonb) to service_role;
grant execute on function public.plan_library_storage_cleanup(text, boolean) to service_role;
grant execute on function public.library_storage_cleanup_batch(text, integer) to service_role;

commit;
