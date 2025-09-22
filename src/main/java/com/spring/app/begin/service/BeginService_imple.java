package com.spring.app.begin.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Service;

import com.spring.app.begin.domain.BeginDTO;
import com.spring.app.begin.domain.BeginDateDTO;
import com.spring.app.begin.domain.HaksaengDTO;
import com.spring.app.begin.model.BeginDAO;

// ==== #2. Service 선언 ====
// 트랜잭션 처리를 담당하는 곳, 업무를 처리하는 곳, 비지니스(Business)단

// @Component // BeginService_imple beginService_imple = new BeginService_imple(); ==> "bean" 이라고 부른다.
@Service
public class BeginService_imple implements BeginService {

	// === 의존객체 주입하기(DI: Dependency Injection) ===
	
	// === 의존객체 주입하기(DI: Dependency Injection) === 
	// 1. 필드 주입 (Field Injection) 법 - 코드가 간단하고 빠르게 작성 가능하지만, 불변성 깨짐으로 인한 단점이 있어서 추천되지 않음.
  /*	
	@Autowired  // Type에 따라 알아서 Bean을 주입해준다.
	private BeginDAO dao;
  */	
    // Type 에 따라 Spring 컨테이너가 알아서 bean 으로 등록된 com.spring.app.begin.model.BeginDAO_imple 의 bean 을 dao 에 주입시켜준다. 
 	// 그러므로 dao 는 null 이 아니다.
	
	
	// 2. Setter 주입 (Setter Injection) 법 - Setter 메서드를 통해 주입. 불변성 깨짐으로 인한 단점이 있어서 추천되지 않음.
 /*	
	private BeginDAO dao;
	
	@Autowired
	public void setDao(BeginDAO dao) {
		this.dao = dao;
	}
 */	
		
	// 3. 생성자 주입 (Constructor Injection) 법 - Spring 에서 권장하는 방식 - 의존성을 생성자의 파라미터로 전달 받아 주입함.
	//                                       - final 키워드를 사용하여 불변 객체를 만들 수 있어 안정성이 높아, Spring에서 가장 권장하는 방식임.
	private final BeginDAO dao;
	
 //	@Autowired
	public BeginService_imple(BeginDAO dao) {
		this.dao = dao;
	}
	
	
    // mymvc_user.spring_test 테이블에 insert 하기
 	// hr.spring_exam 테이블에 insert 하기
	@Override
	public int insert() {
		
		int n = dao.insert();
		return n;
	}
	
	
	// spring_test 테이블에 select 하기
	@Override
	public List<BeginDTO> select() {
		
		List<BeginDTO> begindtoList = dao.select();
		return begindtoList;
	}

	// spring_test 테이블에 select 하기
	@Override
	public List<BeginDateDTO> select_datedto() {
		List<BeginDateDTO> begindatedtoList = dao.select_datedto();
		return begindatedtoList;
	}

	// spring_test 테이블에 select 하기
	@Override
	public List<Map<String, String>> select_map() {
		List<Map<String, String>> mapList = dao.select_map();
		return mapList;
	}

	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기  
	@Override
	public int insert_dto(BeginDTO bdto) {
		int n = dao.insert_dto(bdto);
		return n;
	}

	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기 
	@Override
	public int insert_datedto(BeginDateDTO bdatedto) {
		int n = dao.insert_datedto(bdatedto);
		return n;
	}

	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기
	@Override
	public int insert_map(Map<String, String> paraMap) {
		int n = dao.insert_map(paraMap);
		return n;
	}

	// spring_test 테이블에서 1개 행만 select 하기 
	@Override
	public BeginDTO select_one_dto(String no) {
		BeginDTO bdto = dao.select_one_dto(no);
		return bdto;
	}

	@Override
	public BeginDTO select_one_dto_PathVariable(Long no) {
		BeginDTO bdto = dao.select_one_dto(String.valueOf(no));
		return bdto;
	}

	@Override
	public Map<String, String> select_one_map(Long no) {
		Map<String, String> map = dao.select_one_map(no);
		return map;
	}


	// spring_test 테이블에서 1개 행만 update 하기
	@Override
	public int update_map(HashMap<String, String> paraMap) {
		int n = dao.update_map(paraMap);
		return n;
	}


	// spring_test 테이블에서 1개 행만 delete 하기
	@Override
	public int delete_one(Long no) {
		int n = dao.delete_one(no);
		return n;
	}


	// ArrayList 타입의 데이터를 DB에 insert 하기 
	@Override
	public int insert_haksaeng(List<HaksaengDTO> dtoList) {
		int n = dao.insert_haksaeng(dtoList);
		return n;
	}


	// SQL 구문의 WHERE 절에 in( ) 을 사용하기 
	@Override
	public List<HaksaengDTO> select_in(List<String> nameList) {
		List<HaksaengDTO> haksaengDtoList = dao.select_in(nameList); 
		return haksaengDtoList;
	}


	// SQL 구문의 WHERE 절에 in( ) 을 사용하기
	@Override
	public List<HaksaengDTO> select_in(String[] name_arr) {
		List<HaksaengDTO> haksaengDtoList = dao.select_in(name_arr); 
		return haksaengDtoList;
	}

}





