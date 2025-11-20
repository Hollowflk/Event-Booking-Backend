-- Создание основных таблиц для БД
CREATE TABLE "users"(
    "id" BIGINT NOT NULL,
    "username" VARCHAR(255) NOT NULL,
    "password" VARCHAR(255) NOT NULL,
    "role" VARCHAR(255) NOT NULL
);
ALTER TABLE
    "users" ADD PRIMARY KEY("id");
ALTER TABLE
    "users" ADD CONSTRAINT "users_username_unique" UNIQUE("username");
CREATE TABLE "booking"(
    "id" BIGINT NOT NULL,
    "user_id" BIGINT NOT NULL,
    "events_id" BIGINT NOT NULL,
    "booking_places" BIGINT NOT NULL,
    "time_create" TIMESTAMP(0) WITHOUT TIME ZONE NOT NULL,
    "confirmation_time" TIMESTAMP(0) WITHOUT TIME ZONE NOT NULL,
    "confirm_status" VARCHAR(255) NOT NULL
);
ALTER TABLE
    "booking" ADD PRIMARY KEY("id");
CREATE TABLE "events"(
    "id" BIGINT NOT NULL,
    "name" VARCHAR(255) NOT NULL,
    "description" VARCHAR(255) NOT NULL,
    "information" VARCHAR(255) NOT NULL,
    "date" DATE NOT NULL,
    "time" TIME(0) WITHOUT TIME ZONE NOT NULL,
    "places" BIGINT NOT NULL,
    "available_places" BIGINT NOT NULL,
    "is_available" BOOLEAN NOT NULL
);
ALTER TABLE
    "events" ADD PRIMARY KEY("id");
ALTER TABLE
    "booking" ADD CONSTRAINT "booking_events_id_foreign" FOREIGN KEY("events_id") REFERENCES "events"("id");
ALTER TABLE
    "booking" ADD CONSTRAINT "booking_user_id_foreign" FOREIGN KEY("user_id") REFERENCES "users"("id");