create database if not exists review_pilot default character set utf8mb4 collate utf8mb4_unicode_ci;
use review_pilot;

drop table if exists review_statistics;
drop table if exists reply_template;
drop table if exists ai_reply;
drop table if exists negative_review;
drop table if exists sys_user;

create table sys_user (
    id bigint primary key auto_increment comment 'user id',
    username varchar(50) not null unique comment 'username',
    password varchar(100) not null comment 'bcrypt password',
    nickname varchar(50) comment 'nickname',
    role varchar(20) not null default 'USER' comment 'USER or ADMIN',
    status tinyint not null default 1 comment '1 enabled, 0 disabled',
    create_time datetime not null default current_timestamp,
    update_time datetime not null default current_timestamp on update current_timestamp
) comment 'system user';

create table negative_review (
    id bigint primary key auto_increment comment 'review id',
    user_id bigint not null comment 'owner user id',
    platform varchar(30) not null comment 'platform',
    product_name varchar(100) not null comment 'product name',
    order_no varchar(80) comment 'order number',
    review_content text not null comment 'negative review content',
    category varchar(50) comment 'category',
    sentiment varchar(30) comment 'sentiment',
    severity_level varchar(20) comment 'severity level',
    recover_probability decimal(5,2) comment 'recover probability',
    abusive tinyint(1) not null default 0 comment 'abusive flag',
    keywords varchar(500) comment 'keywords',
    status varchar(30) not null default '待处理' comment 'process status',
    create_time datetime not null default current_timestamp,
    update_time datetime not null default current_timestamp on update current_timestamp,
    index idx_review_user_time(user_id, create_time),
    index idx_review_level(user_id, severity_level),
    constraint fk_review_user foreign key (user_id) references sys_user(id)
) comment 'negative review';

create table ai_reply (
    id bigint primary key auto_increment comment 'reply id',
    review_id bigint not null comment 'review id',
    user_id bigint not null comment 'user id',
    style varchar(30) not null comment 'reply style',
    reply_content text not null comment 'ai reply',
    compensation_suggestion varchar(500) comment 'compensation suggestion',
    coupon_amount decimal(10,2) comment 'coupon amount',
    ai_reason text comment 'ai reason',
    selected tinyint(1) not null default 0 comment 'selected flag',
    create_time datetime not null default current_timestamp,
    index idx_reply_review(review_id),
    constraint fk_reply_review foreign key (review_id) references negative_review(id) on delete cascade,
    constraint fk_reply_user foreign key (user_id) references sys_user(id)
) comment 'ai reply';

create table reply_template (
    id bigint primary key auto_increment comment 'template id',
    user_id bigint not null comment 'user id',
    title varchar(100) not null comment 'title',
    content text not null comment 'content',
    style varchar(30) comment 'style',
    category varchar(50) comment 'category',
    use_count int not null default 0 comment 'use count',
    create_time datetime not null default current_timestamp,
    update_time datetime not null default current_timestamp on update current_timestamp,
    index idx_template_user(user_id),
    constraint fk_template_user foreign key (user_id) references sys_user(id)
) comment 'reply template';

create table review_statistics (
    id bigint primary key auto_increment comment 'statistics id',
    user_id bigint not null comment 'user id',
    stat_date date not null comment 'statistics date',
    total_reviews int not null default 0 comment 'total reviews',
    high_risk_count int not null default 0 comment 'high risk count',
    abusive_count int not null default 0 comment 'abusive count',
    recovered_count int not null default 0 comment 'recovered count',
    avg_recover_probability decimal(5,2) comment 'average recover probability',
    avg_coupon_amount decimal(10,2) comment 'average coupon amount',
    create_time datetime not null default current_timestamp,
    unique key uk_statistics_user_date(user_id, stat_date),
    constraint fk_statistics_user foreign key (user_id) references sys_user(id)
) comment 'review statistics';

insert into sys_user (username, password, nickname, role, status)
values ('admin', '$2b$12$HIFznFDcGYRrnCmKQNAKueNI.I6m55pmE.Pvb2F3O6.0gQdSM38Vy', '系统管理员', 'ADMIN', 1);
