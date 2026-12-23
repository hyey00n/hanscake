import React from 'react';
import './HomePage.css';
import ProductInfo from '../components/ProductInfo';
import { signatureCakesData } from '../data/cakesData';

const SignaturePage = ({ onCakeClick }) => {

  return (
    <div className="signature-page">
      <div className="cake-grid grid-2 grid">
          {signatureCakesData.map((category, index) => (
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