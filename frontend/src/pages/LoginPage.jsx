import React, { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';
import './LoginPage.css';
import { isApiEnabled } from '../api/client';
import { login, signup } from '../api/auth';

const LoginPage = ({ onLogin }) => {
  const [showPassword, setShowPassword] = useState(false);
  const [isSignup, setIsSignup] = useState(false);
  const [formData, setFormData] = useState({
    email: '',
    password: '',
    name: ''
  });

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!formData.email || !formData.password) {
      alert('이메일과 비밀번호를 입력해주세요.');
      return;
    }
    try {
      if (isApiEnabled()) {
        if (isSignup) await signup(formData);
        await login(formData);
      }
      onLogin();
    } catch (error) {
      alert(error.message);
    }
  };

  const handleSocialLogin = () => {
    if (isApiEnabled()) {
      alert('소셜 로그인은 준비 중입니다.');
      return;
    }
    onLogin();
  };

  const handleSignupLink = () => {
    if (isApiEnabled()) {
      setIsSignup(!isSignup);
    } else {
      alert('회원가입은 준비 중입니다.');
    }
  };

  return (
    <div className="login-page">
      <div className="login-container">
        {/* Logo */}
        <div className="login-logo flex-center"> </div>

        {/* Login Form */}
        <form className="login-form" onSubmit={handleSubmit}>
          <div className="form-group">
            <label>이메일</label>
            <div className="input-with-icon">
              <input
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({...formData, email: e.target.value})}
                placeholder="이메일을 입력하세요"
              />
            </div>
          </div>

          <div className="form-group">
            <label>비밀번호</label>
            <div className="input-with-icon">
              <input
                type={showPassword ? 'text' : 'password'}
                value={formData.password}
                onChange={(e) => setFormData({...formData, password: e.target.value})}
                placeholder="비밀번호를 입력하세요"
              />
              <button
                type="button"
                className="password-toggle"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          {isSignup && (
            <div className="form-group">
              <label>이름</label>
              <div className="input-with-icon">
                <input
                  type="text"
                  value={formData.name}
                  onChange={(e) => setFormData({...formData, name: e.target.value})}
                  placeholder="이름을 입력하세요"
                  required
                />
              </div>
            </div>
          )}

          <div className="form-options">
            <button type="button" className="link-btn">
              비밀번호 찾기
            </button>
          </div>

          <button type="submit" className="login-btn">
            {isSignup ? '회원가입' : '로그인'}
          </button>
        </form>

        {/* Divider */}
        <div className="divider">
          <span>또는</span>
        </div>

        {/* Social Login */}
        <div className="social-login grid grid-3">
          <button
            type="button"
            className="social-btn kakao"
            onClick={handleSocialLogin}
          >
          </button>
          <button
            type="button"
            className="social-btn naver"
            onClick={handleSocialLogin}
          >
          </button>
          <button
            type="button"
            className="social-btn google"
            onClick={handleSocialLogin}
          >
          </button>
        </div>

        {/* Signup Link */}
        <div className="signup-link">
          <span>{isSignup ? '이미 회원이신가요?' : '아직 회원이 아니신가요?'}</span>
          <button
            type="button"
            className="link-btn"
            onClick={handleSignupLink}
          >
            {isSignup ? '로그인' : '회원가입'}
          </button>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;