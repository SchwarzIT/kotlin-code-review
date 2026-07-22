DROP TABLE IF EXISTS basket_coupon;
DROP TABLE IF EXISTS baskets;
DROP TABLE IF EXISTS coupons;

CREATE TABLE coupons
(
    id             INT AUTO_INCREMENT PRIMARY KEY,
    code           VARCHAR(250)  NOT NULL UNIQUE,
    discount       NUMBER(10, 2) NOT NULL,
    min_basket_value NUMBER(10, 2) NOT NULL
);

CREATE TABLE baskets
(
    id                     INT AUTO_INCREMENT PRIMARY KEY,
    basket_value           NUMBER(10, 2) NOT NULL,
    applied_discount       NUMBER(10, 2) NOT NULL,
    application_successful BOOLEAN       NOT NULL
);

CREATE TABLE basket_coupon
(
    basket_id INT NOT NULL,
    coupon_id INT NOT NULL,
    PRIMARY KEY (basket_id, coupon_id),
    CONSTRAINT fk_basket_coupon_basket FOREIGN KEY (basket_id) REFERENCES baskets (id),
    CONSTRAINT fk_basket_coupon_coupon FOREIGN KEY (coupon_id) REFERENCES coupons (id)
);

INSERT INTO coupons (code, discount, min_basket_value)
VALUES ('TEST1', 10.00, 50.00),
       ('TEST2', 15.00, 100.00),
       ('TEST3', 20.00, 200.00);

INSERT INTO baskets (basket_value, applied_discount, application_successful)
VALUES (100.00, 0.00, FALSE),
       (250.00, 0.00, FALSE);
