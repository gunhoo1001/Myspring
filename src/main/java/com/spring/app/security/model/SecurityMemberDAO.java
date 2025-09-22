package com.spring.app.security.model;

import java.util.List;

import com.spring.app.security.domain.SecurityMemberDTO;

public interface SecurityMemberDAO {
	
	int member_id_check(String memberid);
	
	int emailDuplicateCheck(String email);
	
	int insert_member(SecurityMemberDTO membervo) throws Exception;
	
	int update_last_login(String memberid);

	int insert_member_authority(SecurityMemberDTO membervo) throws Exception;
 
	SecurityMemberDTO findByUsername(String memberid);

	List<SecurityMemberDTO> getAllMember();
	
}
