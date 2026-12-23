create table players (
    id                  bigint generated always as identity primary key,
    telegram_user_id    bigint not null unique,
    steam_account_id    bigint not null unique,
    nickname            varchar(64),
    created_at          timestamptz not null default now()
);

create table chats(
    id                  bigint generated always as identity primary key,
    telegram_chat_id    bigint not null unique,
    title               varchar,
    created_at          timestamptz not null default now()
);

create table chat_members(
    chat_id             bigint not null references chats (id) on delete cascade,
    player_id           bigint not null references players (id) on delete cascade,
    muted               boolean not null default false,
    joined_at           timestamptz not null default now(),
    primary key (chat_id, player_id)
);