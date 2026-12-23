const isSameItem = (a, b) => a.id === b.id && a.selectedSize === b.selectedSize;

// 원본 배열과 객체는 바꾸지 않고, 새 배열을 돌려준다
export const addCartItem = (cartItems, newItem) => {
  const exists = cartItems.some((item) => isSameItem(item, newItem));
  if (!exists) return [...cartItems, newItem];

  return cartItems.map((item) =>
    isSameItem(item, newItem)
      ? { ...item, quantity: item.quantity + newItem.quantity }
      : item
  );
};
