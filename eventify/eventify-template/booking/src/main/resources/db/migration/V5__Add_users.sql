INSERT INTO users (id ,username, password, role)
VALUES ('3c3f5623-c894-4cf8-b6fa-e5a3f02273ee','TestUser@mail.ru', '$2a$12$JTqw3FO8CHof7u83i7yDZuwxb3uAqMdxhnQ5eGkrxDEwDBxraPXC.', 'USER');

INSERT INTO notification_setting (user_id, notification_about_new_event, remind_about_event, remind_hour)
VALUES ('3c3f5623-c894-4cf8-b6fa-e5a3f02273ee', false, false, 1);

INSERT INTO users (id, username, password, role)
VALUES ('ef0a7ba7-7104-46d7-9213-6e6c2dbc8743' ,'adminUser@gmail.com', '$2a$12$JTqw3FO8CHof7u83i7yDZuwxb3uAqMdxhnQ5eGkrxDEwDBxraPXC.', 'ADMIN');

INSERT INTO notification_setting (user_id, notification_about_new_event, remind_about_event, remind_hour)
VALUES ('ef0a7ba7-7104-46d7-9213-6e6c2dbc8743', false, false, 1);



