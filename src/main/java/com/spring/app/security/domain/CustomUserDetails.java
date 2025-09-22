package com.spring.app.security.domain;

import java.util.Collection;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import lombok.Getter;

/* ===== (#스프링시큐리티12) ===== */

@Getter
public class CustomUserDetails implements UserDetails {
	// Spring Security 에서 인증된 사용자의 정보는 UserDetails 인터페이스를 구현하여 관리한다.
    // UserDetails 인터페이스를 구현한 클래스는 로그인한 사용자의 정보 및 사용자의 권한(Role), 인증 토큰(JWT) 등을 포함할 수 있는 객체가 되어진다.
		
	private static final long serialVersionUID = 1L;
	private SecurityMemberDTO memberDto;
	
	public CustomUserDetails(SecurityMemberDTO memberDto) {
		this.memberDto = memberDto;
	}
	
	
	// 권한종류
	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// GrantedAuthority 는 "사용자에게 부여된 권한(Authority)" 을 표현하는 인터페이스 이며, "ROLE_USER", "ROLE_ADMIN" 같은 권한 문자열을 담는 역할을 한다. 
		
		return memberDto.getAuthorities().stream()
                .map(role -> new SimpleGrantedAuthority(role))
                .collect(Collectors.toList());
		
		// memberDto.getAuthorities() 은 DB에서 조회한 권한 "문자열" 목록 (["ROLE_USER", "ROLE_ADMIN"] 등)
		// SimpleGrantedAuthority 는 Spring Security 에서 제공하는 GrantedAuthority 구현체 클래스임.
	}

	
	// 비밀번호
	@Override
	public String getPassword() {
		return memberDto.getPasswd();
	}

	
	// 아이디
	@Override
	public String getUsername() {
		return memberDto.getMemberid();
	}

	
	@Override
    public boolean isAccountNonExpired() {
        // 계정이 만료기간이 없는 무제한으로 사용가능한가?
		return true; // 필요 시 로직 추가
    }

    @Override
    public boolean isAccountNonLocked() {
    	// 계정을 잠금을 안한 상태인가?
    	return true; // 필요 시 로직 추가
    }

    @Override
    public boolean isCredentialsNonExpired() { 
    	// 자격 증명(비밀번호) 만료기간이 없는가?
        return true; // 필요 시 로직 추가
    }

    @Override
    public boolean isEnabled() {
        // 계정이 사용가능한가?
    	return true;
    }
    
    // *** 추가 정보 접근용 getter *** //
    // 회원명
    public String getName() {
    	return memberDto.getName(); 
    }
    
    // 이메일
    public String getEmail() {
    	return memberDto.getEmail(); 
    }
    
    // 휴대전화
    public String getMobile() {
    	return memberDto.getMobile(); 
    }
    
    // 주소
    public String getAddress() {
    	return memberDto.getAddress() + " " +
    		   memberDto.getDetail_address() + " " +
    		   memberDto.getExtra_address(); 
    }
    
    // 가입일자
    public String getRegisterday() {
    	return memberDto.getRegisterday();
    }
    
    // 마지막 로그인일자
    public String getLastLoginDate() {
    	return memberDto.getLast_login_date();
    }
    
}
