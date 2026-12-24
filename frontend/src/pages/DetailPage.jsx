import React, { useState } from 'react';
import { Heart, Share2, Star, Minus, Plus } from 'lucide-react';
import './DetailPage.css';
import { getRelatedCakes } from '../data/cakesData';
import { getSizeOptions, getSizeOption } from '../utils/price';

// 상품 상세 화면. 수량과 사이즈는 아래 메뉴(BottomNav)의 총 금액에도 필요해서 부모인 App 이 가지고 있다
const DetailPage = ({ 
  cake, 
  quantity,
  setQuantity,
  selectedSize,
  setSelectedSize,
  onCakeClick,
}) => {
  // 지금 열린 탭: 'info'(상품정보) 또는 'reviews'(후기). 이 화면에서만 쓰므로 여기에 둔다
  const [activeTab, setActiveTab] = useState('info');

  // cake?.relatedProducts: cake 가 없어도 오류를 내지 않는다. || [] 는 값이 없으면 빈 배열을 쓴다는 뜻
  const relatedCakes = getRelatedCakes(cake?.relatedProducts || []);

  // 기준 가격으로 1호, 2호, 3호의 가격을 만든다
  const sizeOptions = getSizeOptions(cake.price);

  // 화면에 보여 줄 예시 후기 (서버에서 받은 값이 아니다)
  const reviews = [
    {
      id: 1,
      user: '김민지',
      rating: 5,
      comment: '생일 파티용으로 주문했는데 손님들 모두 맛있다고 칭찬했어요!',
      date: '2024.01.15',
      images: []
    },
    {
      id: 2,
      user: '박준호',
      rating: 5,
      comment: '신선하고 예뻐요. 포장도 꼼꼼하게 잘 되어 있었습니다.',
      date: '2024.01.12',
      images: []
    }
  ];

  // 수량 바꾸기. 1보다 작아지지 않게 막는다
  const handleQuantityChange = (type) => {
    if (type === 'minus' && quantity > 1) {
      setQuantity(quantity - 1);
    } else if (type === 'plus') {
      setQuantity(quantity + 1);
    }
  };

  // 총 금액은 state 로 저장하지 않고 그릴 때마다 계산한다. 사이즈나 수량이 바뀌면 저절로 맞는다
  const totalPrice = getSizeOption(cake.price, selectedSize).price * quantity;

  return (
    <div className="detail-page">
      {/* 상품 사진 */}
      <div className="product-images">
        <div className="main-image">
          <img src={cake?.image} alt={cake?.name} />
          <div className="image-actions">
            <button className="action-btn">
              <Heart size={22} />
            </button>
            <button className="action-btn">
              <Share2 size={22} />
            </button>
          </div>
        </div>
      </div>

      {/* 상품 정보 */}
      <div className="product-info">
        <div className="product-header">
          <div className="product-meta">
            <span className="product-brand">{cake?.brand}</span>
            <div className="product-rating">
              <Star size={16} fill="#FFD700" color="#FFD700" />
              <span>{cake?.rating}</span>
              <span className="review-count">({cake?.reviewCount})</span>
            </div>
          </div>
          <h1 className="product-title">{cake?.name}</h1>
          <p className="product-description">{cake?.description}</p>
        </div>

        {/* 사이즈 고르기: 고른 버튼에만 active 클래스를 붙여 색을 바꾼다 */}
        <div className="option-section">
          <h3 className="option-title">사이즈 선택</h3>
          <div className="size-options">
            {sizeOptions.map((option) => (
              <button
                key={option.size}
                className={`size-option ${selectedSize === option.size ? 'active' : ''}`}
                onClick={() => setSelectedSize(option.size)}
              >
                <div className="size-info">
                  <span className="size-label">{option.size}</span>
                  <span className="size-serves">{option.serves}</span>
                </div>
                <span className="size-price">{option.price.toLocaleString()}원</span>
              </button>
            ))}
          </div>
        </div>

        {/* 수량 고르기: 1개일 때는 빼기 버튼을 누를 수 없다 */}
        <div className="quantity-section">
          <h3 className="option-title">수량</h3>
          <div className="quantity-control">
            <button onClick={() => handleQuantityChange('minus')} disabled={quantity <= 1}>
              <Minus size={18} />
            </button>
            <span>{quantity}</span>
            <button onClick={() => handleQuantityChange('plus')}>
              <Plus size={18} />
            </button>
          </div>
        </div>

        {/* 총 금액 */}
        <div className="total-price-section">
          <div className="total-label">총 금액</div>
          <div className="total-amount">{totalPrice.toLocaleString()}원</div>
        </div>

        {/* 탭 버튼 */}
        <div className="tabs">
          <button
            className={`tab ${activeTab === 'info' ? 'active' : ''}`}
            onClick={() => setActiveTab('info')}
          >
            상품정보
          </button>
          <button
            className={`tab ${activeTab === 'reviews' ? 'active' : ''}`}
            onClick={() => setActiveTab('reviews')}
          >
            후기 ({cake?.reviewCount})
          </button>
        </div>

        {/* 탭 내용: && 앞의 조건이 맞을 때만 뒤의 화면을 보여 준다 */}
        <div className="tab-content">
          {activeTab === 'info' && (
            <div className="info-content">
              <div className="info-item">
                <h4>제품 특징</h4>
                <ul>
                  {cake?.features?.map((feature, idx) => (
                    <li key={idx}>{feature}</li>
                  ))}
                </ul>
              </div>
              <div className="info-item">
                <h4>보관 방법</h4>
                <p>{cake?.storage}</p>
              </div>
              <div className="info-item">
                <h4>배송 안내</h4>
                <p>{cake?.delivery}</p>
              </div>
            </div>
          )}

          {activeTab === 'reviews' && (
            <div className="reviews-content">
              <div className="review-summary">
                <div className="rating-overview">
                  <div className="rating-score">{cake?.rating}</div>
                  <div className="rating-stars">
                    {/* 별 5개를 그리려고 빈 칸 5개짜리 배열을 만들어 돌린다 */}
                    {[...Array(5)].map((_, i) => (
                      <Star key={i} size={20} fill="#FFD700" color="#FFD700" />
                    ))}
                  </div>
                  <div className="rating-count">{cake?.reviewCount}개의 후기</div>
                </div>
              </div>

              <div className="review-list">
                {reviews.map((review) => (
                  <div key={review.id} className="review-item">
                    <div className="review-header">
                      <div>
                        <span className="review-user">{review.user}</span>
                        <div className="review-stars">
                          {[...Array(review.rating)].map((_, i) => (
                            <Star key={i} size={14} fill="#FFD700" color="#FFD700" />
                          ))}
                        </div>
                      </div>
                      <span className="review-date">{review.date}</span>
                    </div>
                    <p className="review-text">{review.comment}</p>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>

        {/* 추천 상품: 누르면 그 상품의 상세로 바뀐다 */}
        <div className="related-section">
          <h3>이런 케이크는 어떠세요?</h3>
          <div className="related-grid">
            {relatedCakes.map((item) => (
              <div key={item.id} className="related-item" onClick={() => onCakeClick(item)}>
                <div className="related-image">
                  <img src={item.image} alt={item.name} />
                </div>
                <h4>{item.name}</h4>
                <p>{item.price.toLocaleString()}원</p>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* 아래 메뉴에 내용이 가려지지 않게 비워 두는 공간 */}
      <div style={{ height: '100px' }}></div>
    </div>
  );
};

export default DetailPage;