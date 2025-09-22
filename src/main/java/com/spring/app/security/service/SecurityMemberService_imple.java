package com.spring.app.security.service;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.common.AES256;
import com.spring.app.security.domain.SecurityMemberDTO;
import com.spring.app.security.model.SecurityMemberDAO;

import lombok.RequiredArgsConstructor;

/* ===== (#스프링시큐리티07) ===== */
@Service
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
public class SecurityMemberService_imple implements SecurityMemberService {
 
	private final SecurityMemberDAO memberDao;
	private final AES256 aES256;

	
	@Override
	public int member_id_check(String memberid) {
		int n = memberDao.member_id_check(memberid);
		return n;
	}
	

	@Override
	public int emailDuplicateCheck(String email) {
		int n = 0;
		try {
			n = memberDao.emailDuplicateCheck(aES256.encrypt(email));
		} catch (UnsupportedEncodingException | GeneralSecurityException e) {
			e.printStackTrace();
		}
		return n;
	}
	
	// value="transactionManager_mymvc_user" 을 한 이유는
	// application에 선언한 transaction manager가 복수일 경우 target으로 하는 transaction manager명을 명시해야 하기 때문이다.
	// com.spring.app.config.Datasource_mymvcuser_Configuration 에 하단부에 기술된 주석문 볼 것!! 
	@Override
	@Transactional(value="transactionManager_mymvc_user", propagation=Propagation.REQUIRED, isolation= Isolation.READ_COMMITTED, rollbackFor={Throwable.class})
	public int insert_member(SecurityMemberDTO membervo) throws Exception {
		
		int result = 0;
		
		membervo.setEmail(aES256.encrypt(membervo.getEmail()));  // e메일 양방향 암호화 하기
		
		if(membervo.getHp1() != null && membervo.getHp1().trim().length() > 0 &&
		   membervo.getHp2() != null && membervo.getHp2().trim().length() > 0 &&
		   membervo.getHp3() != null && membervo.getHp3().trim().length() > 0 ) {
		   membervo.setMobile(aES256.encrypt(membervo.getHp1() + "-" + membervo.getHp2() + "-" + membervo.getHp3()));
		   // 휴대폰번호 양방향 암호화 하기 
		}
				
		// 회원정보 저장하기
		int n1 = memberDao.insert_member(membervo);
		
		// 권한저장하기
		if(n1==1) {
		    result = memberDao.insert_member_authority(membervo);
		}
		
		return result;
	}
	
	
	@Override
	public int update_last_login(String memberid) {
		int n = memberDao.update_last_login(memberid);
		return n;
	}
 
	
	@Override
	public SecurityMemberDTO findByUsername(String memberid) {
		SecurityMemberDTO memberDto = memberDao.findByUsername(memberid);
		return memberDto;
	}


	@Override
	public List<SecurityMemberDTO> getAllMember() {
		List<SecurityMemberDTO> memberDtoList = memberDao.getAllMember();
		return memberDtoList;
	}
	
}
