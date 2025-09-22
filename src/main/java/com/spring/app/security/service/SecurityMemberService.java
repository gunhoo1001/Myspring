package com.spring.app.security.service;

import java.util.List;

import com.spring.app.security.domain.SecurityMemberDTO;

public interface SecurityMemberService {

	int member_id_check(String memberid);

	int emailDuplicateCheck(String email);
	
	int insert_member(SecurityMemberDTO membervo) throws Exception;
	
	int update_last_login(String memberid);

	SecurityMemberDTO findByUsername(String memberid);

	List<SecurityMemberDTO> getAllMember();
	
}
