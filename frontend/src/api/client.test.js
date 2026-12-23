import { request, setAccessToken } from './client';

const respond = (status, body) =>
  Promise.resolve({ ok: status < 400, status, text: () => Promise.resolve(body ? JSON.stringify(body) : '') });

beforeEach(() => {
  process.env.REACT_APP_API_URL = 'http://api.test';
  global.fetch = jest.fn();
});

afterEach(() => {
  delete process.env.REACT_APP_API_URL;
  setAccessToken(null);
});

test('로그인한 뒤에는 토큰을 함께 보낸다', async () => {
  global.fetch.mockReturnValue(respond(200, { items: [] }));
  setAccessToken('token');

  await request('GET', '/cart');

  expect(global.fetch).toHaveBeenCalledWith('http://api.test/api/v1/cart',
    expect.objectContaining({ headers: { Authorization: 'Bearer token' } }));
});

test('서버가 보낸 에러 메시지와 상태를 전달한다', async () => {
  global.fetch.mockReturnValue(respond(409, { code: 'OUT_OF_STOCK', message: '재고가 부족합니다.' }));

  await expect(request('POST', '/orders')).rejects.toMatchObject({ status: 409, message: '재고가 부족합니다.' });
});
