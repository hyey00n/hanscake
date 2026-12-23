import { request } from './client';

// 가격과 품절 여부는 서버 값을 쓰고, 이미지 같은 나머지는 화면이 가진 값을 쓴다
export const mergeProducts = (cakes, products) =>
  cakes.map((cake) => {
    const product = products.find(({ id }) => id === cake.id);
    return product
      ? { ...cake, price: product.price, originalPrice: product.originalPrice, soldOut: product.soldOut }
      : cake;
  });

export const fetchProducts = () => request('GET', '/products');
