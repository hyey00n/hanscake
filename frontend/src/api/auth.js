import { request, setAccessToken } from './client';

export const login = async ({ email, password }) => {
  const { accessToken } = await request('POST', '/auth/login', { body: { email, password } });
  setAccessToken(accessToken);
};

export const signup = ({ email, password, name }) =>
  request('POST', '/auth/signup', { body: { email, password, name } });
