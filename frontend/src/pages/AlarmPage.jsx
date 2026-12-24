import React from 'react';
import { Bell, Package, Gift } from 'lucide-react';
import './AlarmPage.css';

// 알림 화면. 로그인해야 알림 목록이 보인다
const AlarmPage = ({ onPageChange, isLoggedIn }) => {
  // 화면에 보여 줄 예시 알림. icon 에는 아이콘 컴포넌트를 그대로 넣어 둔다
  const notifications = [
    {
      id: 1,
      type: 'order',
      icon: Package,
      title: '주문이 배송 중입니다',
      message: '딸기 생크림 케이크가 배송 중입니다.',
      time: '10분 전',
      isNew: true
    },
    {
      id: 2,
      type: 'event',
      icon: Gift,
      title: '새로운 이벤트',
      message: '신규 회원 가입 이벤트가 시작되었습니다!',
      time: '1시간 전',
      isNew: true
    },
    {
      id: 3,
      type: 'notification',
      icon: Bell,
      title: '리뷰 작성 알림',
      message: '구매하신 상품의 후기를 작성해주세요.',
      time: '2시간 전',
      isNew: false
    }
  ];

  return (
    <div className="alarm-page">

      {/* 로그인하지 않았으면 안내를, 했으면 알림 목록을 보여 준다 */}
      {!isLoggedIn ? (
        <div className="empty-state">
          <Bell size={48} color="#FF6B6B" />
          <h3>로그인이 필요합니다</h3>
          <p>알림을 받으려면 로그인해주세요</p>
          <button onClick={() => onPageChange('login')}>로그인</button>
        </div>
      ) : (
        <div className="notification-list">
          {notifications.map((noti) => {
            // 컴포넌트로 쓰려면 이름이 대문자로 시작해야 해서 Icon 에 담는다
            const Icon = noti.icon;
            return (
              <div key={noti.id} className={`notification-item ${noti.isNew ? 'new' : ''}`}>
                <div className="notification-icon">
                  <Icon size={24} />
                </div>
                <div className="notification-content">
                  <h3>{noti.title}</h3>
                  <p>{noti.message}</p>
                  <span className="notification-time">{noti.time}</span>
                </div>
                {/* 새 알림에만 점을 표시한다 */}
                {noti.isNew && <div className="new-badge"></div>}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};

export default AlarmPage;