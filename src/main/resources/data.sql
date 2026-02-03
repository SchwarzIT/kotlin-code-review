DROP TABLE IF EXISTS basket_coupon;
DROP TABLE IF EXISTS coupon;
DROP TABLE IF EXISTS basket;

CREATE TABLE coupon (
                        id               BIGINT AUTO_INCREMENT PRIMARY KEY,
                        code             VARCHAR(255) NOT NULL UNIQUE,
                        discount         DECIMAL(10, 2) NOT NULL,
                        min_basket_value DECIMAL(10, 2) NOT NULL
);

INSERT INTO coupon (code, discount, min_basket_value) VALUES
                                                          ('SAVE10', 10.00, 50.00),
                                                          ('SUMMER20', 20.00, 100.00),
                                                          ('WELCOME5', 5.00, 0.00),
                                                          ('MEGA50', 50.00, 200.00);

CREATE TABLE basket (
                        id             BIGINT AUTO_INCREMENT PRIMARY KEY,
                        amount         DECIMAL(10, 2) NOT NULL,
                        total_discount DECIMAL(10, 2) NOT NULL DEFAULT 0.00
);

INSERT INTO basket (amount, total_discount) VALUES (40.00, 0.00);

INSERT INTO basket (amount, total_discount) VALUES (100.00, 10.00);

INSERT INTO basket (amount, total_discount) VALUES (200.00, 20.00);

CREATE TABLE basket_coupon (
                               id              BIGINT AUTO_INCREMENT PRIMARY KEY,
                               basket_id       BIGINT NOT NULL,
                               coupon_id       BIGINT NOT NULL,
                               coupon_code     VARCHAR(50) NOT NULL,
                               discount_amount DECIMAL(10, 2) NOT NULL,
                               applied_at      TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

                               FOREIGN KEY (basket_id) REFERENCES basket(id)
);

INSERT INTO basket_coupon (basket_id, coupon_id, coupon_code, discount_amount, applied_at)
VALUES (2, 1, 'SAVE10', 10.00, CURRENT_TIMESTAMP());

INSERT INTO basket_coupon (basket_id, coupon_id, coupon_code, discount_amount, applied_at)
VALUES (3, 2, 'SUMMER20', 20.00, CURRENT_TIMESTAMP());