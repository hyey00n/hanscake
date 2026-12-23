import { request } from './client';

// 같은 주문을 다시 시도할 때는 같은 키를 보내야 중복 주문이 생기지 않는다
export const createOrder = async (idempotencyKey, cartItems, deliveryInfo) => {
  const { orderNumber } = await request('POST', '/orders', {
    headers: { 'Idempotency-Key': idempotencyKey },
    body: {
      cartItemIds: cartItems.map((item) => item.id),
      delivery: {
        receiverName: deliveryInfo.name,
        phone: deliveryInfo.phone,
        address: deliveryInfo.address,
        addressDetail: deliveryInfo.addressDetail,
        message: deliveryInfo.message,
      },
    },
  });
  return orderNumber;
};

// 모의 결제라서 결제 키를 화면에서 만든다. 실제 결제사를 붙이면 결제창이 돌려준 값을 쓴다
export const payOrder = async (orderNumber) => {
  const { price } = await request('GET', `/orders/${orderNumber}`);
  await request('POST', '/payments/confirm', {
    body: { paymentKey: `mock-${orderNumber}`, orderNumber, amount: price.totalAmount },
  });
  return price.totalAmount;
};
