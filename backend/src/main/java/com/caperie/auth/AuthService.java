package com.caperie.auth;

import org.springframework.dao.DataIntegrityViolationException;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.member.Member;
import com.caperie.member.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenProvider tokenProvider;

    public AuthService(MemberRepository memberRepository, PasswordEncoder passwordEncoder,
                       TokenProvider tokenProvider) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public Long signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        String passwordHash = passwordEncoder.encode(request.password());
        try {
            return memberRepository.save(new Member(request.email(), passwordHash, request.name())).getId();
        } catch (DataIntegrityViolationException e) {
            // 위의 확인을 동시에 통과한 요청은 UNIQUE 제약에서 걸린다.
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
    }

    /** 이메일이 없는 경우와 비밀번호가 틀린 경우를 구분해 알려주지 않는다. */
    public TokenResponse login(LoginRequest request) {
        return memberRepository.findByEmail(request.email())
                .filter(member -> passwordEncoder.matches(request.password(), member.getPasswordHash()))
                .map(member -> new TokenResponse(tokenProvider.create(member.getId())))
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));
    }
}
