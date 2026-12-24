import { request } from './client';
import { getCakeById } from '../data/cakesData';

// 서버가 준 장바구니 항목을 화면에서 쓰는 모양으로 바꾼다.
// 이미지는 화면이 가지고 있으므로 상품 번호로 찾아 붙인다
const toCartItem = (item) => ({
  id: item.id,
  name: item.name,
  brand: item.brand,
  image: getCakeById(item.productId)?.image,
  selectedSize: item.size,
  serves: item.serves,
  price: item.unitPrice,
  quantity: item.quantity,
});

// 내 장바구니를 받아 온다
export const fetchCart = async () => (await request('GET', '/cart')).items.map(toCartItem);

// 장바구니에 담는다. 먼저 상품을 조회해서 고른 사이즈의 옵션 번호를 찾는다
export const addToCart = async (productId, size, quantity) => {
  const { options } = await request('GET', `/products/${productId}`);
  const optionId = options.find((option) => option.size === size).id;
  await request('POST', '/cart/items', { body: { optionId, quantity } });
};

// 수량을 바꾼다
export const changeCartQuantity = (itemId, quantity) =>
  request('PATCH', `/cart/items/${itemId}`, { body: { quantity } });

// 장바구니에서 뺀다
export const deleteCartItem = (itemId) => request('DELETE', `/cart/items/${itemId}`);
