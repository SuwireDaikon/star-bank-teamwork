--liquibase formatted sql

--changeset adenis:1
create table recommendation_rules (
id bigint primary key

);
--changeset adenis:2
alter table recommendation_rules rename to product_recommendation_rules

--changeset adenis:3
alter table product_recommendation_rules
add column product_name varchar(50) not null
,add column product_id uuid not null
,add column product_text text not null

--changeset adenis:4
create table rule (
id bigint primary key
)

--changeset adenis:5
create table recommendations_id_and_rules_id (
 rule_id bigint not null references rule(id),
 product_id  bigint not null references product_recommendation_rules(id),
 PRIMARY KEY (rule_id, product_id)
)
--changeset adenis:6
alter table product_recommendation_rules rename to product_recommendation_rule

--changeset adenis:7
alter table rule
add column arguments text[] not null
,add column query varchar [50] not null
,add column negate boolean not null

--changeset adenis:8
alter table rule alter column query type varchar(50)

--changeset adenis:9
create sequence product_recommendation_rule_seq start with 1 increment by 50;
create sequence rule_seq start with 1 increment by 50;

--changeset adenis:10
alter table recommendations_id_and_rules_id rename column product_id to product_recommendation_rule_id;

--changeset adenis:11
drop table if exists recommendations_id_and_rules_id;

--changeset adenis:12
alter table rule add column product_recommendation_rule_id bigint not null references product_recommendation_rule(id) on delete cascade ;

--changeset adenis:13
CREATE INDEX idx_rule_product_recommendation_rule_id ON rule (product_recommendation_rule_id);