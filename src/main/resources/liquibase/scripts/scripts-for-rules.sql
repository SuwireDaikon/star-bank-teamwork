--liquibase formatted sql

--changeset adenis:1
create table recommendation_rules (
id bigint primary key

);
--changeset adenis:2

alter table recommendation_rules rename to product_recommendation;

alter table product_recommendation
add column product_name varchar(50) not null
,add column product_id uuid not null
,add column product_text text not null;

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
