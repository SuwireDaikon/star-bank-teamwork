--liquibase formatted sql

--changeset adenis:1
create table product_recommendation (
product_name varchar(50) not null,
product_id uuid not null,
product_text text not null,
id bigint primary key
);

create table rule (
id bigint primary key,
arguments text[] not null,
query varchar(50),
negate boolean not null,
product_recommendation_id bigint not null references product_recommendation(id) on delete cascade
);

create index idx_rule_product_recommendation_id ON rule (product_recommendation_id);

create sequence product_recommendation_seq start with 1 increment by 50;
create sequence rule_seq start with 1 increment by 50;

--changeset adenis:2
alter table rule alter column query set not null;

create table stat(
product_recommendation_id bigint primary key references product_recommendation(id) on delete cascade,
counter bigint not null
)