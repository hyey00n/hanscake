package com.caperie.cart;

import com.caperie.product.ProductOption;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** 장바구니에 담긴 상품 한 줄. @Entity 는 DB 의 표(cart_item)와 연결된 클래스라는 뜻이다. */
@Entity
public class CartItem {

    // 번호는 저장할 때 DB 가 자동으로 붙여 준다.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long memberId;

    // 여러 장바구니 줄이 같은 옵션 하나를 가리킬 수 있다. LAZY 는 실제로 쓸 때 DB 에서 가져오라는 뜻이다.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ProductOption productOption;

    private int quantity;

    // JPA 가 DB 값으로 객체를 만들 때 쓰는 빈 생성자.
    protected CartItem() {
    }

    // 값만 바꾸면 된다. 트랜잭션이 끝날 때 JPA 가 바뀐 값을 DB 에 저장한다.
    public void changeQuantity(int newQuantity) {
        quantity = newQuantity;
    }

    // 이 줄의 금액 = 가격 × 수량.
    public int amount() {
        return productOption.getPrice() * quantity;
    }

    // 아래는 값을 꺼내 보는 메서드(getter).
    public Long getId() {
        return id;
    }

    public ProductOption getProductOption() {
        return productOption;
    }

    public int getQuantity() {
        return quantity;
    }
}
