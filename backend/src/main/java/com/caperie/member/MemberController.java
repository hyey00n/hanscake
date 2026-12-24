package com.caperie.member;

import com.caperie.auth.LoginMember;
import com.caperie.common.error.BusinessException;
import com.caperie.common.error.ErrorCode;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** 내 정보 요청을 받는 곳. */
@RestController
public class MemberController {

    private final MemberRepository memberRepository;

    public MemberController(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    // 토큰의 회원 번호로 내 정보를 찾는다. 비밀번호는 돌려주지 않는다.
    @GetMapping("/api/v1/members/me")
    public MemberResponse me(@LoginMember Long memberId) {
        return memberRepository.findById(memberId)
                .map(member -> new MemberResponse(member.getId(), member.getEmail(), member.getName()))
                .orElseThrow(() -> new BusinessException(ErrorCode.MEMBER_NOT_FOUND));
    }

    public record MemberResponse(Long id, String email, String name) {
    }
}
