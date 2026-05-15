package com.dockit.security;

import com.dockit.domain.member.mapper.MemberMapper;
import com.dockit.domain.member.entity.Member;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Spring Security UserDetailsService 实现
 * 根据账号或邮箱加载用户信息
 */
@Service
@RequiredArgsConstructor
public class DocKitUserDetailsService implements UserDetailsService {

    private final MemberMapper memberMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Member member = memberMapper.findByAccountOrEmail(username);
        if (member == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        return new DocKitUserDetails(member);
    }
}
