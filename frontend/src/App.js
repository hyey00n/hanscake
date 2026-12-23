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

function App() {
  const [currentPage, setCurrentPage] = useState('home');
  const [selectedCake, setSelectedCake] = useState(null);
  const [quantity, setQuantity] = useState(1);
  const [selectedSize, setSelectedSize] = useState('2호');
  const [isLoggedIn, setIsLoggedIn] = useState(false);
  
  // 장바구니 상태 관리
  const [cartItems, setCartItems] = useState([]);

  const orderKeyRef = useRef(null);

  const [products, setProducts] = useState([]);
  useEffect(() => {
    if (!isApiEnabled()) return;
    fetchProducts().then(setProducts).catch((error) => alert(error.message));
  }, []);
  const signatureCakes = mergeProducts(signatureCakesData, products);
  const newCakes = mergeProducts(newProductsData, products);

  // 화면이 바뀌면 맨 위에서 시작한다
  const scrollRef = useRef(null);
  useEffect(() => {
    scrollRef.current.scrollTop = 0;
    window.scrollTo(0, 0);
  }, [currentPage, selectedCake]);

  // 총 금액은 state로 따로 저장하지 않고, 렌더링할 때 계산한다
  const sizeOption = selectedCake && getSizeOption(selectedCake.price, selectedSize);
  const totalPrice = sizeOption ? sizeOption.price * quantity : 0;

  const handleCakeClick = (cake) => {
    setSelectedCake(cake);
    setQuantity(1);
    setSelectedSize('2호');
    setCurrentPage('detail');
  };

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

  // 서버 요청의 오류를 알리고, 로그인이 필요하면 로그인 화면으로 보낸다
  const runRequest = async (action) => {
    try {
      await action();
      return true;
    } catch (error) {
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

  const handleLogin = () => {
    setIsLoggedIn(true);
    setCurrentPage('home');
    if (isApiEnabled()) runRequest(async () => setCartItems(await fetchCart()));
  };

  // 상세 화면에서 고른 상품을 장바구니에 담기. 담았으면 true를 돌려준다
  const addSelectedCake = async () => {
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
    setCartItems(cartItems.filter(
      (item) => !(item.id === itemId && item.selectedSize === selectedSize)
    ));
  };

  // 주문하고 결제한다. 결제한 금액을 돌려주고, 실패하면 null을 돌려준다
  const handleOrder = async (deliveryInfo) => {
    // 주문은 됐는데 결제가 실패한 경우 다시 눌러도 같은 주문을 이어서 결제한다
    orderKeyRef.current = orderKeyRef.current || crypto.randomUUID();
    let paidAmount = null;
    await runRequest(async () => {
      const orderNumber = await createOrder(orderKeyRef.current, cartItems, deliveryInfo);
      paidAmount = await payOrder(orderNumber);
      orderKeyRef.current = null;
      setCartItems([]);
      setCurrentPage('home');
    });
    return paidAmount;
  };

  return (
    <div className="app-container">
      {/* 왼쪽 섹션 */}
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

      {/* 오른쪽 스크롤 섹션 */}
      <div className="right-section" ref={scrollRef}>
        <Header 
          isLoggedIn={isLoggedIn}
          pageType={currentPage}
          onPageChange={setCurrentPage}
          onBack={handleBack}
        />

        {/* ============ 각 페이지별 조건부 렌더링 ============ */}
        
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

        {/* 포인트/마이 페이지 */}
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

        {/* 하단 네비게이션 */}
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