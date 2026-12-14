create table if not exists public.rating_reviews (
    id uuid primary key default gen_random_uuid(),
    target_type text not null check (target_type in ('worker', 'agency', 'supplier')),
    target_id text not null,
    rating smallint not null check (rating between 1 and 5),
    feedback text not null default '' check (char_length(feedback) <= 2000),
    author_id uuid not null references auth.users(id) on delete cascade,
    author_name text not null default 'Builderco customer',
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

create index if not exists rating_reviews_target_idx
    on public.rating_reviews (target_type, target_id, created_at desc);

create index if not exists rating_reviews_author_idx
    on public.rating_reviews (author_id, created_at desc);

alter table public.rating_reviews enable row level security;

drop policy if exists "rating reviews are publicly readable"
    on public.rating_reviews;
create policy "rating reviews are publicly readable"
    on public.rating_reviews
    for select
    to anon, authenticated
    using (true);

drop policy if exists "authenticated users can create their own rating reviews"
    on public.rating_reviews;
create policy "authenticated users can create their own rating reviews"
    on public.rating_reviews
    for insert
    to authenticated
    with check (author_id = auth.uid());

drop policy if exists "authors can update their own rating reviews"
    on public.rating_reviews;
create policy "authors can update their own rating reviews"
    on public.rating_reviews
    for update
    to authenticated
    using (author_id = auth.uid())
    with check (author_id = auth.uid());

drop policy if exists "authors can delete their own rating reviews"
    on public.rating_reviews;
create policy "authors can delete their own rating reviews"
    on public.rating_reviews
    for delete
    to authenticated
    using (author_id = auth.uid());

grant select on public.rating_reviews to anon, authenticated;
grant insert, update, delete on public.rating_reviews to authenticated;
