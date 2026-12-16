alter table users.user add column password varchar(255) not null default '';
alter table users.user add column role varchar(50) not null default 'USER';
