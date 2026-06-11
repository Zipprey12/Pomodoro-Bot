create table chat_sessions(
  chat_id int primary key
);

create table working_sessions(
  session_id int generated always as identity primary key,
  chat_id int references chat_sessions(chat_id),
  session_date date
);

create table period_types(
  period_type_id serial primary key,
  name varchar(30) unique not null
);

create table periods(
  period_id int generated always as identity primary key,
  period_type_id int references period_types(period_type_id),
  start_time timestamp not null,
  end_time timestamp,
  session_id int references working_sessions(session_id) on delete cascade
);
