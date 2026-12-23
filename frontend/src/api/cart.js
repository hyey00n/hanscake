import { request } from './client';
import { getCakeById } from '../data/cakesData';

// 이미지는 화면이 가지고 있으므로 상품 ID로 찾아 붙인다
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

export const fetchCart = async () => (await request('GET', '/cart')).items.map(toCartItem);

export const addToCart = async (productId, size, quantity) => {
  const { options } = await request('GET', `/products/${productId}`);
  const optionId = options.find((option) => option.size === size).id;
  await request('POST', '/cart/items', { body: { optionId, quantity } });
};

export const changeCartQuantity = (itemId, quantity) =>
  request('PATCH', `/cart/items/${itemId}`, { body: { quantity } });

export const deleteCartItem = (itemId) => request('DELETE', `/cart/items/${itemId}`);
