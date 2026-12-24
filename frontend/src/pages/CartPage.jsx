import React from 'react';
import { Trash2, Plus, Minus } from 'lucide-react';
import './CartPage.css';
import { getOrderPrice } from '../utils/price';

// 장바구니 화면. 장바구니 값은 App 이 가지고 있고, 여기서는 보여 주고 "바꿔 달라"고 알리기만 한다
const CartPage = ({ cartItems = [], onUpdateQuantity, onRemoveItem }) => {
  
  // 상품 금액, 배송비, 총 금액을 한 번에 계산해서 꺼내 쓴다
  const { totalPrice, deliveryFee, finalPrice } = getOrderPrice(cartItems);

  // + 를 누르면 1 더하고, - 를 누르면 1 뺀다. 1보다 작아지면 아무 일도 하지 않는다
  const handleQuantityChange = (item, type) => {
    const newQuantity = type === 'plus' ? item.quantity + 1 : item.quantity - 1;
    if (newQuantity >= 1) {
      onUpdateQuantity(item.id, item.selectedSize, newQuantity);
    }
  };

  // 담은 상품이 없으면 안내 문구만 보여 주고 여기서 끝낸다
  if (cartItems.length === 0) {
    return (
      <div className="cart-page">
        <div className="empty-cart">
          <p>장바구니가 비어있습니다</p>
        </div>
      </div>
    );
  }

  return (
    <div className="cart-page">
      <div className="cart-items">
        {/* 같은 상품도 사이즈가 다르면 다른 줄이므로 key 에 번호와 사이즈를 함께 쓴다 */}
        {cartItems.map((item) => (
          <div key={`${item.id}-${item.selectedSize}`} className="cart-item">
            <div className="item-image">
              <img src={item.image} alt={item.name} />
            </div>
            <div className="item-info">
              <div className="item-brand">{item.brand}</div>
              <h3>{item.name}</h3>
              <p className="item-option">{item.selectedSize} ({item.serves})</p>
              <div className="item-controls">
                <div className="quantity-control">
                  <button onClick={() => handleQuantityChange(item, 'minus')}>
                    <Minus size={16} />
                  </button>
                  <span>{item.quantity}</span>
                  <button onClick={() => handleQuantityChange(item, 'plus')}>
                    <Plus size={16} />
                  </button>
                </div>
                <button 
                  className="delete-btn"
                  onClick={() => onRemoveItem(item.id, item.selectedSize)}
                >
                  <Trash2 size={18} />
                </button>
              </div>
            </div>
            <div className="item-price">
              {(item.price * item.quantity).toLocaleString()}원
            </div>
          </div>
        ))}
      </div>

      {/* 금액 정리 */}
      <div className="cart-summary">
        <div className="summary-row">
          <span>상품 금액</span>
          <span>{totalPrice.toLocaleString()}원</span>
        </div>
        <div className="summary-row">
          <span>배송비</span>
          <span>{deliveryFee === 0 ? '무료' : deliveryFee.toLocaleString() + '원'}</span>
        </div>
        {/* 5만 원이 안 되면 무료배송 기준을 알려 준다 */}
        {totalPrice < 50000 && (
          <div className="delivery-notice">
            50,000원 이상 구매 시 무료배송
          </div>
        )}
        <div className="summary-row total">
          <span>총 금액</span>
          <span>{finalPrice.toLocaleString()}원</span>
        </div>
      </div>

      {/* 아래 메뉴에 내용이 가려지지 않게 비워 두는 공간 */}
      <div style={{ height: '80px' }}></div>
    </div>
  );
};

export default CartPage;