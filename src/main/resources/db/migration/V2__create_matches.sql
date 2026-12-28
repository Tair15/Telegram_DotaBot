create table matches(
    id          bigint primary key,
    start_time  timestamptz not null,
    duration    int         not null,
    radiant_win boolean     not null,
    game_mode   int         not null,
    lobby_type  int         not null
);

create table match_players(
    player_id    bigint not null references players (id) on delete cascade,
    match_id     bigint not null references matches (id),
    hero_id      int    not null,
    player_slot  int    not null,
    kills        int    not null,
    deaths       int    not null,
    assists      int    not null,
    gpm          int    not null,
    xpm          int    not null,
    lane         int,
    tower_damage int    not null,
    hero_damage  int    not null,
    party_size   int,
    last_hits    int    not null,
    primary key (match_id, player_id)
);
