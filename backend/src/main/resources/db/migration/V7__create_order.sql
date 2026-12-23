-- ORDER는 SQL 예약어라 orders로 짓는다.
CREATE TABLE orders (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    order_number   VARCHAR(30)  NOT NULL,
    member_id      BIGINT       NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    receiver_name  VARCHAR(30)  NOT NULL,
    phone          VARCHAR(20)  NOT NULL,
    address        VARCHAR(200) NOT NULL,
    address_detail VARCHAR(100) NULL,
    message        VARCHAR(200) NULL,
    items_amount   INT          NOT NULL,
    delivery_fee   INT          NOT NULL,
    total_amount   INT          NOT NULL,
    created_at     DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_orders_order_number UNIQUE (order_number),
    CONSTRAINT fk_orders_member FOREIGN KEY (member_id) REFERENCES member (id)
);

-- 상품 이름과 가격은 주문 당시 값을 복사해, 나중에 상품이 바뀌어도 주문 내역을 유지한다.
CREATE TABLE order_item (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    order_id          BIGINT       NOT NULL,
    product_option_id BIGINT       NOT NULL,
    product_name      VARCHAR(100) NOT NULL,
    option_size       VARCHAR(10)  NOT NULL,
    unit_price        INT          NOT NULL,
    quantity          INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders (id),
    CONSTRAINT fk_order_item_option FOREIGN KEY (product_option_id) REFERENCES product_option (id)
);
