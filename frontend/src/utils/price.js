// 정가 대비 할인율(%)
export const getDiscountRate = (originalPrice, price) =>
  Math.round(((originalPrice - price) / originalPrice) * 100);

// 케이크 사이즈별 옵션 (2호가 기준 가격)
export const getSizeOptions = (basePrice) => [
  { size: '1호', serves: '2-4인', price: basePrice - 8000 },
  { size: '2호', serves: '4-6인', price: basePrice },
  { size: '3호', serves: '6-8인', price: basePrice + 12000 },
];

export const getSizeOption = (basePrice, size) =>
  getSizeOptions(basePrice).find((option) => option.size === size);

// 장바구니 금액 (5만 원 이상 무료배송)
export const getOrderPrice = (cartItems) => {
  const totalPrice = cartItems.reduce((sum, item) => sum + item.price * item.quantity, 0);
  const deliveryFee = totalPrice >= 50000 ? 0 : 3000;
  return { totalPrice, deliveryFee, finalPrice: totalPrice + deliveryFee };
};
