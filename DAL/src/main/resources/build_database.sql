create table users
(
    id          int primary key auto_increment,
    name        varchar(40),
    username    varchar(40),
    userType    int not null default 0,
    userPackage int not null default 0,
    authType    int not null
);

create table user_auth_local
(
    id       int primary key,
    password text
);

create table user_auth_oauth
(
    id               int primary key,
    provider         int not null,
    idFromProvider varchar(32) not null
);

create table posts
(
    id int primary key auto_increment,
    authorId int not null,
    imagePath text,
    uploadTime datetime,
    hashtags text,
    description text,

    constraint fk_post_author foreign key (authorId) references users(id) on delete cascade
);

create table logs
(
    id int primary key auto_increment,
    class text,
    userId int not null,
    logAction int not null,
    jsonParams json,

    constraint fk_logs_user foreign key (userId) references users(id) on delete cascade
);