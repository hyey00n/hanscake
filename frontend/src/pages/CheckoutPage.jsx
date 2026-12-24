import React, { useState } from 'react';
import { ChevronRight, CreditCard, Smartphone } from 'lucide-react';
import './CheckoutPage.css';
import { isApiEnabled } from '../api/client';
import { getOrderPrice } from '../utils/price';

// 주문/결제 화면. 배송 정보, 결제 수단, 약관 동의를 받는다
const CheckoutPage = ({ cartItems = [], onOrder }) => {
  // 입력칸이 여러 개라 객체 하나에 모아 둔다
  const [deliveryInfo, setDeliveryInfo] = useState({
    name: '',
    phone: '',
    address: '',
    addressDetail: '',
    message: ''
  });

  // 주문을 보내는 중인지. 두 번 눌러도 주문이 한 번만 가게 한다
  const [isOrdering, setIsOrdering] = useState(false);
  // 고른 결제 수단: 'card', 'kakao', 'toss'
  const [paymentMethod, setPaymentMethod] = useState('card');
  // 약관마다 동의했는지 (true 면 동의)
  const [agreements, setAgreements] = useState({
    terms: false,
    privacy: false,
    refund: false
  });

  const { totalPrice, deliveryFee, finalPrice } = getOrderPrice(cartItems);

  // 전체 동의 여부는 개별 항목에서 계산한다. every: 모두 true 일 때만 true
  const agreedAll = Object.values(agreements).every(Boolean);

  // 누른 약관 하나만 반대로 바꾼다. ...prev 는 나머지를 그대로 둔다는 뜻
  const handleAgreementChange = (key) => {
    setAgreements(prev => ({
      ...prev,
      [key]: !prev[key]
    }));
  };

  // 전체 동의를 누르면 세 약관을 한꺼번에 켜거나 끈다
  const handleAgreeAll = () => {
    const newValue = !agreedAll;
    setAgreements({
      terms: newValue,
      privacy: newValue,
      refund: newValue
    });
  };

  // 결제하기를 눌렀을 때 실행된다
  const handleSubmit = async (e) => {
    // 폼을 제출하면 페이지가 새로고침되는 기본 동작을 막는다
    e.preventDefault();
    if (!agreedAll) {
      alert('필수 약관에 모두 동의해주세요.');
      return;
    }
    
    // 서버 없이 보는 데모에서는 안내만 띄우고 끝낸다
    if (!isApiEnabled()) {
      alert(`주문이 완료되었습니다!\n총 ${finalPrice.toLocaleString()}원`);
      return;
    }

    // 이미 보내는 중이면 다시 보내지 않는다
    if (isOrdering) return;
    setIsOrdering(true);
    // await: 주문과 결제가 끝날 때까지 기다린다. 실패하면 null 이 온다
    const paidAmount = await onOrder(deliveryInfo);
    setIsOrdering(false);
    if (paidAmount !== null) alert(`주문이 완료되었습니다!\n총 ${paidAmount.toLocaleString()}원`);
  };

  return (
    <div className="checkout-page">
      <form id="checkout-form" onSubmit={handleSubmit}>
        {/* 주문 상품 */}
        <section className="checkout-section">
          <h2 className="section-title">주문 상품</h2>
          <div className="order-items">
            {cartItems.map((item) => (
              <div key={`${item.id}-${item.selectedSize}`} className="order-item">
                <div className="item-image">
                  <img src={item.image} alt={item.name} />
                </div>
                <div className="item-info">
                  <div className="item-brand">{item.brand}</div>
                  <h3>{item.name}</h3>
                  <p className="item-option">{item.selectedSize} ({item.serves})</p>
                  <p className="item-quantity">수량: {item.quantity}개</p>
                </div>
                <div className="item-price">
                  {(item.price * item.quantity).toLocaleString()}원
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* 배송 정보: 입력할 때마다 deliveryInfo 에서 그 칸만 바꾼다 */}
        <section className="checkout-section">
          <h2 className="section-title">배송 정보</h2>
          <div className="form-group">
            <label>이름 *</label>
            <input
              type="text"
              value={deliveryInfo.name}
              onChange={(e) => setDeliveryInfo({...deliveryInfo, name: e.target.value})}
              placeholder="받는 분 이름"
              required
            />
          </div>
          <div className="form-group">
            <label>연락처 *</label>
            <input
              type="tel"
              value={deliveryInfo.phone}
              onChange={(e) => setDeliveryInfo({...deliveryInfo, phone: e.target.value})}
              placeholder="010-0000-0000"
              required
            />
          </div>
          <div className="form-group">
            <label>주소 *</label>
            <div className="address-input">
              <input
                type="text"
                value={deliveryInfo.address}
                onChange={(e) => setDeliveryInfo({...deliveryInfo, address: e.target.value})}
                placeholder="주소 검색"
                required
              />
              <button type="button" className="address-search-btn">주소 검색</button>
            </div>
            <input
              type="text"
              value={deliveryInfo.addressDetail}
              onChange={(e) => setDeliveryInfo({...deliveryInfo, addressDetail: e.target.value})}
              placeholder="상세 주소"
              className="address-detail"
            />
          </div>
          <div className="form-group">
            <label>배송 메시지</label>
            <textarea
              value={deliveryInfo.message}
              onChange={(e) => setDeliveryInfo({...deliveryInfo, message: e.target.value})}
              placeholder="배송 시 요청사항을 입력해주세요"
              rows="3"
            />
          </div>
        </section>

        {/* 결제 수단. type="button" 이 없으면 누를 때 폼이 제출된다 */}
        <section className="checkout-section">
          <h2 className="section-title">결제 수단</h2>
          <div className="payment-methods">
            <button
              type="button"
              className={`payment-method ${paymentMethod === 'card' ? 'active' : ''}`}
              onClick={() => setPaymentMethod('card')}
            >
              <CreditCard size={24} />
              <span>신용/체크카드</span>
          
            </button>
            <button
              type="button"
              className={`payment-method ${paymentMethod === 'kakao' ? 'active' : ''}`}
              onClick={() => setPaymentMethod('kakao')}
            >
              <div className="kakao-icon">K</div>
              <span>카카오페이</span>
             
            </button>
            <button
              type="button"
              className={`payment-method ${paymentMethod === 'toss' ? 'active' : ''}`}
              onClick={() => setPaymentMethod('toss')}
            >
              <Smartphone size={24} />
              <span>토스페이</span>
             
            </button>
          </div>
        </section>

        {/* 결제 금액 */}
        <section className="checkout-section">
          <h2 className="section-title">결제 금액</h2>
          <div className="price-summary">
            <div className="price-row">
              <span>상품 금액</span>
              <span>{totalPrice.toLocaleString()}원</span>
            </div>
            <div className="price-row">
              <span>배송비</span>
              <span>{deliveryFee === 0 ? '무료' : deliveryFee.toLocaleString() + '원'}</span>
            </div>
            <div className="price-row total">
              <span>총 결제 금액</span>
              <span className="total-price">{finalPrice.toLocaleString()}원</span>
            </div>
          </div>
        </section>

        {/* 약관 동의 */}
        <section className="checkout-section">
          <div className="agreement-all">
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={agreedAll}
                onChange={handleAgreeAll}
              />
              <span className="checkbox-custom"></span>
              <span className="agreement-text">전체 동의</span>
            </label>
          </div>
          <div className="agreements">
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={agreements.terms}
                onChange={() => handleAgreementChange('terms')}
              />
              <span className="checkbox-custom"></span>
              <span className="agreement-text">
                구매 조건 및 이용약관 동의 (필수)
                <button type="button" className="agreement-detail">
                  <ChevronRight size={16} />
                </button>
              </span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={agreements.privacy}
                onChange={() => handleAgreementChange('privacy')}
              />
              <span className="checkbox-custom"></span>
              <span className="agreement-text">
                개인정보 수집 및 이용 동의 (필수)
                <button type="button" className="agreement-detail">
                  <ChevronRight size={16} />
                </button>
              </span>
            </label>
            <label className="checkbox-label">
              <input
                type="checkbox"
                checked={agreements.refund}
                onChange={() => handleAgreementChange('refund')}
              />
              <span className="checkbox-custom"></span>
              <span className="agreement-text">
                취소/환불 정책 동의 (필수)
                <button type="button" className="agreement-detail">
                  <ChevronRight size={16} />
                </button>
              </span>
            </label>
          </div>
        </section>

        {/* 아래 메뉴에 내용이 가려지지 않게 비워 두는 공간 */}
        <div style={{ height: '80px' }}></div>
      </form>
    </div>
  );
};

export default CheckoutPage;