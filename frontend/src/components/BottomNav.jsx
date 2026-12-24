import React from 'react';
import './BottomNav.css';
import { ShoppingCart } from 'lucide-react';
import homeIcon from '../assets/icons/home_off.svg';
import homeActiveIcon from '../assets/icons/home_on.svg';
import myIcon from '../assets/icons/mypage_off.svg';
import myActiveIcon from '../assets/icons/mypage_on.svg';
import eventIcon from '../assets/icons/event_off.svg';
import eventActiveIcon from '../assets/icons/event_on.svg';

// 화면 아래에 고정된 메뉴. 지금 어떤 화면인지에 따라 다른 버튼을 보여 준다
const BottomNav = ({ currentPage, onNavigate, totalPrice = 0, hasCartItems, onAddToCart, onBuyNow }) => {
  
  // includes: 배열 안에 그 값이 들어 있으면 true
  const showNavigation = ['home', 'signature', 'event', 'points'].includes(currentPage);
  const showDetailButtons = currentPage === 'detail';
  const showCartButton = currentPage === 'cart' && hasCartItems;
  const showCheckoutButton = currentPage === 'checkout';
  // 로그인과 알림 화면에서는 아래 메뉴를 숨긴다
  const hideAll = ['login', 'alarm'].includes(currentPage);
  
  // null 을 돌려주면 화면에 아무것도 그리지 않는다
  if (hideAll) return null;

  return (
    <nav className="bottom-nav">
      
      {/* 기본 메뉴: 홈, 시그니처, 이벤트, 마이. 지금 있는 화면의 버튼만 색이 켜진다 */}
      {showNavigation && (
        <div className="nav-buttons">
          <button 
            className={currentPage === 'home' ? 'active' : ''}
            onClick={() => onNavigate('home')}
          >
            <img 
              src={currentPage === 'home' ? homeActiveIcon : homeIcon} 
              alt="홈" 
              className='icon' 
            />
            <span className="label">홈</span>
          </button>

          <button 
            className={currentPage === 'signature' ? 'active' : ''}
            onClick={() => onNavigate('signature')}
          >
            <img 
              src={currentPage === 'signature' ? myActiveIcon : myIcon} 
              alt="시그니처" 
              className='icon' 
            />
            <span className="label">시그니처</span>
          </button>

          <button 
            className={currentPage === 'event' ? 'active' : ''}
            onClick={() => onNavigate('event')}
          >
            <img 
              src={currentPage === 'event' ? eventActiveIcon : eventIcon} 
              alt="이벤트" 
              className='icon' 
            />
            <span className="label">이벤트</span>
          </button>

          <button 
            className={currentPage === 'points' ? 'active' : ''}
            onClick={() => onNavigate('points')}
          >
            <img 
              src={currentPage === 'points' ? myActiveIcon : myIcon} 
              alt="마이" 
              className='icon' 
            />
            <span className="label">마이</span>
          </button>
        </div>
      )}

{/* 상세 화면 버튼: 총 금액, 장바구니, 구매하기 */}
{showDetailButtons && (
  <div className="action-buttons-double">
    <div className="price-info">
      <div className="price-label">총 금액</div>
      <div className="price-value">{totalPrice.toLocaleString()}원</div>
    </div>
    <button 
      className="action-buttons-single"
      onClick={onAddToCart}
    >
      <ShoppingCart size={20} />
      <span>장바구니</span>
    </button>
    <button 
      className="buy-btn"
      onClick={onBuyNow}
    >
      구매하기
    </button>
  </div>
)}

      {/* 장바구니 화면 버튼. 담은 상품이 있을 때만 보인다 */}
      {showCartButton && (
        <div className="checkout-btn flex-center">
          <button onClick={() => onNavigate('checkout')}>
            주문하기
          </button>
        </div>
      )}

      {/* 결제 화면 버튼. form 에 적은 id 의 폼(CheckoutPage)을 제출한다. 버튼이 폼 밖에 있어도 된다 */}
      {showCheckoutButton && (
        <div className="checkout-btn flex-center">
          <button type="submit" form="checkout-form">
            결제하기
          </button>
        </div>
      )}
      
    </nav>
  );
};

export default BottomNav;