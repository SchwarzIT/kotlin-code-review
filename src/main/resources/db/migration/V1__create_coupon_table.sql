CREATE TABLE coupon (
    id               UUID PRIMARY KEY,
    code             VARCHAR(255) NOT NULL UNIQUE,
    discount         DECIMAL(10, 2) NOT NULL,
    min_basket_value DECIMAL(10, 2) NOT NULL
);

