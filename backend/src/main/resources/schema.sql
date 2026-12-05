create table if not exists city (
  id bigserial primary key,
  name text not null unique
);
create table if not exists movie (
  id bigserial primary key,
  title text not null,
  synopsis text,
  language text,
  genre text,
  duration_min int,
  certificate text,
  rating numeric(2,1),
  release_date date,
  poster_theme text
);
create table if not exists event (
  id bigserial primary key,
  title text not null,
  category text,
  artist text,
  synopsis text,
  language text,
  duration_min int,
  poster_theme text,
  city_id bigint references city(id)
);
create table if not exists venue (
  id bigserial primary key,
  city_id bigint references city(id),
  name text not null,
  area text,
  kind text not null
);
create table if not exists screen (
  id bigserial primary key,
  venue_id bigint references venue(id),
  name text not null
);
create table if not exists seat (
  id bigserial primary key,
  screen_id bigint references screen(id),
  row_label text not null,
  seat_no int not null,
  category text not null,
  price_paise int not null,
  unique(screen_id, row_label, seat_no)
);
create table if not exists showtime (
  id bigserial primary key,
  movie_id bigint references movie(id),
  event_id bigint references event(id),
  screen_id bigint references screen(id),
  venue_id bigint references venue(id),
  starts_at timestamptz not null,
  seating_type text not null
);
create index if not exists idx_showtime_movie on showtime(movie_id);
create index if not exists idx_showtime_event on showtime(event_id);
create table if not exists show_seat (
  id bigserial primary key,
  showtime_id bigint not null references showtime(id),
  seat_id bigint not null references seat(id),
  status text not null default 'AVAILABLE',
  booking_id bigint,
  hold_expires_at timestamptz,
  unique(showtime_id, seat_id)
);
create index if not exists idx_show_seat_booking on show_seat(booking_id);
create table if not exists ticket_tier (
  id bigserial primary key,
  showtime_id bigint not null references showtime(id),
  name text not null,
  price_paise int not null,
  capacity int not null,
  sold int not null default 0
);
create table if not exists booking (
  id bigserial primary key,
  code text not null unique,
  showtime_id bigint not null references showtime(id),
  customer_name text not null,
  email text not null,
  phone text,
  amount_paise bigint not null,
  status text not null,
  expires_at timestamptz not null,
  created_at timestamptz not null default now(),
  confirmed_at timestamptz
);
create index if not exists idx_booking_email on booking(email);
create index if not exists idx_booking_pending on booking(status, expires_at);
create table if not exists booking_seat (
  booking_id bigint not null references booking(id),
  show_seat_id bigint not null references show_seat(id),
  primary key (booking_id, show_seat_id),
  unique (show_seat_id)
);
create table if not exists booking_tier (
  id bigserial primary key,
  booking_id bigint not null references booking(id),
  tier_id bigint not null references ticket_tier(id),
  qty int not null,
  unit_price_paise int not null
);
create table if not exists payment (
  id bigserial primary key,
  booking_id bigint not null unique references booking(id),
  provider text not null,
  amount_paise bigint not null,
  status text not null,
  card_last4 text,
  created_at timestamptz not null default now()
);
