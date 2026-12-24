import React from 'react';
import { User, Heart, ShoppingBag, Settings, ChevronRight, Gift } from 'lucide-react';
import './PointsPage.css';

// 마이 화면. 로그인했는지에 따라 인사말이 달라진다
const PointsPage = ({ isLoggedIn }) => {
  // 메뉴를 배열로 만들어 두면 아래에서 map 으로 한 번에 그릴 수 있다
  const menuItems = [
    { icon: ShoppingBag, label: '주문 내역', page: 'orders' },
    { icon: Heart, label: '찜한 상품', page: 'wishlist' },
    { icon: Gift, label: '쿠폰함', page: 'coupons' },
    { icon: Settings, label: '설정', page: 'settings' }
  ];

  return (
    <div className="points-page">
      {/* 내 정보 */}
      <div className="user-profile">
        <div className="profile-avatar">
          <User size={40} />
        </div>
        <div className="profile-info">
          <h2>{isLoggedIn ? '반가워요!' : '로그인이 필요합니다'}</h2>
          <p>{isLoggedIn ? '오늘도 달콤한 하루 되세요' : '로그인하고 다양한 혜택을 받아보세요'}</p>
        </div>
      </div>

      {/* 적립금과 쿠폰 */}
      <div className="points-card">
        <div className="points-item">
          <span className="points-label">적립금</span>
          <span className="points-value">0원</span>
        </div>
        <div className="points-divider"></div>
        <div className="points-item">
          <span className="points-label">쿠폰</span>
          <span className="points-value">0개</span>
        </div>
      </div>

      {/* 메뉴 목록 */}
      <div className="menu-section">
        {menuItems.map((item, index) => {
          // 컴포넌트로 쓰려면 이름이 대문자로 시작해야 해서 Icon 에 담는다
          const Icon = item.icon;
          return (
            <button key={index} className="menu-item">
              <div className="menu-icon">
                <Icon size={25} />
              </div>
              <span>{item.label}</span>
              <ChevronRight className="menu-arrow" size={24} />
            </button>
          );
        })}
      </div>


    </div>
  );
};

export default PointsPage;