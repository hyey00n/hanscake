package com.caperie.auth;

import org.springframework.dao.DataIntegrityViolationException;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import com.caperie.member.Member;
import com.caperie.member.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/** 회원가입과 로그인의 실제 처리를 맡는다. */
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

    // 회원가입: 이메일이 이미 있는지 확인하고, 비밀번호는 알아볼 수 없게 바꿔서 저장한다.
    public Long signup(SignupRequest request) {
        if (memberRepository.existsByEmail(request.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        // 비밀번호를 그대로 저장하지 않는다. 바꾼 값(해시)은 원래 비밀번호로 되돌릴 수 없다.
        String passwordHash = passwordEncoder.encode(request.password());
        try {
            return memberRepository.save(new Member(request.email(), passwordHash, request.name())).getId();
        } catch (DataIntegrityViolationException e) {
            // 똑같은 이메일로 동시에 가입하면 위의 확인을 둘 다 통과할 수 있다.
            // 그때는 DB 의 UNIQUE 제약(같은 값 금지)이 두 번째 저장을 막는다.
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
    }

    /** 로그인. 이메일이 없는지 비밀번호가 틀렸는지는 알려주지 않는다. 가입한 이메일을 알아낼 수 있기 때문이다. */
    public TokenResponse login(LoginRequest request) {
        return memberRepository.findByEmail(request.email())
                // 입력한 비밀번호가 저장된 값과 맞는지 확인한다.
                .filter(member -> passwordEncoder.matches(request.password(), member.getPasswordHash()))
                // 맞으면 회원 번호를 담은 토큰을 만든다.
                .map(member -> new TokenResponse(tokenProvider.create(member.getId())))
                // 이메일이 없거나 비밀번호가 틀리면 로그인 실패로 알린다.
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));
    }
}
