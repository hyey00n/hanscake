// 상품 번호와 사이즈가 모두 같으면 같은 상품으로 본다
const isSameItem = (a, b) => a.id === b.id && a.selectedSize === b.selectedSize;

// 원본 배열과 객체는 바꾸지 않고, 새 배열을 돌려준다
export const addCartItem = (cartItems, newItem) => {
  // some: 조건에 맞는 것이 하나라도 있으면 true
  const exists = cartItems.some((item) => isSameItem(item, newItem));
  // 처음 담는 상품이면 맨 뒤에 추가한다
  if (!exists) return [...cartItems, newItem];

  // 이미 담은 상품이면 그 상품의 수량만 더한다. 나머지는 그대로 둔다
  return cartItems.map((item) =>
    isSameItem(item, newItem)
      ? { ...item, quantity: item.quantity + newItem.quantity }
      : item
  );
};
