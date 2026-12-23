# 카페리 (Caperie)

케이크, 타르트, 무스 등 홀디저트를 둘러보고 주문하는 흐름을 구현한 **모바일 웹 형태의 디저트 마켓플레이스**입니다.

> 포트폴리오용 프로젝트입니다. 실제 서비스가 아니며, 상품·가격·후기 등의 데이터는 예시입니다.

**배포 주소:** https://hyey00n.github.io/hanscake/

## 주요 화면

| 화면 | 내용 |
|---|---|
| 홈 | 메인 배너, 브랜드관, 무료배송 상품, 신상품 목록 |
| 시그니처 | 시그니처 케이크 모아보기 |
| 상품 상세 | 사이즈·수량 선택, 상품정보와 후기 탭, 관련 상품 |
| 장바구니 | 수량 변경, 삭제, 배송비 계산 (5만 원 이상 무료) |
| 주문/결제 | 배송 정보 입력, 결제 수단 선택, 약관 동의 화면 |
| 기타 | 로그인, 이벤트, 알림, 마이페이지 화면 |

로그인과 결제는 서버 연동 없이 화면으로만 구성했습니다.

## 기술 스택

- React 19 (Create React App)
- CSS
- lucide-react (아이콘)
- GitHub Actions, GitHub Pages (자동 배포)

## 폴더 구조

```
hanscake
└── frontend/          # React 화면
    ├── public/
    └── src/
        ├── assets/       # banners, brands, cakes, icons
        ├── components/   # Header, BottomNav, ProductInfo
        ├── data/         # 상품 데이터
        ├── hooks/        # useDragScroll
        ├── pages/        # 화면별 컴포넌트
        ├── utils/        # 가격, 장바구니 계산
        └── App.js        # 화면 전환, 상태 관리
```

## 실행 방법

```bash
git clone https://github.com/hyey00n/hanscake.git
cd hanscake/frontend
npm install
npm start
```

브라우저에서 http://localhost:3000 으로 접속합니다.

## 배포

`main` 브랜치의 `frontend/`가 바뀌면 GitHub Actions가 빌드한 뒤 GitHub Pages에 배포합니다.

## 개선 예정

- React Router를 적용해 새로고침해도 화면 유지
- 상품 데이터를 API로 분리
