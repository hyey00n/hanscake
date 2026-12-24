import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import App from './App';

// public/index.html 의 <div id="root"> 를 찾아, 그 안에 리액트 화면을 그린다
const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  // StrictMode: 개발할 때만 실수를 찾아 주는 도구. 그래서 개발 중에는 useEffect 가 두 번 실행된다
  <React.StrictMode>
    <App />
  </React.StrictMode>
);
