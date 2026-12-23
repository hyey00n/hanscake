CREATE TABLE product (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    brand_id       BIGINT       NOT NULL,
    name           VARCHAR(100) NOT NULL,
    subtitle       VARCHAR(200) NOT NULL,
    description    VARCHAR(1000) NOT NULL,
    category       VARCHAR(30)  NOT NULL,
    badge          VARCHAR(20)  NULL,
    original_price INT          NOT NULL,
    base_price     INT          NOT NULL,
    image_name     VARCHAR(100) NOT NULL,
    color          VARCHAR(7)   NOT NULL,
    storage_info   VARCHAR(200) NOT NULL,
    delivery_info  VARCHAR(200) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_product_brand FOREIGN KEY (brand_id) REFERENCES brand (id)
);
