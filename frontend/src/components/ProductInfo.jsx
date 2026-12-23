import React from 'react';
import { getDiscountRate } from '../utils/price';
import './ProductInfo.css';

// 홈과 시그니처 화면에서 함께 쓰는 상품 정보
function ProductInfo({ cake }) {
  return (
    <div>
      <h3 className="category-brand">{cake.brand}</h3>
      <p className="category-title">{cake.title}</p>
      <p className="category-expected">예상구매가</p>
      <div className="category-price-info flex-row">
        <span className="category-discount">
          {getDiscountRate(cake.originalPrice, cake.price)}%
        </span>
        <span className="category-sale">{cake.originalPrice.toLocaleString()}원</span>
        <span className="category-price">{cake.price.toLocaleString()}원</span>
      </div>
      <span className="category-badge">{cake.soldOut ? '품절' : '무료배송'}</span>
    </div>
  );
}

export default ProductInfo;
