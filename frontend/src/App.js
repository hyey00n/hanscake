import React, { useEffect, useRef, useState } from 'react';
import './App.css';
import { isApiEnabled, setAccessToken } from './api/client';
import { addToCart, changeCartQuantity, deleteCartItem, fetchCart } from './api/cart';
import { createOrder, payOrder } from './api/order';
import { fetchProducts, mergeProducts } from './api/products';
import { signatureCakesData, newProductsData } from './data/cakesData';
import { addCartItem } from './utils/cart';
import { getSizeOption } from './utils/price';
import Header from './components/Header';
import BottomNav from './components/BottomNav';
import HomePage from './pages/HomePage';
import SignaturePage from './pages/SignaturePage';
import EventPage from './pages/EventPage';
import PointsPage from './pages/PointsPage';
import AlarmPage from './pages/AlarmPage';
import LoginPage from './pages/LoginPage';
import DetailPage from './pages/DetailPage';
import CartPage from './pages/CartPage';
import CheckoutPage from './pages/CheckoutPage';

// 앱의 시작점. 여러 화면이 함께 쓰는 값(state)을 여기에 모아 두고 props 로 내려준다
function App() {
  // 지금 보여 줄 화면 이름. 이 값을 바꾸면 화면이 바뀐다
  const [currentPage, setCurrentPage] = useState('home');
  // 상세 화면에 보여 줄 상품. 아직 고르지 않았으면 null
  const [selectedCake, setSelectedCake] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [selectedSize, setSelectedSize] = useState('2호');
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  
  // 장바구니에 담은 상품들
  const [cartItems, setCartItems] = useState([]);

  // 주문마다 하나씩 만드는 표시(키). 화면에 보이지 않는 값이라 state 대신 ref 에 둔다
  const orderKeyRef = useRef(null);

  // 서버에서 받은 상품 목록. 앱을 켤 때 한 번만 받아 온다
  const [products, setProducts] = useState([]);
  useEffect(() => {
    if (!isApiEnabled()) return;
    fetchProducts().then(setProducts).catch((error) => alert(error.message));
  }, []);
  // 화면이 가진 상품에 서버의 가격과 품절 여부를 합친다
  const signatureCakes = mergeProducts(signatureCakesData, products);
  const newCakes = mergeProducts(newProductsData, products);

  // 화면이 바뀌면 맨 위에서 시작한다.
  // 맨 끝의 [currentPage, selectedCake] 는 이 값이 바뀔 때마다 다시 실행하라는 뜻이다
  const scrollRef = useRef(null);
  useEffect(() => {
    scrollRef.current.scrollTop = 0;
    window.scrollTo(0, 0);
  }, [currentPage, selectedCake]);

  // 총 금액은 state로 따로 저장하지 않고, 렌더링할 때 계산한다
  const sizeOption = selectedCake && getSizeOption(selectedCake.price, selectedSize);
  const totalPrice = sizeOption ? sizeOption.price * quantity : 0;

  // 상품을 누르면 수량과 사이즈를 처음 값으로 되돌리고 상세 화면으로 간다
  const handleCakeClick = (cake) => {
    setSelectedCake(cake);
    setQuantity(1);
    setSelectedSize('2호');
    setCurrentPage('detail');
  };

  // 뒤로 가기: 결제 화면에서는 장바구니로, 나머지는 홈으로 간다
  const handleBack = () => {
    if (currentPage === 'detail') {
      setCurrentPage('home');
    } else if (currentPage === 'cart') {
      setCurrentPage('home');
    } else if (currentPage === 'checkout') {
      setCurrentPage('cart');
    } else {
      setCurrentPage('home');
    }
  };

  // 서버 요청은 모두 이 함수로 감싼다. 성공하면 true, 실패하면 false 를 돌려준다.
  // 오류를 알리고, 로그인이 필요하면 로그인 화면으로 보낸다
  const runRequest = async (action) => {
    try {
      await action();
      return true;
    } catch (error) {
      // 401: 로그인하지 않았거나 토큰의 유효 시간이 끝났다는 뜻
      if (error.status === 401) {
        setAccessToken(null);
        setIsLoggedIn(false);
        setCurrentPage('login');
      }
      alert(error.message);
      return false;
    }
  };

  // 장바구니를 바꾸는 요청을 보내고 서버의 최신 상태를 다시 받는다
  const updateServerCart = (action) =>
    runRequest(async () => {
      await action();
      // 장바구니가 바뀌면 다른 주문이므로 새 키를 쓴다
      orderKeyRef.current = null;
      setCartItems(await fetchCart());
    });

  // 로그인에 성공하면 홈으로 가고, 저장해 둔 장바구니를 받아 온다
  const handleLogin = () => {
    setIsLoggedIn(true);
    setCurrentPage('home');
    if (isApiEnabled()) runRequest(async () => setCartItems(await fetchCart()));
  };

  // 상세 화면에서 고른 상품을 장바구니에 담기. 담았으면 true를 돌려준다
  const addSelectedCake = async () => {
    // 서버가 있으면 서버에 저장한다. 아래쪽은 서버가 없는 데모에서만 실행된다
    if (isApiEnabled()) {
      return updateServerCart(() => addToCart(selectedCake.id, selectedSize, quantity));
    }
    const cartItem = {
      id: selectedCake.id,
      name: selectedCake.name,
      brand: selectedCake.brand,
      image: selectedCake.image,
      selectedSize,
      serves: sizeOption.serves,
      price: sizeOption.price,
      quantity,
    };
    // prev: 바꾸기 직전의 장바구니. 그 값을 기준으로 새 장바구니를 만든다
    setCartItems((prev) => addCartItem(prev, cartItem));
    return true;
  };

  const handleAddToCart = async () => {
    if (await addSelectedCake()) alert('장바구니에 추가되었습니다!');
  };

  // 바로 구매: 담고 장바구니로 이동
  const handleBuyNow = async () => {
    if (await addSelectedCake()) setCurrentPage('cart');
  };

  // 장바구니 수량 변경
  const updateCartQuantity = (itemId, selectedSize, newQuantity) => {
    if (newQuantity < 1) return;
    if (isApiEnabled()) {
      updateServerCart(() => changeCartQuantity(itemId, newQuantity));
      return;
    }

    // 번호와 사이즈가 같은 항목만 수량을 바꾸고, 나머지는 그대로 둔다
    const updatedCart = cartItems.map((item) =>
      item.id === itemId && item.selectedSize === selectedSize
        ? { ...item, quantity: newQuantity }
        : item
    );
    setCartItems(updatedCart);
  };

  // 장바구니 아이템 삭제
  const removeFromCart = (itemId, selectedSize) => {
    if (isApiEnabled()) {
      updateServerCart(() => deleteCartItem(itemId));
      return;
    }
    // filter: 조건에 맞는 것만 남긴다. 지울 상품만 빼고 새 배열을 만든다
    setCartItems(cartItems.filter(
      (item) => !(item.id === itemId && item.selectedSize === selectedSize)
    ));
  };

  // 주문하고 결제한다. 결제한 금액을 돌려주고, 실패하면 null을 돌려준다
  const handleOrder = async (deliveryInfo) => {
    // 주문은 됐는데 결제가 실패한 경우 다시 눌러도 같은 주문을 이어서 결제한다
    // 키가 이미 있으면 그대로 쓰고, 없으면 새로 만든다
    orderKeyRef.current = orderKeyRef.current || crypto.randomUUID();
    let paidAmount = null;
    await runRequest(async () => {
      const orderNumber = await createOrder(orderKeyRef.current, cartItems, deliveryInfo);
      // 주문이 만들어진 다음에 결제한다
      paidAmount = await payOrder(orderNumber);
      // 성공했으니 키를 버리고 장바구니를 비운다
      orderKeyRef.current = null;
      setCartItems([]);
      setCurrentPage('home');
    });
    return paidAmount;
  };

  return (
    <div className="app-container">
      {/* 왼쪽: 앱 소개 */}
      <div className="left-section flex-column">
        <div className="logo"></div>
        <h2>1000만 디저트의 혁신</h2>
        <div className="mini_banner"></div>
        <div className='app-buttons flex-row'>
          <p className="google-button flex-row">
            <i></i>
            앱다운로드
          </p>
          <p className="apple-button flex-row">
            <i></i>앱다운로드
          </p>
        </div>
      </div>

      {/* 오른쪽: 실제 앱 화면. 이 안에서 스크롤된다 */}
      <div className="right-section" ref={scrollRef}>
        <Header 
          isLoggedIn={isLoggedIn}
          pageType={currentPage}
          onPageChange={setCurrentPage}
          onBack={handleBack}
        />

        {/* currentPage 값에 맞는 화면 하나만 보여 준다. A && B 는 A 가 맞을 때만 B 를 그린다는 뜻 */}
        
        {/* 홈 페이지 */}
        {currentPage === 'home' && (
          <HomePage signatureCakes={signatureCakes} newCakes={newCakes} onCakeClick={handleCakeClick} onPageChange={setCurrentPage} />
        )}

        {/* 시그니처 페이지 */}
        {currentPage === 'signature' && (
          <SignaturePage cakes={signatureCakes} onCakeClick={handleCakeClick} />
        )}

        {/* 이벤트 페이지 */}
        {currentPage === 'event' && (
          <EventPage />
        )}

        {/* 마이 페이지 */}
        {currentPage === 'points' && (
          <PointsPage isLoggedIn={isLoggedIn} />
        )}

        {/* 알림 페이지 */}
        {currentPage === 'alarm' && (
          <AlarmPage isLoggedIn={isLoggedIn} onPageChange={setCurrentPage} />
        )}

        {/* 로그인 페이지 */}
        {currentPage === 'login' && (
          <LoginPage onLogin={handleLogin} />
        )}

        {/* 상세 페이지 */}
        {currentPage === 'detail' && selectedCake && (
          <DetailPage
            cake={selectedCake}
            quantity={quantity}
            setQuantity={setQuantity}
            selectedSize={selectedSize}
            setSelectedSize={setSelectedSize}
            onCakeClick={handleCakeClick}
          />
        )}

        {/* 장바구니 페이지 */}
        {currentPage === 'cart' && (
          <CartPage
            cartItems={cartItems}
            onUpdateQuantity={updateCartQuantity}
            onRemoveItem={removeFromCart}
          />
        )}

        {/* 결제 페이지 */}
        {currentPage === 'checkout' && (
          <CheckoutPage cartItems={cartItems} onOrder={handleOrder} />
        )}

        {/* 아래 메뉴 */}
        <BottomNav
          currentPage={currentPage}
          onNavigate={setCurrentPage}
          totalPrice={totalPrice}
          hasCartItems={cartItems.length > 0}
          onAddToCart={handleAddToCart}
          onBuyNow={handleBuyNow}
        />
      </div>
    </div>
  );
}

export default App;