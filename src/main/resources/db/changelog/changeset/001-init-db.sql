--liquibase formatted sql
--changeset vladislav:1

-- Tables
create table if not exists roles (
    id bigserial not null,
    name varchar(255) not null,
    primary key (id),
    constraint uk_roles_name unique (name)
);

create table if not exists users (
    id bigserial not null,
    username varchar(255) not null,
    password varchar(255) not null,
    role_id bigint not null,
    primary key (id),
    constraint uk_users_username unique (username)
);

create table if not exists tokens (
    id bigserial not null,
    refresh_token text not null,
    user_id bigint not null,
    primary key (id),
    constraint uk_tokens_refresh_token unique (refresh_token)
);

-- Indexes
create unique index if not exists idx_users_username on users (username);
create unique index if not exists idx_tokens_refresh_token on tokens (refresh_token);
create index if not exists idx_tokens_user_id on tokens (user_id);

-- Foreign Keys
alter table if exists users 
    add constraint FK_user_role 
    foreign key (role_id) references roles (id);

alter table if exists tokens 
    add constraint FK_token_user 
    foreign key (user_id) references users (id)
    on delete cascade;

-- Data Insert (Initial Roles)
insert into roles (name) values ('ROLE_USER') on conflict (name) do nothing;
insert into roles (name) values ('ROLE_ADMIN') on conflict (name) do nothing;
