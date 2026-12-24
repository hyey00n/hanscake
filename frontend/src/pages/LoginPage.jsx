import React, { useState } from 'react';
import { Eye, EyeOff } from 'lucide-react';
import './LoginPage.css';
import { isApiEnabled } from '../api/client';
import { login, signup } from '../api/auth';

// 로그인 화면. 회원가입도 이 화면에서 함께 한다
const LoginPage = ({ onLogin }) => {
  // 비밀번호를 글자로 보여 줄지
  const [showPassword, setShowPassword] = useState(false);
  // true 면 회원가입, false 면 로그인
  const [isSignup, setIsSignup] = useState(false);
  // 입력칸 세 개의 값을 객체 하나에 모아 둔다
  const [formData, setFormData] = useState({
    email: '',
    password: '',
    name: ''
  });

  // 로그인(회원가입) 버튼을 눌렀을 때 실행된다
  const handleSubmit = async (e) => {
    // 폼을 제출하면 페이지가 새로고침되는 기본 동작을 막는다
    e.preventDefault();
    if (!formData.email || !formData.password) {
      alert('이메일과 비밀번호를 입력해주세요.');
      return;
    }
    // try 안에서 오류가 나면 아래 catch 로 넘어간다
    try {
      if (isApiEnabled()) {
        // 회원가입이면 가입을 먼저 하고, 이어서 바로 로그인한다
        if (isSignup) await signup(formData);
        await login(formData);
      }
      // 로그인에 성공했다고 App 에 알린다
      onLogin();
    } catch (error) {
      alert(error.message);
    }
  };

  // 카카오, 네이버, 구글 버튼. 서버가 없는 데모에서는 바로 로그인된 것으로 본다
  const handleSocialLogin = () => {
    if (isApiEnabled()) {
      alert('소셜 로그인은 준비 중입니다.');
      return;
    }
    onLogin();
  };

  // 로그인 ↔ 회원가입 바꾸기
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
        {/* 로고 */}
        <div className="login-logo flex-center"> </div>

        {/* 입력 폼 */}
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
              {/* 눈 모양 버튼: 누르면 비밀번호를 보이거나 숨긴다 */}
              <button
                type="button"
                className="password-toggle"
                onClick={() => setShowPassword(!showPassword)}
              >
                {showPassword ? <EyeOff size={20} /> : <Eye size={20} />}
              </button>
            </div>
          </div>

          {/* 이름은 회원가입할 때만 입력받는다 */}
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

        {/* 구분선 */}
        <div className="divider">
          <span>또는</span>
        </div>

        {/* 소셜 로그인 */}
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

        {/* 로그인과 회원가입을 바꾸는 링크 */}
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