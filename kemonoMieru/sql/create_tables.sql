drop table if exists diagnosis;
drop table if exists choices;
drop table if exists questions;
drop table if exists animals;
drop table if exists users;

-- ユーザーid、ユーザー名、登録日時
create table users (
    user_id int primary key auto_increment,
    user_name varchar(10) not null unique,
    created_at datetime not null default current_timestamp
);

-- 質問id、質問内容
create table questions (
    question_id int primary key auto_increment,
    question_text varchar(255) not null
);

-- 選択肢id、質問id、選択肢コード、選択肢テキスト、配点
create table choices (
    choice_id int primary key auto_increment,
    question_id int not null,
    choice_code char(1) not null,
    choice_text varchar(300) not null,
    score int not null,
    unique (question_id, choice_code),
    foreign key (question_id) references questions (question_id)
);

-- 動物id、動物名、性格開設、画像のパス、合計点
create table animals (
    animal_id int primary key auto_increment,
    animal_name varchar(50) not null unique,
    description varchar(500),
    image_path varchar(255),
    total_score int unique
);

-- 診断id、ユーザーid、合計点、動物id、診断日時、回答時点の配点、
create table diagnosis (
    diagnosis_id bigint primary key auto_increment,
    user_id int not null,
    animal_id int not null,
    answer1 char(1) not null,
    answer2 char(1) not null,
    answer3 char(1) not null,
    score1 int not null,
    score2 int not null,
    score3 int not null,
    total_score int not null,
    diagnosed_at datetime not null default current_timestamp,
    foreign key (user_id) references users (user_id),
    foreign key (animal_id) references animals (animal_id)
);


