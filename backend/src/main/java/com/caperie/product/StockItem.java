package com.caperie.product;

/** 재고를 바꿀 옵션 번호와 수량. */
public record StockItem(Long optionId, int quantity) {
}
