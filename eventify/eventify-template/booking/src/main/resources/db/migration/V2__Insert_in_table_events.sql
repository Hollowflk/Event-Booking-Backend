-- вставка значений в таблицу events
insert into events (id, name, description, date, time, places, available_places, is_available)
values (1, 'Конференция по веб-разработке', 'Ежегодная конференция для веб-разработчиков с докладами от ведущих специалистов индустрии.', '2024-03-15', '13:00', 100, 100, true);

insert into events (id, name, description, date, time, places, available_places, is_available)
values (2, 'Мастер-класс по React', 'Практический мастер-класс по созданию современных веб-приложений с использованием React.', '2024-03-20', '17:00', 50, 50, true);

insert into events (id, name, description, date, time, places, available_places, is_available)
values (3, 'Встреча IT-сообщества', 'Неформальная встреча разработчиков для обмена опытом и нетворкинга.', '2024-03-25', '21:00', 30, 0, false);

-- подтягиваем sequence
SELECT setval('events_id_seq', (SELECT MAX(id) FROM events));
