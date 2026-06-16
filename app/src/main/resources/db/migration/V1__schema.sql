CREATE TABLE member (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    name       VARCHAR(50) NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id)
);

CREATE TABLE coin_inventory (
    id        BIGINT NOT NULL,
    total     INT    NOT NULL,
    remaining INT    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_remaining_non_negative CHECK (remaining >= 0)
);

CREATE TABLE member_coin_holding (
    member_id BIGINT NOT NULL,
    held      INT    NOT NULL DEFAULT 0,
    applied   INT    NOT NULL DEFAULT 0,
    PRIMARY KEY (member_id),
    CONSTRAINT chk_held_range    CHECK (held >= 0 AND held <= 3),
    CONSTRAINT chk_applied_range CHECK (applied >= 0 AND applied <= held)
);

CREATE TABLE coupon (
    id                  BIGINT      NOT NULL AUTO_INCREMENT,
    coupon_type         VARCHAR(20) NOT NULL,
    winner_count        INT         NOT NULL,
    required_coin_count INT         NOT NULL DEFAULT 1,
    PRIMARY KEY (id),
    UNIQUE KEY uk_coupon_type (coupon_type)
);

CREATE TABLE entry (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    member_id  BIGINT      NOT NULL,
    coupon_id  BIGINT      NOT NULL,
    coin_count INT         NOT NULL,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_member_coupon (member_id, coupon_id),
    CONSTRAINT chk_coin_count_positive CHECK (coin_count >= 1)
);
