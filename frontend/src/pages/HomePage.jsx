import React from 'react';
import { ChevronRight, Heart } from 'lucide-react';
import './HomePage.css';
import ProductInfo from '../components/ProductInfo';
import useDragScroll from '../hooks/useDragScroll';

// 홈 화면. 상품 목록과, 눌렀을 때 실행할 함수를 App 에서 props 로 받는다
const HomePage = ({ signatureCakes, newCakes, onCakeClick, onPageChange }) => {
  // 옆으로 넘기는 목록이 두 개라서 훅도 두 번 불러 따로 쓴다
  const brandListRef = useDragScroll();
  const categoryListRef = useDragScroll();

  return (
    <div className="home-page">
      {/* 맨 위 큰 배너 */}
      <div className="hero-banner">
        <div className="hero-overlay flex-column">
          <h1 className="hero-title">카페리와 함께하는<br />특별한 순간</h1>
          <p className="hero-subtitle">당신의 소중한 날을 더 달콤하게</p>
        </div>
        <img src="https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=1200&h=800&fit=crop" alt="메인 케이크" />
      </div>

      {/* 브랜드관: 마우스로 끌어서 옆으로 넘긴다 */}
      <section className='brands'>
        <ul className="mb-12 flex-between">
          <h2>브랜드관</h2>
          <button className="more-btn" onClick={() => onPageChange('signature')}>
            더보기 <ChevronRight size={16} />
          </button>
        </ul>
        
        <ul className="brand-list" ref={brandListRef}>
          <li className='godiva'></li>
          <li className='knotted'></li>
          <li className='dessert39'></li>
          <li className='bake'></li>
          <li className='twosome'></li>
          <li className='breadco'></li>
          <li className='starbucks'></li>
          <li className='godiva'></li>
          <li className='knotted'></li>
          <li className='dessert39'></li>
        </ul>
      </section>

      {/* 추천 상품: 마우스로 끌어서 옆으로 넘긴다 */}
      <section className="categories">
        <ul className="mb-12 flex-between">
          <h2>하나만 사도 무조건 무료배송</h2>
          <button className="more-btn" onClick={() => onPageChange('signature')}>
            더보기 <ChevronRight size={16} />
          </button>
        </ul>
        <ul className="category-scroll" ref={categoryListRef}>
          {/* map: 상품 배열을 하나씩 돌면서 화면으로 바꾼다. key 는 항목을 구분하는 값 */}
          {signatureCakes.map((category, index) => (
            <div key={index} className="category-item" onClick={()=> onCakeClick(category)}>
              <div className="category-image flex-center" style={{ background: category.color }}>
                <img src={category.image} alt={category.title} loading="lazy" />
              </div>
              <ProductInfo cake={category} />
            </div>
          ))}
        </ul>
      </section>
      
      {/* 신상품 목록 */}
      <section className="new-section">
        <div className="mb-12 flex-between">
          <h2>신상품</h2>
          <button className="more-btn" onClick={() => onPageChange('signature')}>
            더보기 <ChevronRight size={16} />
          </button>
        </div>
        <div className="cake-grid flex-column">
          {newCakes.map((cake) => (
            <div 
              key={cake.id} className="cake-card flex-row" onClick={() => onCakeClick(cake)}>
              {/* 배지 글자가 있는 상품만 배지를 보여 준다 */}
              {cake.badge && <span className={`badge ${cake.badge}`}>
                {cake.badgeText || cake.badge}
              </span>}
              <div className="cake-image">
                <img src={cake.image} alt={cake.name} loading="lazy" />
                {/* stopPropagation: 하트를 눌렀을 때 상세 화면으로 넘어가지 않게 막는다 */}
                <button className="wishlist-btn flex-center" onClick={(e) => e.stopPropagation()}>
                  <Heart size={20} />
                </button>
              </div>
              <ProductInfo cake={cake} />
            </div>
          ))}
        </div>
      </section>
      
      {/* 맨 아래 회사 정보 */}
      <section className='home-footer'>
        <p>경기 안양시 동안구 시민대로 401 대륭테크노타운 15차 B111호 (관양2동 224-5) 카페리 사업자등록번호 222-88-63183 | 통신판매업신고 제2213-대구동구-1139호 | 대표이사 정혜윤</p>
        <p>Copyright 2014© caperie. All Right Reserved</p>
      </section>
    </div>
  );
};

export default HomePage;