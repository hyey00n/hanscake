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

로그인과 결제는 서버 연동 없이 화면으로만 구성했습니다. 백엔드는 프로젝트 뼈대만 만든 상태이고, API는 아직 없습니다.

## 기술 스택

- **프론트엔드:** React 19 (Create React App), CSS, lucide-react
- **백엔드 (개발 중):** Java 21, Spring Boot 4, Spring Data JPA, MySQL 8, Gradle
- **배포·테스트:** GitHub Actions, GitHub Pages

## 폴더 구조

```
hanscake
├── backend/                 # Spring Boot API 서버 (개발 중)
│   ├── docker-compose.yml   # 로컬 MySQL
│   └── src/main/java/com/caperie/
│       ├── auth/            # 회원가입, 로그인
│       ├── member/          # 회원 정보
│       ├── product/         # 브랜드, 상품, 옵션과 재고
│       ├── cart/            # 장바구니
│       ├── order/           # 주문
│       ├── payment/         # 결제
│       └── common/          # 공통 설정, 에러 응답
└── frontend/                # React 화면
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

### 프론트엔드

```bash
git clone https://github.com/hyey00n/hanscake.git
cd hanscake/frontend
npm install
npm start
```

브라우저에서 http://localhost:3000 으로 접속합니다.

### 백엔드

JDK 21과 Docker가 필요합니다.

```bash
cd backend
cp .env.example .env        # .env의 비밀번호를 원하는 값으로 변경
docker compose up -d
set -a; source .env; set +a
./gradlew bootRun
```

테스트는 MySQL을 켠 상태에서 `./gradlew test`로 실행합니다. 개발용과 분리된 `caperie_test` DB를 자동으로 만들어 씁니다.

## 트러블슈팅

### 구매하기를 누르면 상품이 두 번 담기던 문제 ([#5](https://github.com/hyey00n/hanscake/issues/5))

- **문제:** 이미 장바구니에 있는 상품에서 구매하기를 누르면 수량이 2씩 늘었습니다.
- **재현:** 수정 전 코드에서 같은 상품의 구매하기를 세 번 실행하니 수량이 1 → 3 → 5가 됐습니다.
- **원인:** 버튼과 `handleBuyNow`가 각각 담기를 실행했습니다. 기존 상품은 state 객체를 직접 수정해 두 번 더해졌습니다. 새 상품은 뒤의 `setState`가 앞의 것을 덮어써서 정상처럼 보였습니다.
- **해결:** 담기 호출을 한 번으로 합치고, 원본을 바꾸지 않고 새 배열을 돌려주는 `addCartItem`으로 분리했습니다.
- **결과:** 같은 상품을 두 번 구매하면 수량이 2가 되는지 테스트로 확인합니다.

### 백엔드에서 검증할 문제 (예정)

아직 재현하거나 해결하지 않은 항목입니다. 구현하면서 재현 방법과 수정 전후 결과를 기록합니다.

| 문제 | 해결 방향 | 이슈 |
|---|---|---|
| 재고 1개에 동시 주문이 몰리면 초과 판매 | 조건부 UPDATE, 락 방식 비교 | [#9](https://github.com/hyey00n/hanscake/issues/9) |
| 연속 클릭으로 주문이 중복 생성 | 멱등성 키, UNIQUE 제약 | [#13](https://github.com/hyey00n/hanscake/issues/13) |
| 결제사 응답이 느리면 DB 커넥션 고갈 | 외부 호출을 트랜잭션 밖으로 분리 | [#19](https://github.com/hyey00n/hanscake/issues/19) |
| 상품 목록 조회의 N+1 쿼리 | fetch join, batch size | [#22](https://github.com/hyey00n/hanscake/issues/22) |

전체 목록은 [트러블슈팅 이슈](https://github.com/hyey00n/hanscake/issues?q=label%3A트러블슈팅)에 있습니다.

## 배포

`main` 브랜치의 `frontend/`가 바뀌면 GitHub Actions가 빌드한 뒤 GitHub Pages에 배포합니다.

## 개선 예정

- React Router를 적용해 새로고침해도 화면 유지
- 상품 데이터를 API로 분리
