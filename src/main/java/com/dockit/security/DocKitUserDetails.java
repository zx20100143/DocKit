package com.dockit.security;

import com.dockit.domain.member.entity.Member;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

/**
 * Spring Security UserDetails 实现 - 包装 Member 实体
 */
@Getter
public class DocKitUserDetails implements UserDetails {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Member member;

    public DocKitUserDetails(Member member) {
        this.member = member;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String roleName = switch (member.getRole()) {
            case 0 -> "ROLE_SUPER_ADMIN";
            case 1 -> "ROLE_ADMIN";
            case 2 -> "ROLE_GENERAL";
            default -> "ROLE_READONLY";
        };
        return List.of(new SimpleGrantedAuthority(roleName));
    }

    @Override
    public String getPassword() {
        return member.getPassword();
    }

    @Override
    public String getUsername() {
        return member.getAccount();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return member.getStatus() == 0;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return member.getStatus() == 0;
    }
}
