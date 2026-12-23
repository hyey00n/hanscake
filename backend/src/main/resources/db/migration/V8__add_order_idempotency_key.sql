-- 같은 회원이 같은 키로 보낸 주문은 한 건만 저장한다.
ALTER TABLE orders
    ADD COLUMN idempotency_key VARCHAR(64) NULL,
    ADD CONSTRAINT uk_orders_idempotency_key UNIQUE (member_id, idempotency_key);
