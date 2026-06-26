# Event Booking Backend

Backend-приложение для бронирования мероприятий. Проект предоставляет REST API для регистрации пользователей, управления мероприятиями и оформления бронирований.

## Возможности

* Регистрация и авторизация пользователей
* Аутентификация с использованием JWT
* Разграничение доступа по ролям
* Создание, редактирование и удаление мероприятий
* Бронирование мероприятий пользователями
* Получение списка мероприятий с пагинацией
* Email-уведомления о предстоящих мероприятиях
* Автоматическая отправка уведомлений по расписанию (Quartz Scheduler)
* Документация API через Swagger/OpenAPI

## Стек технологий

* Java
* Spring Boot
* Spring Security
* JWT
* PostgreSQL
* Flyway
* Quartz Scheduler
* Swagger / OpenAPI
* Maven

## Архитектура

Проект построен по многослойной архитектуре:

* Controller - обработка HTTP-запросов
* Service - бизнес-логика
* Repository — работа с базой данных
* Entity / DTO — модели данных
* Security — аутентификация и авторизация

## Запуск проекта

### Требования

* Java 21
* PostgreSQL
* Maven

### Запуск

```bash
git clone https://github.com/Hollowflk/Event-Booking-Backend.git

cd Event-Booking-Backend

./mvnw spring-boot:run
```

## Документация API

После запуска проекта Swagger доступен по адресу:

```
http://localhost:8080/swagger-ui/index.html
```

## Основной функционал

* Управление пользователями
* Управление мероприятиями
* Бронирование мероприятий
* Авторизация по JWT
* Email-уведомления
* Планировщик задач

## Используемые технологии

* Spring MVC
* Spring Data JPA
* Spring Security
* PostgreSQL
* Flyway
* Quartz
* Swagger/OpenAPI
