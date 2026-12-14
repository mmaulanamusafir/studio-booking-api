-- Jalankan di Supabase: SQL Editor > New query > Run
create table if not exists public.booking (
  id bigint generated always as identity primary key,
  nama_pelanggan text not null,
  paket text not null,
  tanggal date not null,
  jam text not null default '10:00',
  status text not null default 'menunggu' check (status in ('menunggu','selesai')),
  catatan text,
  created_at timestamptz not null default now()
);

-- Aktifkan RLS. Tanpa policy, hanya secret key (dipakai backend PHP) yang bisa akses.
alter table public.booking enable row level security;

insert into public.booking (nama_pelanggan, paket, tanggal, jam, catatan) values
  ('Rina', 'Self Photo', '2026-12-20', '10:00', 'Bawa properti sendiri'),
  ('Dimas', 'Group Photo', '2026-12-21', '14:30', null);
