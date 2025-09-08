CREATE TABLE profile
(
    sub          UUID NOT NULL,
    display_name VARCHAR(255),
    email        VARCHAR(255),
    avatar_url   VARCHAR(255),
    bio          VARCHAR(255),
    locale       VARCHAR(255),
    created_at   TIMESTAMP WITHOUT TIME ZONE,
    updated_at   TIMESTAMP WITHOUT TIME ZONE,
    CONSTRAINT pk_profile PRIMARY KEY (sub)
);