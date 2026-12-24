import { render, screen, fireEvent } from '@testing-library/react';
import App from './App';

// 테스트 환경에는 알림창과 스크롤이 없어서 가짜 함수로 바꿔 둔다
beforeAll(() => {
  window.alert = jest.fn();
  window.scrollTo = jest.fn();
});

// 홈의 첫 번째 신상품을 눌러 상세 화면으로 간다
const openFirstNewCake = (container) =>
  fireEvent.click(container.querySelector('.cake-card'));

test('소셜 로그인 후 알림 목록이 보인다', () => {
  const { container } = render(<App />);
  fireEvent.click(screen.getByText('앱에서 보기'));
  fireEvent.click(container.querySelector('.social-btn.kakao'));
  fireEvent.click(container.querySelectorAll('.header-right button')[0]);
  expect(screen.getByText('주문이 배송 중입니다')).toBeInTheDocument();
});

test('같은 상품을 두 번 구매하기 하면 수량이 2가 된다', async () => {
  const { container } = render(<App />);
  openFirstNewCake(container);
  fireEvent.click(screen.getByText('구매하기'));
  await screen.findByText('주문하기');
  fireEvent.click(container.querySelector('.header-left button'));
  openFirstNewCake(container);
  fireEvent.click(screen.getByText('구매하기'));
  await screen.findByText('주문하기');
  expect(container.querySelector('.quantity-control span').textContent).toBe('2');
});

test('약관에 동의하지 않으면 주문되지 않는다', async () => {
  const { container } = render(<App />);
  openFirstNewCake(container);
  fireEvent.click(screen.getByText('구매하기'));
  fireEvent.click(await screen.findByText('주문하기'));
  fireEvent.submit(container.querySelector('#checkout-form'));
  expect(window.alert).toHaveBeenLastCalledWith('필수 약관에 모두 동의해주세요.');
});
