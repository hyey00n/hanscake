CREATE TABLE cart_item (
    id                BIGINT NOT NULL AUTO_INCREMENT,
    member_id         BIGINT NOT NULL,
    product_option_id BIGINT NOT NULL,
    quantity          INT    NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_cart_item UNIQUE (member_id, product_option_id),
    CONSTRAINT fk_cart_item_member FOREIGN KEY (member_id) REFERENCES member (id),
    CONSTRAINT fk_cart_item_option FOREIGN KEY (product_option_id) REFERENCES product_option (id),
    CONSTRAINT ck_cart_item_quantity CHECK (quantity >= 1)
);
