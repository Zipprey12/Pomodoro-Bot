create table settings(
    setting_id int generated always as identity primary key,
    session_id int references chat_sessions(chat_id) on delete cascade,
    working_duration interval not null,
    break_duration interval not null,
    is_auto_stop_work boolean default false,
    is_notify_break_end boolean default true
);
