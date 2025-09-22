package com.spring.app.index.controller;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.spring.app.index.service.IndexService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// ==== 컨트롤러 선언 ====
// @Component
@Controller
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
@RequestMapping(value="/*")
public class IndexController {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
	private final IndexService service;
	
 /*	
	public IndexController(IndexService service) {
		this.service = service;
	}
 */	
	
	// ==== 메인 페이지 요청 ==== //
    @GetMapping("/")   //  http://localhost:9090/myspring
                       //  http://localhost:9090/myspring/
    public String main() {
    	return "redirect:/index";  // http://localhost:9090/myspring/index
    }
    
    
    @GetMapping("index")   // http://localhost:9090/myspring/index
    public String index(HttpServletRequest request, HttpServletResponse response) {
    	
    	List<Map<String, String>> mapList = service.getImgfilenameList();
    	
    	request.setAttribute("mapList", mapList);
    	
    	return "mycontent1/main/index";
    	//  /WEB-INF/views/mycontent1/main/index.jsp 파일을 만들어야 한다. 
    }
	
	
	
}







