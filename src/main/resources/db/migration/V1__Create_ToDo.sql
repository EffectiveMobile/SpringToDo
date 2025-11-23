CREATE TYPE todo_priority_enum AS ENUM ('HIGH','MEDIUM','LOW');
CREATE TYPE todo_status_enum AS ENUM ('PENDING','IN_PROGRESS','COMPLETED');
CREATE CAST (varchar AS todo_priority_enum) WITH INOUT AS IMPLICIT;
CREATE CAST (varchar AS todo_status_enum) WITH INOUT AS IMPLICIT;
create table todo
(
    id            serial primary key,
    todo_title    varchar(255),
    description varchar(255),
    todo_priority todo_priority_enum,
    todo_status todo_status_enum,
    comment varchar(255)
);


delete from todo where todo_status = 'PENDING'



