import { mergeProducts } from './products';

test('가격은 서버 값을 쓰고 서버에 없는 상품은 그대로 둔다', () => {
  const cakes = [{ id: 1, price: 100, image: 'a.webp' }, { id: 2, price: 200 }];
  const products = [{ id: 1, price: 150, originalPrice: 300, soldOut: true }];

  expect(mergeProducts(cakes, products)).toEqual([
    { id: 1, price: 150, originalPrice: 300, soldOut: true, image: 'a.webp' },
    { id: 2, price: 200 },
  ]);
});
