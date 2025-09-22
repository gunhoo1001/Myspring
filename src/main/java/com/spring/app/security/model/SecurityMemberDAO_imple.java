package com.spring.app.security.model;

import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.util.ArrayList;
import java.util.List;

//import javax.annotation.Resource;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import com.spring.app.common.AES256;
import com.spring.app.security.domain.SecurityMemberDTO;

import lombok.RequiredArgsConstructor;

/* ===== (#스프링시큐리티08) ===== */
@Repository
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다. 
public class SecurityMemberDAO_imple implements SecurityMemberDAO {
  
	@Qualifier("sqlsession")  // 로컬 오라클DB mymvc_user 에 연결
	private final SqlSessionTemplate sqlsession;
	
	private final AES256 aES256;
	
	
	@Override
	public int member_id_check(String memberid) {
		int n = sqlsession.selectOne("security_member.member_id_check", memberid);
		return n;
	}
	
	@Override
	public int emailDuplicateCheck(String email) {
		int n = sqlsession.selectOne("security_member.emailDuplicateCheck", email);
		return n;
	}
	
	@Override 
	public int insert_member(SecurityMemberDTO membervo) throws Exception {
		int n = sqlsession.insert("security_member.insert_member", membervo);
		return n;
	}
	
	@Override  
	public int update_last_login(String memberid) {
		int n = sqlsession.update("security_member.update_last_login", memberid);
		return n;
	}

	@Override
	public int insert_member_authority(SecurityMemberDTO membervo) throws Exception {
		int n = sqlsession.insert("security_member.insert_member_authority", membervo);
		return n;
	}
 
	
	@Override
	public SecurityMemberDTO findByUsername(String memberid) {
		
		SecurityMemberDTO memberDto = sqlsession.selectOne("security_member.findByUsername", memberid);
		
		if(memberDto != null) {
			
			try {
				memberDto.setEmail(aES256.decrypt(memberDto.getEmail()));   // 이메일 복호화
				memberDto.setMobile(aES256.decrypt(memberDto.getMobile())); // 휴대폰 복호화
			} catch (UnsupportedEncodingException | GeneralSecurityException e) {
				e.printStackTrace();
			}
			
			List<String> authorityList = sqlsession.selectList("security_member.authorityList", memberid);
			memberDto.setAuthorities(authorityList); // 권한부여
		}
		
		return memberDto;
	}

	
	@Override
	public List<SecurityMemberDTO> getAllMember() {
		
		List<SecurityMemberDTO> memberDtoList = sqlsession.selectList("security_member.getAllMember");
		
		List<SecurityMemberDTO> list = null;
		
		if(memberDtoList != null) {
			
			list = new ArrayList<>();
			
			for(SecurityMemberDTO memberDto : memberDtoList) {
				try {
					memberDto.setEmail(aES256.decrypt(memberDto.getEmail()));   // 이메일 복호화
					memberDto.setMobile(aES256.decrypt(memberDto.getMobile())); // 휴대폰 복호화
				} catch (UnsupportedEncodingException | GeneralSecurityException e) {
					e.printStackTrace();
				}
				
				List<String> authorityList = sqlsession.selectList("security_member.authorityList", memberDto.getMemberid());
				memberDto.setAuthorities(authorityList); // 권한부여
				
				list.add(memberDto);
			} // end of for--------------------
		}
		
		return list;
	}
	
}
