package com.spring.app.begin.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.spring.app.begin.domain.BeginDTO;
import com.spring.app.begin.domain.BeginDateDTO;
import com.spring.app.begin.domain.HaksaengDTO;

public interface BeginService {

	// mymvc_user.spring_test 테이블에 insert 하기
	// hr.spring_exam 테이블에 insert 하기
	int insert();

	// spring_test 테이블에 select 하기
	List<BeginDTO> select();
	List<BeginDateDTO> select_datedto();
	List<Map<String, String>> select_map();

	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기  
	int insert_dto(BeginDTO bdto);
	int insert_datedto(BeginDateDTO bdatedto);
	int insert_map(Map<String, String> paraMap);

    // spring_test 테이블에서 1개 행만 select 하기  	
	BeginDTO select_one_dto(String no);
	BeginDTO select_one_dto_PathVariable(Long no);
	Map<String, String> select_one_map(Long no);

	// spring_test 테이블에서 1개 행만 update 하기
	int update_map(HashMap<String, String> paraMap);

	// spring_test 테이블에서 1개 행만 delete 하기
	int delete_one(Long no);

	// ArrayList 타입의 데이터를 DB에 insert 하기 
	int insert_haksaeng(List<HaksaengDTO> dtoList);

	// SQL 구문의 WHERE 절에 in( ) 을 사용하기 
	List<HaksaengDTO> select_in(List<String> nameList);

	// SQL 구문의 WHERE 절에 in( ) 을 사용하기 
	List<HaksaengDTO> select_in(String[] name_arr);
	
	
	
	
	
}





