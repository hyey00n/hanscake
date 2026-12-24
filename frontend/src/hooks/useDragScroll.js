import { useEffect, useRef } from 'react';

// 가로 목록을 마우스 드래그와 휠로 넘길 수 있게 해주는 커스텀 훅
// 커스텀 훅: 여러 화면에서 함께 쓰려고 따로 빼 둔 함수. 이름이 use 로 시작한다
function useDragScroll() {
  // ref: 실제 화면 요소를 담아 두는 상자. 목록 태그에 ref={...} 로 붙여서 쓴다
  const ref = useRef(null);

  // 화면을 그린 뒤에 실행된다. 목록에 마우스 이벤트를 붙인다.
  // 맨 끝의 빈 배열 [] 은 처음 나타날 때 한 번만 실행하라는 뜻이다
  useEffect(() => {
    const container = ref.current;
    if (!container) return;

    // 화면에 보이지 않는 값이라 state 가 아니라 일반 변수에 둔다
    let isDown = false; // 마우스를 누르고 있는지
    let hasMoved = false; // 누른 채로 움직였는지
    let startX = 0; // 마우스를 누른 위치
    let startScrollLeft = 0; // 누르는 순간 목록이 넘어가 있던 거리

    // 마우스를 누르면 시작 위치를 기억한다
    const handleMouseDown = (e) => {
      isDown = true;
      hasMoved = false;
      startX = e.pageX;
      startScrollLeft = container.scrollLeft;
    };

    // 누른 채로 움직이면 그 거리만큼 목록을 옆으로 옮긴다
    const handleMouseMove = (e) => {
      if (!isDown) return;
      // 글자나 이미지가 선택되는 기본 동작을 막는다
      e.preventDefault();
      const distance = e.pageX - startX;
      // 5px 넘게 움직였을 때만 드래그로 본다 (손이 살짝 떨린 것은 클릭)
      if (Math.abs(distance) > 5) hasMoved = true;
      container.scrollLeft = startScrollLeft - distance;
    };

    // 마우스를 떼거나 목록 밖으로 나가면 멈춘다
    const stopDrag = () => {
      isDown = false;
    };

    // 드래그 직후의 클릭은 상품 선택으로 처리하지 않는다
    const handleClick = (e) => {
      if (!hasMoved) return;
      e.preventDefault();
      e.stopPropagation();
      hasMoved = false;
    };

    // 목록 끝에 닿으면 페이지가 세로로 스크롤되도록 둔다
    const handleWheel = (e) => {
      const delta = e.deltaY || e.deltaX;
      // 옆으로 넘길 수 있는 가장 먼 거리
      const maxScroll = container.scrollWidth - container.clientWidth;
      // 아직 그 방향으로 더 넘길 곳이 남았는지 확인한다
      const canScroll =
        (delta > 0 && container.scrollLeft < maxScroll - 1) ||
        (delta < 0 && container.scrollLeft > 0);
      if (!canScroll) return;
      e.preventDefault();
      container.scrollLeft += delta;
    };

    // 위에서 만든 함수들을 목록에 붙인다
    container.addEventListener('mousedown', handleMouseDown);
    container.addEventListener('mousemove', handleMouseMove);
    container.addEventListener('mouseup', stopDrag);
    container.addEventListener('mouseleave', stopDrag);
    // true: 안쪽 상품보다 먼저 클릭을 받아서 막을 수 있다
    container.addEventListener('click', handleClick, true);
    // passive: false 여야 preventDefault 로 기본 스크롤을 막을 수 있다
    container.addEventListener('wheel', handleWheel, { passive: false });

    // 화면에서 사라질 때 이벤트를 해제한다
    return () => {
      container.removeEventListener('mousedown', handleMouseDown);
      container.removeEventListener('mousemove', handleMouseMove);
      container.removeEventListener('mouseup', stopDrag);
      container.removeEventListener('mouseleave', stopDrag);
      container.removeEventListener('click', handleClick, true);
      container.removeEventListener('wheel', handleWheel);
    };
  }, []);

  return ref;
}

export default useDragScroll;
