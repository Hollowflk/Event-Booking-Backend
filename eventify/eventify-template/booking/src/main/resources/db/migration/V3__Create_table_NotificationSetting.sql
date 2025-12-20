CREATE TABLE "notification_setting" (
    "id" UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    "user_id" UUID NOT NULL,
    "notification_about_new_event" boolean NOT NULL,
    "remind_about_event" boolean NOT NULL,
    "remind_hour" INT NOT NULL
);