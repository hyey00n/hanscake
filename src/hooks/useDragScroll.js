import { useEffect, useRef } from 'react';

// 가로 목록을 마우스 드래그와 휠로 넘길 수 있게 해주는 커스텀 훅
function useDragScroll() {
  const ref = useRef(null);

  useEffect(() => {
    const container = ref.current;
    if (!container) return;

    let isDown = false;
    let hasMoved = false;
    let startX = 0;
    let startScrollLeft = 0;

    const handleMouseDown = (e) => {
      isDown = true;
      hasMoved = false;
      startX = e.pageX;
      startScrollLeft = container.scrollLeft;
    };

    const handleMouseMove = (e) => {
      if (!isDown) return;
      e.preventDefault();
      const distance = e.pageX - startX;
      if (Math.abs(distance) > 5) hasMoved = true;
      container.scrollLeft = startScrollLeft - distance;
    };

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
      const maxScroll = container.scrollWidth - container.clientWidth;
      const canScroll =
        (delta > 0 && container.scrollLeft < maxScroll - 1) ||
        (delta < 0 && container.scrollLeft > 0);
      if (!canScroll) return;
      e.preventDefault();
      container.scrollLeft += delta;
    };

    container.addEventListener('mousedown', handleMouseDown);
    container.addEventListener('mousemove', handleMouseMove);
    container.addEventListener('mouseup', stopDrag);
    container.addEventListener('mouseleave', stopDrag);
    container.addEventListener('click', handleClick, true);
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
