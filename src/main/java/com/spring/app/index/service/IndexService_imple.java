package com.spring.app.index.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.spring.app.index.model.IndexDAO;

import lombok.RequiredArgsConstructor;

// ==== Service 선언 ==== 
// 트랜잭션 처리를 담당하는 곳, 업무를 처리하는 곳, 비지니스(Business)단
// @Component
@Service
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
public class IndexService_imple implements IndexService {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
    private final IndexDAO dao;
    
 /*   
    public IndexService_imple(IndexDAO dao) {
    	this.dao = dao;
    }
 */   
	
	@Override
	public List<Map<String, String>> getImgfilenameList() {
		
		List<Map<String, String>> mapList = dao.getImgfilenameList();
		return mapList;
	}

}





