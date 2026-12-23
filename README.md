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
src/
├── assets/       # 이미지, SVG
├── components/   # Header, BottomNav
├── data/         # 상품 데이터
├── pages/        # 화면별 컴포넌트
└── App.js        # 화면 전환, 장바구니 상태 관리
```

## 실행 방법

```bash
git clone https://github.com/hyey00n/hanscake.git
cd hanscake
npm install
npm start
```

브라우저에서 http://localhost:3000 으로 접속합니다.

## 배포

`main` 브랜치에 푸시하면 GitHub Actions가 빌드한 뒤 GitHub Pages에 배포합니다.

## 개선 예정

- 로그인 성공 처리와 로그인 상태 반영
- 결제 버튼과 입력값 검증 연결
- 구매하기 시 장바구니 중복 추가 수정
- 할인율 자동 계산
- React Router 적용
