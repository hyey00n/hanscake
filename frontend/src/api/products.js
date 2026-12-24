import { request } from './client';

// 화면이 가진 상품과 서버가 준 상품을 하나로 합친다.
// 가격과 품절 여부는 서버 값을 쓰고, 이미지 같은 나머지는 화면이 가진 값을 쓴다
export const mergeProducts = (cakes, products) =>
  cakes.map((cake) => {
    // find: 번호가 같은 상품을 찾는다. 없으면 undefined 라서 원래 상품을 그대로 쓴다
    const product = products.find(({ id }) => id === cake.id);
    return product
      ? { ...cake, price: product.price, originalPrice: product.originalPrice, soldOut: product.soldOut }
      : cake;
  });

// 상품 목록을 받아 온다
export const fetchProducts = () => request('GET', '/products');
