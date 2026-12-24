import { request, setAccessToken } from './client';

// 로그인. 성공하면 받은 토큰을 기억해 두고 다음 요청부터 함께 보낸다
export const login = async ({ email, password }) => {
  const { accessToken } = await request('POST', '/auth/login', { body: { email, password } });
  setAccessToken(accessToken);
};

// 회원가입
export const signup = ({ email, password, name }) =>
  request('POST', '/auth/signup', { body: { email, password, name } });
