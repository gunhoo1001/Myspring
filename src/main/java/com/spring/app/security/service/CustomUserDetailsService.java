package com.spring.app.security.service;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.spring.app.security.domain.CustomUserDetails;
import com.spring.app.security.domain.SecurityMemberDTO;
import com.spring.app.security.model.SecurityMemberDAO;

import lombok.RequiredArgsConstructor;

/* ===== (#스프링시큐리티11) ===== */

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
 	
	/* 
		UserDetailsService 는 Spring Security 에서 사용자 인증을 담당하는 인터페이스 이다.
	    그래서 Spring Security 는 기본적으로 UserDetailsService 를 구현한 클래스(지금은 CustomUserDetailsService)를 만들어서 사용자 인증을 처리해준다. 
	    이 클래스의 역할은 DB에서 username(아이디 또는 이메일 등)으로 사용자를 조회하여 
	    사용자가 있으면 "username(아이디 또는 이메일 등) + 비밀번호 + 권한" 을 담은 UserDetails 객체를 만들어서 반환하는 역할을 한다.
	    사용자 없으면 UsernameNotFoundException 발생시킨다.
	    
	!!! UserDetailsService 는 오로지 loadUserByUsername(String username) 이라는 메소드 1개만 가지고 있다. !!!

      ※ loadUserByUsername(String username) 메소드 ※
        -> 데이터베이스 또는 다른 저장소에서 사용자 정보를 로드하는 역할을 한다.
        -> 리턴타입은 UserDetails 객체를 반환하며, 존재하지 않는 사용자라면 UsernameNotFoundException을 발생시킨다.
        -> 리턴타입인 UserDetails 객체는 DB에서 읽어온 인증된 사용자(로그인 성공한 사용자)의 정보인 아이디, 비밀번호, 권한(Role), 계정 상태, 인증 토큰(JWT) 등을 담는 객체이다.
 	*/	
 	
	private final SecurityMemberDAO memberDao;

 	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
								
		SecurityMemberDTO memberDto = memberDao.findByUsername(username); 
		                           // !!! 중요함 memberDao.findByUsername(username); 을 잘 봐야 함 !!!
		
		if (memberDto == null) {
            throw new UsernameNotFoundException("해당하는 회원 "+username+"을 찾을 수 없습니다.");
        }
		
		return new CustomUserDetails(memberDto);
		
	}

}
