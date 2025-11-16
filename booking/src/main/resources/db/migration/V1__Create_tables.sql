-- Создание основных таблиц для БД
CREATE TABLE "users"(
    "id" BIGINT NOT NULL,
    "username" VARCHAR(255) NOT NULL,
    "password" VARCHAR(255) NOT NULL,
    "role" VARCHAR(255) NOT NULL,
    "first_name" VARCHAR(255) NOT NULL,
    "last_name" VARCHAR(255) NOT NULL,
    "patronymic" VARCHAR(255) NULL,
    "birthday" DATE NOT NULL,
    "email" VARCHAR(255) NOT NULL
);
ALTER TABLE
    "users" ADD PRIMARY KEY("id");
ALTER TABLE
    "users" ADD CONSTRAINT "users_username_unique" UNIQUE("username");
CREATE TABLE "booking"(
    "id" BIGINT NOT NULL,
    "user_id" BIGINT NOT NULL,
    "events_id" BIGINT NOT NULL,
    "events_name" VARCHAR(255) NOT NULL,
    "events_description" BIGINT NOT NULL,
    "events_date" DATE NOT NULL,
    "events_time" TIMESTAMP(0) WITHOUT TIME ZONE NOT NULL
);
ALTER TABLE
    "booking" ADD PRIMARY KEY("id");
CREATE TABLE "admin"(
    "id" BIGINT NOT NULL,
    "username" VARCHAR(255) NOT NULL,
    "password" VARCHAR(255) NOT NULL,
    "role" VARCHAR(255) NOT NULL
);
ALTER TABLE
    "admin" ADD PRIMARY KEY("id");
ALTER TABLE
    "admin" ADD CONSTRAINT "admin_username_unique" UNIQUE("username");
CREATE TABLE "events"(
    "id" BIGINT NOT NULL,
    "name" VARCHAR(255) NOT NULL,
    "description" VARCHAR(255) NOT NULL,
    "price" INTEGER NOT NULL,
    "date" DATE NOT NULL,
    "time" TIMESTAMP(0) WITHOUT TIME ZONE NOT NULL,
    "category" VARCHAR(255) NOT NULL,
    "location_id" BIGINT NOT NULL
);
ALTER TABLE
    "events" ADD PRIMARY KEY("id");
CREATE TABLE "location"(
    "id" BIGINT NOT NULL,
    "address" VARCHAR(255) NOT NULL,
    "name" VARCHAR(255) NOT NULL
);
ALTER TABLE
    "location" ADD PRIMARY KEY("id");
ALTER TABLE
    "events" ADD CONSTRAINT "events_location_id_foreign" FOREIGN KEY("location_id") REFERENCES "location"("id");
ALTER TABLE
    "booking" ADD CONSTRAINT "booking_events_id_foreign" FOREIGN KEY("events_id") REFERENCES "events"("id");
ALTER TABLE
    "booking" ADD CONSTRAINT "booking_user_id_foreign" FOREIGN KEY("user_id") REFERENCES "users"("id");