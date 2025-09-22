package com.spring.app.aop;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.board.service.BoardService;
import com.spring.app.common.MyUtil;
import com.spring.app.employees.service.EmpService;
import com.spring.app.member.domain.MemberDTO;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// === 공통관심사 클래스(Aspect 클래스) 생성하기 === //
// AOP(Aspect Oriented Programming)

@Aspect      // 공통관심사 클래스(Aspect 클래스)로 등록된다.
@Component   // bean 으로 등록된다.
// !!! 중요 !!! MyspringApplication 클래스에서 @EnableAspectJAutoProxy 을 기재해야 한다.!!! 
public class CommonAop {

	// ===== Before Advice(보조업무) 만들기 ====== // 
	/*
	    주업무(<예: 글쓰기, 글수정, 댓글쓰기, 직원목록조회 등등>)를 실행하기 앞서서  
	    이러한 주업무들은 먼저 로그인을 해야만 사용가능한 작업이므로
	    주업무에 대한 보조업무<예: 로그인 유무검사> 객체로 로그인 여부를 체크하는
	    관심 클래스(Aspect 클래스)를 생성하여 포인트컷(주업무)과 어드바이스(보조업무)를 생성하여
	    동작하도록 만들겠다.
	*/
	
	// === Pointcut(주업무)을 설정해야 한다. === //
	//     Pointcut 이란 공통관심사<예: 로그인 유무검사>를 필요로 하는 메소드를 말한다.
	@Pointcut("execution(public * com.spring.app..*Controller.requiredLogin_*(..))")
	public void requiredLogin() {}
	
	// === Before Advice(공통관심사, 보조업무)를 구현한다. === //
	@Before("requiredLogin()")
	public void loginCheck(JoinPoint joinpoint) { // 로그인 유무 검사를 하는 메소드 작성하기 
		// JoinPoint joinpoint 는 포인트컷 되어진 주업무의 메소드이다.
		
		// 로그인 유무를 확인하기 위해서는 request 를 통해 session 을 얻어와야 한다. 
		HttpServletRequest request = (HttpServletRequest) joinpoint.getArgs()[0]; // 주업무 메소드의 첫번째 파라미터를 얻어오는 것이다. 
		HttpServletResponse response = (HttpServletResponse) joinpoint.getArgs()[1]; // 주업무 메소드의 두번째 파라미터를 얻어오는 것이다.
		
	    HttpSession session = request.getSession();
	    if(session.getAttribute("loginuser") == null) {
	    	String message = "먼저 로그인 하세요~~ (AOP Before Advice 활용)";
	 		String loc = request.getContextPath()+"/member/login";
	 		
	 		request.setAttribute("message", message);
	 		request.setAttribute("loc", loc);
	 		
	 		// >>> 로그인 성공후 로그인 하기전 페이지로 돌아가는 작업 만들기 <<< //
	 		String currentURL = MyUtil.getCurrentURL(request);
	 	//	System.out.println("확인용 currentURL : " + currentURL);
	 		// 확인용 currentURL : /board/add
	 		// 확인용 currentURL : /board/add?name=superman&age=30
	 		
	 		session.setAttribute("goBackURL", currentURL); // 세션에 currentURL 정보를 저장시켜둔다.
	 		
	 		RequestDispatcher dispatcher = request.getRequestDispatcher("/WEB-INF/views/msg.jsp");
	 		try {
				dispatcher.forward(request, response);
			} catch (ServletException | IOException e) {
				e.printStackTrace();
			}
	    }
		
	}
	
	
	
	// After Advice(보조업무)          ==>  Pointcut(주업무)가 성공으로 끝나든 또는 실패로 끝나든 Pointcut(주업무)가 끝나면 실행되어지는 것  
	// AfterReturning Advice(보조업무) ==>  Pointcut(주업무)가 성공으로 끝나면 실행되어지는 것 
	// AfterThrowing Advice(보조업무)  ==>  Pointcut(주업무)가 실패로 끝나면 실행되어지는 것
		
	// ===== AfterReturning Advice(보조업무) 만들기 ====== // 
	/*
	    주업무(<예: 글쓰기, 제품구매 등등>)를 실행한 다음에  
	    회원의 포인트를 특정점수(예: 100점, 200점, 300점) 증가해 주는 것이 공통의 관심사(보조업무)라고 보자.
	    관심 클래스(Aspect 클래스)를 생성하여 포인트컷(주업무)과 어드바이스(보조업무)를 생성하여
	    동작하도록 만들겠다.
	*/
	// === Pointcut(주업무)을 설정해야 한다. === //
	//     Pointcut 이란 공통관심사<예: 로그인 유무검사>를 필요로 하는 메소드를 말한다.
	@Pointcut("execution(public * com.spring.app..*Controller.pointPlus_*(..))")
	public void pointPlus() {}
	
	@Autowired // Type 에 따라 알아서 Bean 을 주입해준다.
	private BoardService service;
	
	// ===== AfterReturning Advice(공통관심사, 보조업무)를 구현한다. ====== // 
	// 회원의 포인트를 특정점수(예: 100점, 200점, 300점)만큼 증가시키는 메소드 생성하기
	@SuppressWarnings("unchecked")
	@AfterReturning("pointPlus()")  // @AfterReturning 는 주업무 메소드(Pointcut)가 성공한 다음에 발생 
 //	@AfterThrowing("pointPlus()")   // @AfterThrowing  는 주업무 메소드(Pointcut)가 실패한 다음에 발생 
 //	@After("pointPlus()")           // @After          는 주업무 메소드(Pointcut)가 성공하든 실패하든 끝난 다음에 발생 
 //	@Transactional(value="transactionManager_mymvc_user", propagation=Propagation.REQUIRED, isolation=Isolation.READ_COMMITTED, rollbackFor= {Throwable.class})
	public void pointPlus(JoinPoint joinpoint) {
		// JoinPoint joinpoint 는 포인트컷 되어진 주업무의 메소드이다.
		
		Map<String, String> paraMap = (Map<String, String>) joinpoint.getArgs()[0]; // 주업무 메소드의 첫번째 파라미터를 얻어오는 것이다. 
		
		service.pointPlus(paraMap);
	}
	
	
	// =====  Around Advice(보조업무) 만들기 ====== // 
	/*
	    Before ----> 보조업무1
	           주업무 
	    After  ----> 보조업무2
	    
	         보조업무1 + 보조업무2 을 실행하도록 해주는 것이 Around Advice 이다. 
	*/
	// == Pointcut(주업무) 을 생성한다. ==
	//    Pointcut 이란 공통관심사를 필요로 하는 메소드를 말한다.
	// Pointcut 생성시 public 은 생략가능하다. 접근제한자를 생략하면 public 이 있는것으로 본다.
	// 왜냐하면 외부에서 특정메소드에 접근을 해야 하므로 접근제한자는 무조건 public 이어야 하기 때문이다.
	@Pointcut("execution(String com.spring.app.employees.controller.EmpController.empManager_*(..))")
	public void empManager() {}
		
	@Autowired // Type 에 따라 알아서 Bean 을 주입해준다.
	private EmpService empservice;
	
	// == Around Advice(공통관심사, 보조업무)를 구현한다.
	// - 직원관리와 관련된 주업무를 실행하는 데 있어서 권한이 있는지(로그인 되어진 사용자의 gradelevel 값이 10)를 알아보는것을 보조업무로 보겠다.  
	// - 인사관리 페이지에 접속한 이후에, 인사관리 페이지에 접속한 페이지URL, 사용자ID, 접속IP주소, 접속시간을 기록으로 DB에 tbl_empManger_accessTime 테이블에 insert 하도록 한다. 
	@Around("empManager()")
	public String checkAuthority(ProceedingJoinPoint joinPoint) {
		/* Around Advice 에서는 ProceedingJoinPoint joinPoint 가
                              포인트컷 되어진 주업무의 메소드이다. */
		
		String viewPage = null;
		
		// ========= 보조업무 1 시작 =========== //
		// - 직원관리와 관련된 주업무를 실행하는 데 있어서 권한이 있는지(로그인 되어진 사용자의 gradelevel 값이 10)를 알아보는것을 보조업무로 보겠다.   
		HttpServletRequest request = (HttpServletRequest) joinPoint.getArgs()[0]; // 주업무 메소드의 첫번째 파라미터를 얻어오는 것이다.
		HttpSession session = request.getSession();
		MemberDTO loginuser = (MemberDTO) session.getAttribute("loginuser");
		
		if(loginuser == null || loginuser.getGradelevel() < 10) {
			// 로그인 하지 않거나 로그인 되어진 사용자의 gradelevel 값이 10 미만 인 경우
			// 주업무를 실행하지 않고 "접근할 수 있는 권한이 없습니다." 라는 alert 메시지만 보이도록 하겠다.
			
			String message = "접근할 수 있는 권한이 없습니다. (AOP Arround Advice 활용)";
	 		String loc = null;
			if(loginuser == null) {
				loc = request.getContextPath()+"/member/login";
			}
			else {
				loc = "javascript:history.back()";
			}
	 		
	 		request.setAttribute("message", message);
	 		request.setAttribute("loc", loc);
	 		
	 		viewPage = "msg";
	    }
		
		else {
			// 로그인 되어진 사용자의 gradelevel 값이 10 이상인 경우 
			
			try {
				 viewPage = (String) joinPoint.proceed();
				// !!!!!! 중요 !!!!!!! 주업무 메소드(포인트컷) 가 실행되는 것이다. !!!!!
				
			  // System.out.println("~~~~ 확인용 viewPage => " + viewPage);
			  /* 
				 ~~~~ 확인용 viewPage => mycontent2/emp/employeeList
				 ~~~~ 확인용 viewPage => mycontent2/emp/chart		 
			  */
				 
			} catch (Throwable e) {
				e.printStackTrace();
			}
			// ========= 보조업무 1 끝 =========== // 
			
			finally {
			
			// ======= 보조업무 2 시작 =========
			// - 인사관리 페이지에 접속한 이후에, 인사관리 페이지에 접속한 페이지URL, 사용자ID, 접속IP주소, 접속시간을 기록으로 DB에 tbl_empManger_accessTime 테이블에 insert 하도록 한다. 
			
				Map<String, String> paraMap = new HashMap<>();
				
				paraMap.put("pageUrl", request.getContextPath() + MyUtil.getCurrentURL(request));
				paraMap.put("fk_userid", loginuser.getUserid());
				paraMap.put("clientIP", request.getRemoteAddr()); // request.getRemoteAddr() 이 WAS에 접속한 클라이언트 IP 주소이다. 
				
				Date now = new Date(); // 현재시각 
				SimpleDateFormat sdfrmt = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
				String accessTime = sdfrmt.format(now);
				
				paraMap.put("accessTime", accessTime);
				
			//	LocalDate.now();     // 현재년월일
			//	LocalTime.now();     // 현재시분초
			//	LocalDateTime.now(); // 현재년월일시분초
				
				// 인사관리 페이지에 접속한 이후에, 인사관리 페이지에 접속한 페이지URL, 사용자ID, 접속IP주소, 접속시간을 기록으로 DB에 tbl_empManger_accessTime 테이블에 insert 하도록 한다. 
				empservice.insert_accessTime(paraMap);
			}
			// ======= 보조업무 2 끝 =========
			
		}
		
		return viewPage;
	}
	
	
	
	
}
