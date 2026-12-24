import { request } from './client';

// 주문을 만들고 주문번호를 돌려준다.
// idempotencyKey: 주문마다 하나씩 만드는 표시. 같은 주문을 다시 시도할 때 같은 값을 보내야 중복 주문이 생기지 않는다
export const createOrder = async (idempotencyKey, cartItems, deliveryInfo) => {
  const { orderNumber } = await request('POST', '/orders', {
    headers: { 'Idempotency-Key': idempotencyKey },
    body: {
      // 가격은 보내지 않는다. 금액은 서버가 직접 계산한다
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

// 결제하고, 결제한 금액을 돌려준다.
// 연습용 모의 결제라서 결제 키를 화면에서 만든다. 실제 결제사를 붙이면 결제창이 돌려준 값을 쓴다
export const payOrder = async (orderNumber) => {
  // 결제할 금액은 화면이 아니라 서버에 저장된 주문에서 가져온다
  const { price } = await request('GET', `/orders/${orderNumber}`);
  await request('POST', '/payments/confirm', {
    body: { paymentKey: `mock-${orderNumber}`, orderNumber, amount: price.totalAmount },
  });
  return price.totalAmount;
};
