package com.spring.app.begin.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.ModelAndView;

import com.spring.app.begin.domain.BeginDTO;
import com.spring.app.begin.domain.BeginDateDTO;
import com.spring.app.begin.domain.HaksaengDTO;
import com.spring.app.begin.service.BeginService;

import jakarta.servlet.http.HttpServletRequest;

/*
	사용자 웹브라우저 요청(View)  ==> DispatcherServlet ==> @Controller 클래스 <==>> Service단(핵심업무로직단, business logic단) <==>> Model단[Repository](DAO, DTO) <==>> myBatis <==>> DB(오라클)           
	(http://...  *.action)                                  |                                                                                                                              
	 ↑                                                View Resolver
	 |                                                      ↓
	 |                                                View단(.jsp 또는 Bean명)
	 -------------------------------------------------------| 
	
	사용자(클라이언트)가 웹브라우저에서 http://localhost:9090/myspring/test/insert.action 을 실행하면
	배치서술자인 web.xml 에 기술된 대로  org.springframework.web.servlet.DispatcherServlet 이 작동된다.
	DispatcherServlet 은 bean 으로 등록된 객체중 controller 빈을 찾아서  URL값이 "/begin/test/insert.action" 으로
	매핑된 메소드를 실행시키게 된다.                                               
	Service(서비스)단 객체를 업무 로직단(비지니스 로직단)이라고 부른다.
	Service(서비스)단 객체가 하는 일은 Model단에서 작성된 데이터베이스 관련 여러 메소드들 중 관련있는것들만을 모아 모아서
	하나의 트랜잭션 처리 작업이 이루어지도록 만들어주는 객체이다.
	여기서 업무라는 것은 데이터베이스와 관련된 처리 업무를 말하는 것으로 Model 단에서 작성된 메소드를 말하는 것이다.
	이 서비스 객체는 @Controller 단에서 넘겨받은 어떤 값을 가지고 Model 단에서 작성된 여러 메소드를 호출하여 실행되어지도록 해주는 것이다.
	실행되어진 결과값을 @Controller 단으로 넘겨준다.
*/

// ==== #1. 컨트롤러 선언 ====
// @Component  // BeginController beginController = new BeginController(); ==> "bean" 이라고 부른다.
/* XML에서 빈을 만드는 대신에 클래스명 앞에 @Component 어노테이션을 적어주면 해당 클래스는 bean으로 자동 등록된다. 
     그리고 bean의 이름(첫글자는 소문자)은 해당 클래스명이 된다. 
     즉, 여기서 bean의 이름은 beginController 가 된다. 
     여기서는 @Controller 를 사용하므로 @Component 기능이 이미 있으므로 @Component를 명기하지 않아도 BeginController 는 bean 으로 등록되어 스프링컨테이너가 자동적으로 관리해준다. 
*/
@Controller
@RequestMapping(value="/test/*")
public class BeginController {  

	// === 의존객체 주입하기(DI: Dependency Injection) ===
    // ※ 의존객체주입(DI : Dependency Injection) 
	//  ==> 스프링 프레임워크는 객체를 관리해주는 컨테이너를 제공해주고 있다.
	//      스프링 컨테이너는 bean으로 등록되어진 BeginController 클래스 객체가 사용되어질때, 
	//      BeginController 클래스의 인스턴스 객체변수(의존객체)인 BeginService service 에 
	//      자동적으로 bean 으로 등록되어 생성되어진 BeginService service 객체를  
	//      BeginController 클래스의 인스턴스 변수 객체로 사용되어지게끔 넣어주는 것을 의존객체주입(DI : Dependency Injection)이라고 부른다. 
	//      이것이 바로 IoC(Inversion of Control == 제어의 역전) 인 것이다.
	//      즉, 개발자가 인스턴스 변수 객체를 필요에 의해 생성해주던 것에서 탈피하여 스프링은 컨테이너에 객체를 담아 두고, 
	//      필요할 때에 컨테이너로부터 객체를 가져와 사용할 수 있도록 하고 있다. 
	//      스프링은 객체의 생성 및 생명주기를 관리할 수 있는 기능을 제공하고 있으므로, 더이상 개발자에 의해 객체를 생성 및 소멸하도록 하지 않고
	//      객체 생성 및 관리를 스프링 프레임워크가 가지고 있는 객체 관리기능을 사용하므로 Inversion of Control == 제어의 역전 이라고 부른다.  
	//      그래서 스프링 컨테이너를 IoC 컨테이너라고도 부른다.
	
	//  IOC(Inversion of Control) 란 ?
	//  ==> 스프링 프레임워크는 사용하고자 하는 객체를 빈형태로 이미 만들어 두고서 컨테이너(Container)에 넣어둔후
	//      필요한 객체사용시 컨테이너(Container)에서 꺼내어 사용하도록 되어있다.
	//      이와 같이 객체 생성 및 소멸에 대한 제어권을 개발자가 하는것이 아니라 스프링 Container 가 하게됨으로써 
	//      객체에 대한 제어역할이 개발자에게서 스프링 Container로 넘어가게 됨을 뜻하는 의미가 제어의 역전 
	//      즉, IOC(Inversion of Control) 이라고 부른다.
	
	
	//  === 느슨한 결합 ===
	//      스프링 컨테이너가 BeginController 클래스 객체에서 BeginService 클래스 객체를 사용할 수 있도록 
	//      만들어주는 것을 "느슨한 결합" 이라고 부른다.
	//      느스한 결합은 BeginController 객체가 메모리에서 삭제되더라도 BeginService service 객체는 메모리에서 동시에 삭제되는 것이 아니라 남아 있다.
	
	// ===> 단단한 결합(개발자가 인스턴스 변수 객체를 필요에 의해서 생성해주던 것)
	// private BeginService service = new BeginService_imple(); 
	// ===> BeginController 객체가 메모리에서 삭제 되어지면  BeginService service 객체는 멤버변수(필드)이므로 메모리에서 자동적으로 삭제되어진다.	
	
	// === 의존객체 주입하기(DI: Dependency Injection) === 
	// 1. 필드 주입 (Field Injection) 법 - 코드가 간단하고 빠르게 작성 가능하지만, 불변성 깨짐으로 인한 단점이 있어서 추천되지 않음.
 /*	
	@Autowired  // Type에 따라 알아서 Bean을 주입해준다.
	private BeginService service;
 */	
	
	// 2. Setter 주입 (Setter Injection) 법 - Setter 메서드를 통해 주입. 불변성 깨짐으로 인한 단점이 있어서 추천되지 않음.
 /*	
	private BeginService service;
 	
 	@Autowired
 	public void setService_2(BeginService service) {
 		this.service = service;
 	}
 */	
	
	// 3. 생성자 주입 (Constructor Injection) 법 - Spring 에서 권장하는 방식 - 의존성을 생성자의 파라미터로 전달 받아 주입함.
	//                                       - final 키워드를 사용하여 불변 객체를 만들 수 있어 안정성이 높아, Spring에서 가장 권장하는 방식임.
 	private final BeginService service;
	
 //	@Autowired  // 생성자가 오로지 하나만 있을 때에만 Spring 이 알아서 DI(의존성 주입) 해주므로 @Autowired 생략가능함(Spring 4.3 부터 지원해줌). 
                // 하지만 생성자가 복수개 이라면 Spring 이 어느 생성자에 DI(의존성 주입)를 해줄지 결정을 내리자 못하므로 반드시 @Autowired 를 적어야 함. 
 	public BeginController(BeginService service) {
 		this.service = service;
 	}
	
	
	
 // http://localhost:9090/myspring/test/insert
 //	@RequestMapping(value="insert", method= {RequestMethod.GET})  // 오로지 GET방식만 허락하는 것임
 //	@RequestMapping(value="insert", method= {RequestMethod.POST}) // 오로지 POST방식만 허락하는 것임
 //	@RequestMapping(value="insert") // GET방식 또는 POST방식 둘 모두 허락하는 것임.
	
	// Spring Boot 에서는 @RequestMapping 을 사용하지 말고 @GetMapping(오로지 GET방식만 허락하는 것임) 또는 @PostMapping(오로지 POST방식만 허락하는 것임) 을 사용하는 것을 권장함.!!
	// Spring Framework legacy 에서는 @RequestMapping 을 사용해도 괜찮으며 사용하지 말라는 권장 메시지가 나오지 않음. 
	
 // @GetMapping(value="insert")  // 오로지 GET방식만 허락하는 것임
 // @PostMapping(value="insert") // 오로지 POST방식만 허락하는 것임
 // @GetMapping(path="insert")   // value 또는 path 는 동일한 결과를 가지므로 아무거나 사용하면 된다.
	
 	// 웹브라우저에서 실행
	@GetMapping("insert") // value 또는 path 는 생략가능함.  http://localhost:9090/myspring/test/insert
	public String insert(HttpServletRequest request) {
		
		int n = service.insert();
		
		String message = "";
		
		if(n==1) {
			message = "데이터 입력 성공!!";
		}
		else {
			message = "데이터 입력 실패!!";
		}
		
		request.setAttribute("message", message);
		request.setAttribute("n", n);
		
		return "begin/insert";
		//   /WEB-INF/views/begin/insert.jsp 파일을 만들어야 한다.
	}
	
	// 먼저 오라클에서
	/*
	   insert into spring_test(no, name, writeday)
       values(102, '김태희', default);

       insert into spring_test(no, name, writeday)
       values(103, '변우석', default);  

       commit; 
       
             을 먼저 하고서 다음의 것을 한다.
	*/
	
	// 웹브라우저에서 실행
	@GetMapping("select")  //  http://localhost:9090/myspring/test/select
	public String select(HttpServletRequest request) {
		
		List<BeginDTO> begindtoList = service.select();
		
		request.setAttribute("begindtoList", begindtoList);
		
		return "begin/select";
	    //   /WEB-INF/views/begin/select.jsp 파일을 만들어야 한다.
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("select_datedto")  //  http://localhost:9090/myspring/test/select_datedto
	public String select_datedto(HttpServletRequest request) {
		
		List<BeginDateDTO> begindatedtoList = service.select_datedto();
		
		request.setAttribute("begindatedtoList", begindatedtoList);
		
		return "begin/select_datedto";
	    //   /WEB-INF/views/begin/select_datedto.jsp 파일을 만들어야 한다.
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("select_map")  //  http://localhost:9090/myspring/test/select_map
	public String select_map(HttpServletRequest request) {
		
		List<Map<String, String>> mapList = service.select_map();
		
		request.setAttribute("mapList", mapList);
		
		return "begin/select_map";
	    //   /WEB-INF/views/begin/select_map.jsp 파일을 만들어야 한다.
	}
	
	
	// 웹브라우저에서 실행
 //	@RequestMapping(value="form_request", method= {RequestMethod.GET})  // 오로지 GET방식만 허락하는 것임
 //	@RequestMapping(value="form_request", method= {RequestMethod.POST}) // 오로지 POST방식만 허락하는 것임
 //	@RequestMapping(value="form_request") // GET방식 또는 POST방식 둘 모두 허락하는 것임.
	@RequestMapping(path="form_request")  // GET방식 또는 POST방식 둘 모두 허락하는 것임.
	public String form_request(HttpServletRequest request) {
		
		String method = request.getMethod();
		
		if("GET".equalsIgnoreCase(method)) { // GET 방식이라면 
			return "begin/form_request";  // view 단 페이지를 띄워라.
		    //   /WEB-INF/views/begin/form_request.jsp 파일을 만들어야 한다.
		}
		else { // POST 방식이라면 
			String no = request.getParameter("no");
			String name = request.getParameter("name");
			
			BeginDTO bdto = new BeginDTO();
			bdto.setNo(no);
			bdto.setName(name);
			
			int n = service.insert_dto(bdto); 
			
			if(n==1) {
				return "redirect:/test/select";
				//   /test/select.action  URL 로 redirect(페이지이동)해라는 말이다.  
			}
			else {
				return "redirect:/test/form_request";
			    //   /test/form_request.action  URL 로 redirect(페이지이동)해라는 말이다.
			}
			
		}
		
	}
	
	
	// 웹브라우저에서 실행
	@RequestMapping(path="form_dto")  // GET방식 또는 POST방식 둘 모두 허락하는 것임.
	public String form_dto(HttpServletRequest request, BeginDTO bdto) {
		
		String method = request.getMethod();
		
		if("GET".equalsIgnoreCase(method)) { // GET 방식이라면 
			return "begin/form_dto";  // view 단 페이지를 띄워라.
		    //   /WEB-INF/views/begin/form_dto.jsp 파일을 만들어야 한다.
		}
		else { // POST 방식이라면 
			
			int n = service.insert_dto(bdto); 
			
			if(n==1) {
				return "redirect:/test/select";
				//   /test/select.action  URL 로 redirect(페이지이동)해라는 말이다.  
			}
			else {
				return "redirect:/test/form_dto";
			    //   /test/form_dto.action  URL 로 redirect(페이지이동)해라는 말이다.
			}
			
		}
		
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("form_begindto") // GET방식만 허락하는 것임.
	public String form_begindto() {
		
		return "begin/form_begindto";  // view 단 페이지를 띄워라.
	    //   /WEB-INF/views/begin/form_begindto.jsp 파일을 만들어야 한다.
	}
	
	
	@PostMapping("form_begindto") // POST방식만 허락하는 것임.
	public String form_begindto(BeginDTO bdto) {
		
		int n = service.insert_dto(bdto); 
		
		if(n==1) {
			return "redirect:/test/select";
			//   /test/select.action  URL 로 redirect(페이지이동)해라는 말이다.  
		}
		else {
			return "redirect:/test/form_begindto";
		    //   /test/form_begindto.action  URL 로 redirect(페이지이동)해라는 말이다.
		}
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("form_begindatedto") // GET방식만 허락하는 것임.
	public String form_begindatedto() {
		
		return "begin/form_begindatedto";  // view 단 페이지를 띄워라.
	    //   /WEB-INF/views/begin/form_begindatedto.jsp 파일을 만들어야 한다.
	}
	
	
	@PostMapping("form_begindatedto") // POST방식만 허락하는 것임.
	public String form_begindatedto(BeginDateDTO bdatedto) {
		
		int n = service.insert_datedto(bdatedto);
		
		if(n==1) {
			return "redirect:/test/select";
			//   /test/select.action  URL 로 redirect(페이지이동)해라는 말이다.  
		}
		else {
			return "redirect:/test/form_begindatedto";
		    //   /test/form_begindatedto.action  URL 로 redirect(페이지이동)해라는 말이다.
		}
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("form_request_map") // GET방식만 허락하는 것임.
	public String form_request_map() {
		
		return "begin/form_request_map";  // view 단 페이지를 띄워라.
	    //   /WEB-INF/views/begin/form_request_map.jsp 파일을 만들어야 한다.
	}
	
	
	@PostMapping("form_request_map") // POST방식만 허락하는 것임.
	public String form_request_map(HttpServletRequest request) {
		
		String no = request.getParameter("no");
		String name = request.getParameter("name");
		
		Map<String, String> paraMap = new HashMap<>();
		paraMap.put("no", no);
		paraMap.put("name", name);
		
		int n = service.insert_map(paraMap);
		
		if(n==1) {
			return "redirect:/test/select";
			//   /test/select.action  URL 로 redirect(페이지이동)해라는 말이다.  
		}
		else {
			return "redirect:/test/form_request_map";
		    //   /test/form_request_map.action  URL 로 redirect(페이지이동)해라는 말이다.
		}
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("form_RequestParam_Map") // GET방식만 허락하는 것임.
	public String form_RequestParam_Map() {
		
		return "begin/form_RequestParam_Map";  // view 단 페이지를 띄워라.
	    //   /WEB-INF/views/begin/form_RequestParam_Map.jsp 파일을 만들어야 한다.
	}
	
	
	@PostMapping("form_RequestParam_Map") 
	public String form_RequestParam_Map(@RequestParam Map<String, String> paraMap) {
		/* 폼에서 건네준 값들을 컨트롤러에서 Map 으로 받을수 있음.
		     반드시 @RequestParam 을 Map 앞에 붙여 주어야 함. 안 붙이면 오류발생함!!!
                    이때 Map 의 key 값은 자동적으로 폼의 name 명이 key 값이 되어짐. */
		
		int n = service.insert_map(paraMap);
		
		if(n==1) {
			return "redirect:/test/select_map";
		}
		else {
			return "redirect:/test/form_RequestParam_Map";
		}
		
	}
	
	
	//////////////////////////////////////////////////////////////////////
	
	// 웹브라우저에서 실행
	@GetMapping("select_all_1")  //  http://localhost:9090/myspring/test/select_all_1
	public String select_all(HttpServletRequest request) {
		
		List<BeginDTO> begindtoList = service.select();
		
		request.setAttribute("begindtoList", begindtoList);
		
		return "begin/select_all_1";
	    //   /WEB-INF/views/begin/select_all_1.jsp 파일을 만들어야 한다.
	}
	
	
 /*	
	@GetMapping("select_one")
	public String select_one(HttpServletRequest request) {
		
		String no = request.getParameter("no");
		BeginDTO bdto = service.select_one_dto(no);
		request.setAttribute("bdto", bdto);
		
		return "begin/select_one";
	}
 */	
 // 또는	
	@GetMapping("select_one")
	public String select_one(// @RequestParam(name="no") String no,
			                 // 또는 
			                 // @RequestParam(value="no") String no,
			                 // 또는
			                 // @RequestParam String no,
			                 // 또는
			                    @RequestParam(name="no", defaultValue="102") String no,
			                    HttpServletRequest request) {
		
		BeginDTO bdto = service.select_one_dto(no);
		request.setAttribute("bdto", bdto);
		
		return "begin/select_one";
	}
	
	
	//////////////////////////////////////////////////////////////////////
	// === @PathVariable 어노테이션에 대해서 알아보기 === //
	
	// 웹브라우저에서 실행
	@GetMapping("select_all_2")  //  http://localhost:9090/myspring/test/select_all_2
	public String select_all_PathVariable(HttpServletRequest request) {
		
		List<BeginDTO> begindtoList = service.select();
		
		request.setAttribute("begindtoList", begindtoList);
		
		return "begin/select_all_2";
	    //   /WEB-INF/views/begin/select_all_2.jsp 파일을 만들어야 한다.
	}
	
	
	@GetMapping("select_one/{no}")  // http://localhost:9090/myspring/test/select_one/102
	                                       // http://localhost:9090/myspring/test/select_one/103
	                                       // http://localhost:9090/myspring/test/select_one/9001 
	public String select_one_PathVariable(// @PathVariable Long no,
			                              // 또는
			                              @PathVariable("no") Long no,
			                              HttpServletRequest request) { 
		
		BeginDTO bdto = service.select_one_dto_PathVariable(no);
		request.setAttribute("bdto", bdto);
		
		return "begin/select_one_PathVariable";
	}
	
	
	///////////////////////////////////////////////////////////////////////
	
	// ================= Ajax 연습 시작 ===================== //
	
	// 웹브라우저에서 실행
	@GetMapping("ajax_form_1")
 	public String ajax_form_1() {
 		
 		return "begin/ajax_form_1";
 	}
	
	
 /*
     @ResponseBody 란?
	  메소드에 @ResponseBody Annotation이 되어 있으면 return 되는 값은 View 단 페이지를 통해서 출력되는 것이 아니라 
	 return 되어지는 값이 문자열이라면 문자열 그 자체를 웹브라우저에 바로 직접 쓰여지게 하는 것이고,
	 return 되어지는 값이 객체(VO, Map, List<E>) 이라면 자동적을 JSON 형태로 변형되어 JSON 값을 Return 시켜준다.
	 일반적으로 JSON 값을 Return 할때 많이 사용된다. 
	 
    >>> 스프링에서 json 또는 gson을 사용한 ajax 구현시 데이터를 화면에 출력해 줄때 한글로 된 데이터가 '?'로 출력되어 한글이 깨지는 현상이 있다. 
              이것을 해결하는 방법은 @RequestMapping 어노테이션의 속성 중 produces="text/plain;charset=UTF-8" 를 사용하면 
              응답 페이지에 대한 UTF-8 인코딩이 가능하여 한글 깨짐을 방지 할 수 있다. <<< 
 */
	
 /*  == [참고] ==
	@Controller 어노테이션을 사용하면, 기본적으로 view 페이지를 찾아서 띄어주는 역할을 한다.
	하지만 REST-API(JSON, XML)를 개발해야하는 상황이라면 각 메소드마다 @ResponseBody를 붙여주면 
	메소드가 문자열로 리턴하면 문자열을 그대로 반환해주고, 
	메소드가 객체형태[VO(DTO), Map, List<E>]로 리턴하면 객체를 자동적으로 JSON 형태로 바뀌어 반환해준다. 
	즉, @ResponseBody 어노테이션은 view 페이지가 아닌 응답값 그대로 반환하거나 JSON 형태로 바뀌어 반환하려고 할 때 사용하는 것이다.
	 
	@RestController 를 사용하면, 각 메소드마다 @ResponseBody 어노테이션을 붙이지 않는다. 자동적으로 메소드마다 @ResponseBody 을 붙인 기능을 하도록 되어있다.
	즉, @RestController 가 @Controller 에 @ResponseBody 기능을 합친것이다.
	@RestController 는 Spring 4.0 에서 새로이 추가된 어노테이션 이다.
	
	REST-API 란? REST 를 기반으로 만들어진 API 를 말한다.
	- REST(REpresentational State Transfer) 란? 자원을 이름으로 구분하여 해당자원의 상태를 주고 받는것. http 프로토콜을 사용한 소프트웨어 개발의 아키텍처중 하나임.
	- 즉, REST 란 HTTP URI(Uniform Resource Identifier)로서 자원(Resource)을 나타내고,
	             HTTP Method(POST, GET, PUT, DELETE, PATCH)를 통해 
	                       해당자원(URI)에 대한 CRUD 작업을 적용하는 것을 말하며, HTTP 메시지의 포맷은 JSON 을 사용한다.
	             Create : 데이터생성(POST) , 
	             Read : 데이터조회(GET) , 
	             Update : 데이터수정(PUT, PATCH),                        
	             Delete : 데이터삭제(DELETE) 
	             
	- API(Application Programming Interface)는 애플리케이션 프로그래밍 인터페이스를 뜻하며, 
	   소프트웨어 프로그램간에 데이터와 기능을 교환할 수 있도록 하는 규칙이나 프로토콜을 의미한다.                       
 */	
	// 웹브라우저에서 실행
	@GetMapping("ajax_test1")
 	@ResponseBody
	public String ajax_test1() {
		return "Spring Ajax Test1";
	}
	
	// 웹브라우저에서 실행
	@GetMapping(path="ajax_test2", produces="text/plain;charset=UTF-8")
 	@ResponseBody
	public String ajax_test2() {
		return "Spring Ajax 연습입니다";
	}
	
	
	@PostMapping("ajax_insert_1")
	@ResponseBody
	public String ajax_insert_1(BeginDTO bdto) {
		
	 	int n = service.insert_dto(bdto);
	 	
	 	JSONObject jsonObj = new JSONObject(); // {}
	 	jsonObj.put("n", n);
	 	
	 	return jsonObj.toString(); // "{"n":1}"
	}
	
	
	
	@GetMapping(path="ajax_select_1", produces="text/plain;charset=UTF-8")
	@ResponseBody
	public String ajax_select_1() {
		
		List<BeginDTO> begindtoList = service.select();
		
		JSONArray jsonArr = new JSONArray(); // []
		
		if(begindtoList != null) {
			for(BeginDTO dto : begindtoList) {
				JSONObject jsonObj = new JSONObject(); // {}
				jsonObj.put("no", dto.getNo());
				jsonObj.put("name", dto.getName());
				jsonObj.put("writeday", dto.getWriteday());
				// {"no":"5006","name":"오천육","writeday":"2025-07-14 12:05:12"}
				
				jsonArr.put(jsonObj);
				// [{"no":"5006","name":"오천육","writeday":"2025-07-14 12:05:12"}]
			}// end of for-----------------
		}
		
		return jsonArr.toString();
		/*
		    []
		    또는
		    [{"no":"9006","name":"구천육","writeday":"2025-07-14 09:20:29"}
		    ,{"no":"9005","name":"구천오","writeday":"2025-07-11 17:31:10"}
		    ,{"no":"9004","name":"구천사","writeday":"2025-07-12 00:00:00"}
		    ,{"no":"9003","name":"구천삼","writeday":"2025-07-11 16:37:00"}
		    ,{"no":"9002","name":"구천이","writeday":"2025-07-11 16:28:30"}
		    ,{"no":"9001","name":"구천일","writeday":"2025-07-11 16:20:04"}
		    ,{"no":"6001","name":"육천일","writeday":"2025-07-14 11:40:28"}
		    ,{"no":"103","name":"변우석","writeday":"2025-07-11 11:42:29"}
		    ,{"no":"102","name":"김태희","writeday":"2025-07-11 11:42:29"}
		    ,{"no":"101","name":"이순신","writeday":"2025-07-11 12:44:28"}
		    ,{"no":"101","name":"이순신","writeday":"2025-07-11 10:19:14"}] 
		 */
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("ajax_form_2")
 	public String ajax_form_2() {
 		
 		return "begin/ajax_form_2";
 	}
	
	
	@PostMapping("ajax_insert_2")
	@ResponseBody
	public Map<String, Integer> ajax_insert_2(BeginDTO bdto) {
		
	 	int n = service.insert_dto(bdto);
	 	
	 	Map<String, Integer> map = new HashMap<>();
	 	map.put("n", n);
	 	
	 	return map; // "{"n":1}"
	 // return 되어지는 값이 객체(DTO, Map, List<E>) 이라면 자동적으로 JSON 형태로 변형되어 JSON 값을 return 시켜준다. 
	}
	
	
	@PostMapping("ajax_insert_2_2")
	@ResponseBody
	public Map<String, Integer> ajax_insert_2_2(@RequestBody BeginDTO bdto) {
		// @RequestBody 은 입력받는 데이터 값이 JSON 형태의 문자열 이므로, 이것(JSON 형태의 문자열)을 자동적으로 자바의 객체로 변형시켜주는 것이 @RequestBody 이다. 
		
		int n = service.insert_dto(bdto);
	 	
	 	Map<String, Integer> map = new HashMap<>();
	 	map.put("n", n);
	 	
	 	return map; // "{"n":1}"
	 // return 되어지는 값이 객체(DTO, Map, List<E>) 이라면 자동적으로 JSON 형태로 변형되어 JSON 값을 return 시켜준다. 
	}
	
	
	
	@GetMapping("ajax_select_2")
	@ResponseBody
	public List<BeginDTO> ajax_select_2() {
		
		List<BeginDTO> begindtoList = service.select();
		// BeginDTO 의 getXXX() 의 XXX 를 첫번째 글자는 소문자로 바꾼것이 JSON 의 키(key)명이 된다. 
		
		return begindtoList;
		// return 되어지는 값이 객체(DTO, Map, List<E>) 이라면 자동적으로 JSON 형태로 변형되어 JSON 값을 return 시켜준다.
		
		/*
		 [{"no":"9006","name":"구천육","writeday":"2025-07-14 09:20:29"}
		 ,{"no":"9005","name":"구천오","writeday":"2025-07-11 17:31:10"}
		 ,{"no":"9004","name":"구천사","writeday":"2025-07-12 00:00:00"}
		 ,{"no":"9003","name":"구천삼","writeday":"2025-07-11 16:37:00"}
		 ,{"no":"9002","name":"구천이","writeday":"2025-07-11 16:28:30"}
		 ,{"no":"9001","name":"구천일","writeday":"2025-07-11 16:20:04"}
		 ,{"no":"6002","name":"육천이","writeday":"2025-07-14 12:11:12"}
		 ,{"no":"6001","name":"육천일","writeday":"2025-07-14 11:40:28"}
		 ,{"no":"103","name":"변우석","writeday":"2025-07-11 11:42:29"}
		 ,{"no":"102","name":"김태희","writeday":"2025-07-11 11:42:29"}
		 ,{"no":"101","name":"이순신","writeday":"2025-07-11 10:19:14"}
		 ,{"no":"101","name":"이순신","writeday":"2025-07-11 12:44:28"}] 
		*/
	}
	
	
	@GetMapping("ajax_select_dto_one")
	@ResponseBody
	public BeginDTO ajax_select_dto_one() {
		
		BeginDTO dto = new BeginDTO();
		
		List<BeginDTO> begindtoList = service.select();
		
		if(begindtoList != null && begindtoList.size() > 0) {
			dto = begindtoList.get(0);
		}
		
		return dto;
		/*    
	       {"no":"5003","name":"오천삼","writeday":"2025-07-14 14:30:58"}
	              또는
	       {"no":null,"name":null,"writeday":null} 
	    */
	}
	
	
	// 웹브라우저에서 실행
	@GetMapping("ajax_form_3")
 	public String ajax_form_3() {
 		
 		return "begin/ajax_form_3";
 	}
	
	
	@PostMapping("ajax_insert_3")
	@ResponseBody
	public Map<String, Integer> ajax_insert_3(@RequestBody HashMap<String, String> paraMap){
		// @RequestBody 은 입력받는 데이터 값이 JSON 형태의 문자열 이므로, 이것(JSON 형태의 문자열)을 자동적으로 자바의 객체로 변형시켜주는 것이 @RequestBody 이다.
		/* 이때 paraMap 의 key 값은 자동적으로 JSON 의  key가  Map 의 key 값이 되어짐. */
		
		int n = service.insert_map(paraMap);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("n", n);
		
		return map;  // "{"n":1}"
	}
	
	
	@GetMapping("ajax_select_3")
	@ResponseBody
	public List<Map<String, String>> ajax_select_3() {
		
		List<Map<String, String>> mapList = service.select_map();
		
		return mapList;
		/*    
		   [{"NO":"5003","WRITEDAY":"2025-07-14 14:30:58","NAME":"오천삼"}
		   ,{"NO":"5002","WRITEDAY":"2025-07-14 14:06:36","NAME":"오천이"}
		   ,{"NO":"5001","WRITEDAY":"2025-07-14 12:38:50","NAME":"오천일"}
		   ,{"NO":"6002","WRITEDAY":"2025-07-14 12:11:12","NAME":"육천이"}
		   ,{"NO":"6001","WRITEDAY":"2025-07-14 11:40:28","NAME":"육천일"}
		   ,{"NO":"9006","WRITEDAY":"2025-07-14 09:20:29","NAME":"구천육"}
		   ,{"NO":"9004","WRITEDAY":"2025-07-12 00:00:00","NAME":"구천사"}
		   ,{"NO":"9005","WRITEDAY":"2025-07-11 17:31:10","NAME":"구천오"}
		   ,{"NO":"9003","WRITEDAY":"2025-07-11 16:37:00","NAME":"구천삼"}
		   ,{"NO":"9002","WRITEDAY":"2025-07-11 16:28:30","NAME":"구천이"}
		   ,{"NO":"9001","WRITEDAY":"2025-07-11 16:20:04","NAME":"구천일"}
		   ,{"NO":"101","WRITEDAY":"2025-07-11 12:44:28","NAME":"이순신"}
		   ,{"NO":"103","WRITEDAY":"2025-07-11 11:42:29","NAME":"변우석"}
		   ,{"NO":"102","WRITEDAY":"2025-07-11 11:42:29","NAME":"김태희"}
		   ,{"NO":"101","WRITEDAY":"2025-07-11 10:19:14","NAME":"이순신"}]
		   
		   또는
		   []
		*/
	}
	
	
	@GetMapping("ajax_select_map_one")
	@ResponseBody
	public Map<String, String> ajax_select_map_one(){
		
		Map<String, String> map = new HashMap<>();
		
		List<Map<String, String>> mapList = service.select_map();
		
		if(mapList != null && mapList.size() > 0) {
			map = mapList.get(0);
		}
		
		return map;
		/*
		   {"NO":"5003","WRITEDAY":"2025-07-14 14:30:58","NAME":"오천삼"}
		     또는
		   {}
		*/    
	}
	
	
	//////////////////////////////////////////////////////
	// ========== REST-API 시작 ==================
	/* 
		REST-API 란? REST 를 기반으로 만들어진 API 를 말한다.
		  - REST(REpresentational State Transfer) 란? 자원을 이름으로 구분하여 해당자원의 상태를 주고 받는것. http 프로토콜을 사용한 소프트웨어 개발의 아키텍처중 하나임.
		  - 즉, REST 란 HTTP URI(Uniform Resource Identifier)로서 자원(Resource)을 나타내고,
		HTTP Method(POST, GET, PUT, DELETE, PATCH)를 통해 
		해당자원(URI)에 대한 CRUD 작업을 적용하는 것을 말하며, HTTP 메시지의 포맷은 JSON 을 사용한다.
		Create : 데이터생성(POST) , 
		Read   : 데이터조회(GET) , 
		Update : 데이터수정(PUT, PATCH),                        
		Delete : 데이터삭제(DELETE) 
		
		- API(Application Programming Interface)는 애플리케이션 프로그래밍 인터페이스를 뜻하며, 
		소프트웨어 프로그램간에 데이터와 기능을 교환할 수 있도록 하는 규칙이나 프로토콜을 의미한다.
	*/
	
	 // 웹브라우저에서 실행
	 @GetMapping("select_all_crud")  // http://localhost:9090/myspring/test/select_all_crud
	 public String select_all_crud() {
		 
		 return "begin/select_all_crud";
		 //   /WEB-INF/views/begin/select_all_crud.jsp  페이지를 만들어야 한다.
	 }
	
	 
	// 먼저, 위에서 만든 것을 웹브라우저에서 http://localhost:9090/myspring/test/select_all_crud 을 실행하여 화면을 띄운다. 
	@GetMapping("select_all_view") 
	@ResponseBody
	public List<Map<String, String>> select_all_view(){
		
		List<Map<String, String>> mapList = service.select_map();
		return mapList;
	}
	 
	
	@PostMapping("crud/create_update")
	@ResponseBody
	public Map<String, Integer> create_crud(@RequestBody HashMap<String, String> paraMap){
		// @RequestBody 은 입력받는 데이터 값이 JSON 형태의 문자열 이므로, 이것(JSON 형태의 문자열)을 자동적으로 자바의 객체로 변형시켜주는 것이 @RequestBody 이다.
		/* 이때 paraMap 의 key 값은 자동적으로 JSON 의  key가  Map 의 key 값이 되어짐. */
		
		int n = service.insert_map(paraMap);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("n", n);
		
		return map;
	}
	
	
	@GetMapping("crud/{no}")
	@ResponseBody
	public Map<String, String> select_one_crud(@PathVariable("no") Long no) {
	
		Map<String, String> map = service.select_one_map(no);
		return map;
		// {"NO":"7001","WRITEDAY":"2025-07-14 16:23:28","NAME":"칠천일"}
	}
	
	
	
	@PutMapping("crud/create_update")
	@ResponseBody
	public Map<String, Integer> update_crud(@RequestBody HashMap<String, String> paraMap){
		
		int n = service.update_map(paraMap);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("n", n);
		
		return map; // "{"n":1}"
	}
	
	
	@DeleteMapping("crud/{no}")
	@ResponseBody
	public Map<String, Integer> delete_one_crud(@PathVariable("no") Long no) {
		
		int n = service.delete_one(no);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("n", n);
		
		return map;  // "{"n":1}"
	}
	// ========== REST-API 끝 ==================
	/////////////////////////////////////////////////////////
	
	// ================= Ajax 연습 끝 ===================== //
	
	
	// === 이제부터는 뷰단을 나타내어줄때 return 타입을 String 을 사용하지 않고 ModelAndView 를 사용해보겠습니다. === //
	@GetMapping("modelandview_select")
	public ModelAndView modelandview_select(ModelAndView mav) {
		
		List<BeginDTO> begindtoList = service.select();
		
		mav.addObject("begindtoList", begindtoList);
	//  위의 것은
	//  request.setAttribute("begindtoList", begindtoList);	와 같은 것이다. 
		
		mav.setViewName("begin/modelandview_select");
	//  view 단 페이지의 파일명 지정하기
	//  /WEB-INF/views/begin/modelandview_select.jsp 파일을 만들어야 한다.	
		
		return mav;
	}
	
	
	// ==== ArrayList 타입의 데이터를 DB에 insert 하는 예제 ==== //
	@GetMapping(path="haksaeng/insert", produces="text/plain;charset=UTF-8")  // http://localhost:9090/myspring/test/haksaeng/insert
	@ResponseBody
	public String insert() {
		
		List<HaksaengDTO> dtoList = new ArrayList<>();
		
		for(int i=0; i<5; i++) {
			HaksaengDTO dto = new HaksaengDTO();
			dto.setHakbun("2025-"+(i+1));
			dto.setName("이순신"+(i+1));
			dto.setEmail("leess"+(i+1)+"@gmail.com");
			
			dtoList.add(dto);
		}// end of for-------------------
		
		int n = service.insert_haksaeng(dtoList);
		
		return "학생 " + n + "명을 입력 성공했습니다.";
		// 학생 5명을 입력 성공했습니다.
	}
	
	
	// === SQL 구문의 WHERE 절에 in( ) 을 사용하는 예제 === //
	@GetMapping("haksaeng/select_in")  // http://localhost:9090/myspring/test/haksaeng/select_in
	public String select_in(HttpServletRequest request) {
		
		List<String> nameList = new ArrayList<>();
		nameList.add("이순신2");
		nameList.add("이순신3");
		nameList.add("이순신4");
		
		List<HaksaengDTO> haksaengDtoList = service.select_in(nameList);
		
		request.setAttribute("haksaengDtoList", haksaengDtoList);
		
		////////////////////////////////////////////////////////////////
		
		String names = "이순신3,이순신4,이순신5";
		String[] name_arr = names.split("\\,");
		
		List<HaksaengDTO> haksaengDtoList2 = service.select_in(name_arr);
		
		request.setAttribute("haksaengDtoList2", haksaengDtoList2);
		
		return "begin/select_in";
		//  /WEB-INF/views/begin/select_in.jsp 파일을 만들어야 한다.
	}
	
	
	
	
}







