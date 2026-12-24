// 서버 주소가 적혀 있는지 확인한다.
// 주소가 없으면(예: GitHub Pages) 서버 없이 데모로 동작한다
export const isApiEnabled = () => Boolean(process.env.REACT_APP_API_URL);

// 토큰: 로그인한 사람임을 증명하는 문자열. 로그인하면 서버가 준다
// 변수에만 담아 두므로 새로고침하면 사라지고 다시 로그인해야 한다
let accessToken = null;
export const setAccessToken = (token) => {
  accessToken = token;
};

// 서버에 요청을 보내는 함수. 모든 요청이 이 함수를 거친다
// method: 할 일(GET 조회, POST 추가, PATCH 수정, DELETE 삭제) / path: 주소 / body: 보낼 값
export const request = async (method, path, { body, headers } = {}) => {
  let response;
  try {
    // fetch: 서버에 요청을 보낸다. await: 응답이 올 때까지 기다린다
    response = await fetch(`${process.env.REACT_APP_API_URL}/api/v1${path}`, {
      method,
      headers: {
        // 보낼 값이 있을 때만 "JSON 을 보낸다"고 적는다
        ...(body && { 'Content-Type': 'application/json' }),
        // 로그인했을 때만 토큰을 함께 보낸다
        ...(accessToken && { Authorization: `Bearer ${accessToken}` }),
        ...headers,
      },
      // 객체는 그대로 보낼 수 없어서 글자(JSON)로 바꾼다
      body: body && JSON.stringify(body),
    });
  } catch {
    // 서버가 꺼져 있거나 인터넷이 끊겨 응답을 못 받은 경우
    throw new Error('서버에 연결할 수 없습니다.');
  }

  // 응답 내용이 비어 있을 수도 있어서, 글자로 먼저 읽고 내용이 있을 때만 객체로 바꾼다
  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  // 서버가 "실패"라고 답한 경우(400번대, 500번대). 서버가 보낸 메시지로 오류를 만든다
  if (!response.ok) {
    const error = new Error(data?.message || '요청을 처리하지 못했습니다.');
    // 상태 번호를 남겨 둔다. 예를 들어 401 이면 로그인 화면으로 보낸다
    error.status = response.status;
    throw error;
  }
  return data;
};
