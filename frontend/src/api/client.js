// API 주소가 없으면(예: GitHub Pages) 서버 없이 데모로 동작한다
export const isApiEnabled = () => Boolean(process.env.REACT_APP_API_URL);

// 토큰은 메모리에만 둔다. 새로고침하면 다시 로그인해야 한다
let accessToken = null;
export const setAccessToken = (token) => {
  accessToken = token;
};

export const request = async (method, path, { body, headers } = {}) => {
  let response;
  try {
    response = await fetch(`${process.env.REACT_APP_API_URL}/api/v1${path}`, {
      method,
      headers: {
        ...(body && { 'Content-Type': 'application/json' }),
        ...(accessToken && { Authorization: `Bearer ${accessToken}` }),
        ...headers,
      },
      body: body && JSON.stringify(body),
    });
  } catch {
    throw new Error('서버에 연결할 수 없습니다.');
  }

  const text = await response.text();
  const data = text ? JSON.parse(text) : null;
  if (!response.ok) {
    const error = new Error(data?.message || '요청을 처리하지 못했습니다.');
    error.status = response.status;
    throw error;
  }
  return data;
};
