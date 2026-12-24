import React from 'react';
import './HomePage.css';
import ProductInfo from '../components/ProductInfo';

// 시그니처 화면. 받은 상품을 두 줄짜리 격자로 보여 주고, 누르면 상세 화면으로 간다
const SignaturePage = ({ cakes, onCakeClick }) => {

  return (
    <div className="signature-page">
      <div className="cake-grid grid-2 grid">
          {cakes.map((category, index) => (
            <div key={index} className="category-item " onClick={()=> onCakeClick(category)}>
              <div className="category-image flex-center" style={{ background: category.color }}>
                <img src={category.image} alt={category.title} loading="lazy" />
              </div>
              <ProductInfo cake={category} />
              
            </div>
          ))}
      </div>
    </div>
  );
};

export default SignaturePage;