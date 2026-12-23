CREATE TABLE product_option (
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    product_id BIGINT      NOT NULL,
    size       VARCHAR(10) NOT NULL,
    serves     VARCHAR(20) NOT NULL,
    price      INT         NOT NULL,
    stock      INT         NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_product_option_size UNIQUE (product_id, size),
    CONSTRAINT fk_product_option_product FOREIGN KEY (product_id) REFERENCES product (id),
    CONSTRAINT ck_product_option_stock CHECK (stock >= 0)
);
