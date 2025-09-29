create database if not exists `wu_zi_qi_db`;

use `wu_zi_qi_db`;

drop table if exists `wu_zi_qi_table`;
create table `user_info` (
    `id` int not null auto_increment,
    `username` varchar(50) not null,
    `password` varchar(50) not null,
    `score` int ,
    `total_count` int,
    `win_count` int,
    delete_flag tinyint default 0,
    create_time timestamp default current_timestamp,
    update_time timestamp default current_timestamp on update current_timestamp,
    primary key (`id`)
) ;

insert into `user_info` (`username`, `password`) values ('admin', 'admin');