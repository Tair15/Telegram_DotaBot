create table party_votes(
    telegram_chat_id    bigint not null,
    message_id          int not null,
    telegram_user_id    bigint not null,
    name                varchar(255) not null,
    choice              varchar(16) not null,
    voted_at            timestamptz not null,
    primary key (telegram_chat_id, message_id, telegram_user_id)
);

create table bets(
    id                  bigint generated always as identity primary key,
    telegram_chat_id    bigint not null,
    player_id           bigint not null references players (id) on delete cascade,
    created_at          timestamptz not null,
    won                 boolean
);

create table bet_votes(
    bet_id              bigint not null references bets (id) on delete cascade,
    telegram_user_id    bigint not null,
    name                varchar(255) not null,
    predicted_win       boolean not null,
    voted_at            timestamptz not null,
    primary key (bet_id, telegram_user_id)
);
