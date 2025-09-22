package com.spring.app.begin.model;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.ibatis.annotations.Param;
import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import com.spring.app.begin.domain.BeginDTO;
import com.spring.app.begin.domain.BeginDateDTO;
import com.spring.app.begin.domain.HaksaengDTO;

//==== #3. Repository(DAO) 선언 ====

// @Component  //  BeginDAO_imple beginDAO_imple = new BeginDAO_imple(); ==> "bean" 이라고 부른다.
@Repository
public class BeginDAO_imple implements BeginDAO {

	// === 의존객체 주입하기(DI: Dependency Injection) ===
	
	// === 의존객체 주입하기(DI: Dependency Injection) === 
	// 1. 필드 주입 (Field Injection) 법 - 코드가 간단하고 빠르게 작성 가능하지만, 불변성 깨짐으로 인한 단점이 있어서 추천되지 않음. 
 /*	
	@Autowired  // Type에 따라 알아서 Bean을 주입해준다.
	@Qualifier("sqlsession") // SqlSessionTemplate 클래스의 bean 이 2개 이상 존재할 경우에는 반드시 @Qualifier("bean명") 으로 주입해야할 bean명을 표시해주어야 한다.!!! 
	private SqlSessionTemplate sql;
	// Type 에 따라 Spring 컨테이너가 알아서 root-context.xml 에 생성된 org.mybatis.spring.SqlSessionTemplate 의 bean 을  sql 에 주입시켜준다. 
    // 그러므로 sql 는 null 이 아니다.
	
	@Autowired  // Type에 따라 알아서 Bean을 주입해준다.
	@Qualifier("sqlsession_2") // SqlSessionTemplate 클래스의 bean 이 2개 이상 존재할 경우에는 반드시 @Qualifier("bean명") 으로 주입해야할 bean명을 표시해주어야 한다.!!! 
	private SqlSessionTemplate sql2;
	// Type 에 따라 Spring 컨테이너가 알아서 root-context.xml 에 생성된 org.mybatis.spring.SqlSessionTemplate 의 bean 을  sql2 에 주입시켜준다. 
    // 그러므로 sql2 는 null 이 아니다.
 */	
	
	
	// 2. Setter 주입 (Setter Injection) 법 - Setter 메서드를 통해 주입. 불변성 깨짐으로 인한 단점이 있어서 추천되지 않음.
 /*	
	private SqlSessionTemplate sql;
	private SqlSessionTemplate sql2;
	
	@Autowired
	public void setSql(@Qualifier("sqlsession") SqlSessionTemplate sql) {
		this.sql = sql;
	}
	
	@Autowired
	public void setSql2(@Qualifier("sqlsession_2") SqlSessionTemplate sql2) {
		this.sql2 = sql2;
	}
 */
	
	
	// 3. 생성자 주입 (Constructor Injection) 법 - Spring 에서 권장하는 방식 - 의존성을 생성자의 파라미터로 전달 받아 주입함.
	//                                       - final 키워드를 사용하여 불변 객체를 만들 수 있어 안정성이 높아, Spring에서 가장 권장하는 방식임.
	private final SqlSessionTemplate sql;
	private final SqlSessionTemplate sql2;
	
 //	@Autowired 
	public BeginDAO_imple(@Qualifier("sqlsession") SqlSessionTemplate sql 
			             ,@Qualifier("sqlsession_2") SqlSessionTemplate sql2) {
		this.sql = sql;
		this.sql2 = sql2;
	}
	
	
	// mymvc_user.spring_test 테이블에 insert 하기
	// hr.spring_exam 테이블에 insert 하기
	@Override
	public int insert() {
		
		int n1 = sql.insert("begin.test_insert");
		int n2 = sql2.insert("hr.exam_insert");
		
		return n1*n2;
	}


	// spring_test 테이블에 select 하기
	@Override
	public List<BeginDTO> select() {
		
		List<BeginDTO> begindtoList = sql.selectList("begin.select");
		return begindtoList;
	}

	// spring_test 테이블에 select 하기
	@Override
	public List<BeginDateDTO> select_datedto() {
		
		List<BeginDateDTO> begindatedtoList = sql.selectList("begin.select_datedto");
		return begindatedtoList;
	}

	// spring_test 테이블에 select 하기
	@Override
	public List<Map<String, String>> select_map() {

		List<Map<String, String>> mapList = sql.selectList("begin.select_map");
		return mapList;
	}

	
	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기
	@Override
	public int insert_dto(BeginDTO bdto) {
		int n = sql.insert("begin.insert_dto", bdto);
		return n;
	}

	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기
	@Override
	public int insert_datedto(BeginDateDTO bdatedto) {
		int n = sql.insert("begin.insert_datedto", bdatedto);
		return n;
	}

	// view단의 form 태그에서 입력받은 값을 spring_test 테이블에 insert 하기
	@Override
	public int insert_map(Map<String, String> paraMap) {
		int n = sql.insert("begin.insert_map", paraMap);
		return n;
	}

	// spring_test 테이블에서 1개 행만 select 하기
	@Override
	public BeginDTO select_one_dto(String no) {
		BeginDTO bdto = sql.selectOne("begin.select_one_dto", no);
		return bdto;
	}

	@Override
	public Map<String, String> select_one_map(Long no) {
		Map<String, String> map = sql.selectOne("begin.select_one_map", no);
		return map;
	}


	// spring_test 테이블에서 1개 행만 update 하기
	@Override
	public int update_map(HashMap<String, String> paraMap) {
		int n = sql.update("begin.update_map", paraMap);
		return n;
	}


	// spring_test 테이블에서 1개 행만 delete 하기
	@Override
	public int delete_one(Long no) {
		int n = sql.delete("begin.delete_one", no);
		return n;
	}


	// ArrayList 타입의 데이터를 DB에 insert 하기
	@Override
	public int insert_haksaeng(@Param("list") List<HaksaengDTO> dtoList) { // @Param("list")를 사용하여 XML 파일의 collection="list"와 매칭함. 무조건 @Param("list") 임.!!  
		                    // org.apache.ibatis.annotations.Param
		int n = sql.insert("begin.insert_haksaeng", dtoList);
		return n;
	}


	// SQL 구문의 WHERE 절에 in( ) 을 사용하기 
	@Override
	public List<HaksaengDTO> select_in(@Param("list") List<String> nameList) { // @Param("list")를 사용하여 XML 파일의 collection="list"와 매칭함. 무조건 @Param("list") 임.!!  
		                            // org.apache.ibatis.annotations.Param
		List<HaksaengDTO> haksaengDtoList = sql.selectList("begin.select_in_list", nameList);
		return haksaengDtoList;
	}


	// SQL 구문의 WHERE 절에 in( ) 을 사용하기 
	@Override
	public List<HaksaengDTO> select_in(@Param("array") String[] name_arr) {
		                            // org.apache.ibatis.annotations.Param
		List<HaksaengDTO> haksaengDtoList = sql.selectList("begin.select_in_array", name_arr);
		return haksaengDtoList;
	}

}







