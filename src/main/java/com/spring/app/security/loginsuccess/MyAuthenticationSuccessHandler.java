package com.spring.app.security.loginsuccess;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

import com.spring.app.security.domain.SecurityMemberDTO;
import com.spring.app.security.domain.Session_SecurityMemberDTO;
import com.spring.app.security.service.SecurityMemberService;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.Getter;
import lombok.Setter;


/* ===== (#스프링시큐리티13) ===== */
// 로그인 성공후 세션 및 쿠키등의 부가적인 처리를 할 수 있도록 해주는 클래스를 작성한다.

/* 로그인 전 정보를 Cache 하도록 해야한다. 
   ==> 로그인 되지 않은 상태에서 로그인 상태에서만 사용할 수 있는 페이지로 이동할 경우 에는
       로그인 인증 페이지로 이동하고, 로그인이 성공 되어진 후에는 로그인 하기 전의 페이지로 이동하도록 한다.
*/
// @RequiredArgsConstructor 
@Getter
@Setter 
public class MyAuthenticationSuccessHandler extends SavedRequestAwareAuthenticationSuccessHandler {
		
  /*	
    private final SecurityMemberService memberService;
   
	@Autowired
	public MyAuthenticationSuccessHandler(SecurityMemberService memberService) {
		this.memberService = memberService;
	}
	
	==> final 필드가 있으면 모든 생성자에서 모든 필드에 대해 반드시 초기화를 해주어야만 한다.
	아래에 생성자에서
	public MyAuthenticationSuccessHandler(SecurityMemberService memberService) { 
	    this.memberService = memberService;
	}
	
	public MyAuthenticationSuccessHandler(String defaultTargetUrl, SecurityMemberService memberService) {
        super.setDefaultTargetUrl(defaultTargetUrl); 
        this.memberService = memberService;
    }
    해야 한다.
    
    이렇게 위와 같이 않으려면 아래와 같이 필드주입을 해주면 된다.
  */	
	
	@Autowired  // 필드주입
	private SecurityMemberService memberService;
	
	/*
	   Spring Security 는 로그인이 성공한 뒤에 부가적인 작업을 해야하는 경우
	   부가적인 작업에 대해 기술할 내용은 onAuthenticationSuccess() 메소드를 재정의 하여 기술하면 되도록 되어있다.
	   onAuthenticationSuccess() 메소드는 3가지 파라미터를 가지는데
	     
	     그 첫번째 파라미터인 HttpServletRequest request 는 
	         웹으로 부터 넘어온 Request 값을 가져올 수 있고(request.getParameter() 메소드), 
	     
	     두번째 파라미터인 HttpServletResponse response 는 
	         출력을 기술할 수 있으며(response.getWriter().println() 메소드),
	     
	     세번째 파라미터인 Authentication authentication 는 인증을 성공했기 때문에 
	         로그인한 회원의 회원정보(authentication.getPrincipal() 메소드)를 가져올수 있다. 
	     
	     지금 예를 든 것은 일부 예를 든것이고, 
	     HttpServletRequest 객체, HttpServletResponse 객체, Authentication 객체를 이용해서 가져올 수 있는 정보를 이용해 할 수 있는 일은  
	     모두다 할수 있다고 보면 된다. 
	     예를 들어 회원별로 방문수 증가 작업을 해야 한다면 Authentication 객체를 이용해서 
	     로그인 되어진 회원아이디를 가져온뒤 이것을 이용해서 DB에서 작업하면 되는 것이다.      
	 
	     >>>>>> 우리는 로그인 할때 로그인 성공후 이동할 URL을 지정하여 해당 URL로 이동하는 기능을 넣도록 하겠다. 
	            이 기능을 하는데 있어서 몇가지 우선순위를 잡을 것이다. 
	            다음이 그 우선순위이다.
	    1. 지정된 Request Parameter(loginRedirect)에 로그인 작업을 마친 뒤 redirect 할 URL을 지정했다면 이 URL로 redirect 하도록 한다. 
	    2. 만약 지정된 Request Parameter에 지정된 URL이 없다면 세션에 저장된 URL로 redirect 하도록 한다.  
	    3. 그러나 만약 세션에 저장된 URL도 없다면 Request의 REFERER 헤더 값을 읽어서 로그인 페이지를 방문하기 전 페이지의 URL을 읽어서 거기로 이동하도록 한다. 
	       (REFERER 기능을 사용하도록 만든다.)
	    4. 위의 3가지 경우 모두 만족하는것이 없다면 MyAuthenticationSuccessHandler 클래스에 있는 defaultUrl 속성에 지정된 URL로 이동하도록 한다. 
	    
        이런 우선 순위를 생각해두고 이 기능을 구현해보도록 한다.
	 */
	
	private boolean useReferer;
	private String defaultUrl;
	
    public MyAuthenticationSuccessHandler() { }
	
	public MyAuthenticationSuccessHandler(String defaultTargetUrl) {
        super.setDefaultTargetUrl(defaultTargetUrl); 
    }
	/* 
	   위의 생성자 MyAuthenticationSuccessHandler(String defaultTargetUrl) 은 
	   com.spring.app.security.config.SecurityConfig 클래스에서 정의해둔 빈생성시 필요한 생성자를 만든 것임.
	  
	   @Bean
	   @Qualifier("myAuthenticationSuccessHandler")
	   public MyAuthenticationSuccessHandler myAuthenticationSuccessHandler(String defaultTargetUrl) {
	
	       return new MyAuthenticationSuccessHandler(defaultTargetUrl);
	   } 
	*/
	
	
	@SuppressWarnings("unused")
	@Override
	public void onAuthenticationSuccess(HttpServletRequest request
			                          , HttpServletResponse response
			                          , Authentication authentication) throws IOException, ServletException {
		
		    // Authentication authentication 은 SecurityContext 에 저장된 인증된 사용자 객체이다.
		    
		    String memberid = authentication.getName(); 
		    // 로그인한 아이디가 나온다.
		    
			System.out.println("~~~~ 1.확인용 memberid => " + memberid); 
			// ~~~~ 확인용 memberid => normaluser1
			
			System.out.println("~~~~~~ 2.확인용 memberService => " + memberService);
		    // ~~~~~~ 확인용 memberService => com.spring.app.security.service.SecurityMemberService_imple@169a24e4
			
			
		 // >>> 로그인한 사용자 정보에서 로그인한 날짜를 현재일자로 업데이트 하도록 함. 
		 	memberService.update_last_login(memberid);
		    
		 // >>> 로그인한 사용자 정보(아이디와 성명)를 세션에 저장하도록 함.
		 	SecurityMemberDTO meberDto = memberService.findByUsername(memberid);
		 	
		 	Session_SecurityMemberDTO session_MemberDTO = new Session_SecurityMemberDTO();
			session_MemberDTO.setMemberid(meberDto.getMemberid());
			session_MemberDTO.setName(meberDto.getName());
		
			HttpSession session = request.getSession();
			session.setAttribute("sesMemberinfo", session_MemberDTO);
			
			// >>> 로그인이 성공되어진 후 화면에 보여질 페이지를 지정하도록 한다.		
			if (session != null) {
				
				String redirectUrl = (String)session.getAttribute("prevURLPage");
			 /* 
			    (String)session.getAttribute("prevURLPage"); 이 가능한 이유는 
			    com.spring.app.security.controller.SecurityMemberController 에서  
			    로그인을 하기위한 폼태그 URL 처리를 해주는 
			    @GetMapping(value="member/login") 메소드 속에
			 	HttpSession session = request.getSession();
				session.setAttribute("prevURLPage", referer);
				라고 기술해 두었음.
			 */	 
	            System.out.println("~~~~~~~ 3.확인용 redirectUrl => " + redirectUrl);
	            // ~~~~ 확인용 redirectUrl => http://localhost:9090/myspring/index
				// ~~~~ 확인용 redirectUrl => http://localhost:9090/myspring/board/list 
	            
	            if (redirectUrl != null) {
	                session.removeAttribute("prevURLPage");
	                super.getRedirectStrategy().sendRedirect(request, response, redirectUrl);
	             // 인증(로그인)이 성공한 후, 클라이언트를 특정 URL로 리다이렉트(여기서는 redirectUrl 로 리다이렉트)할 때 사용한다.
	             // 로그인 하기 이전페이지로 이동한다.
	            } 
	            else {
	                super.onAuthenticationSuccess(request, response, authentication);
	             // super.onAuthenticationSuccess(request, response, authentication); 메소드로 인해서 
	             // Spring Security 가 제공하는 디폴트 타겟 URL로 이동한다.
	             // 디폴트 타겟 URL은 com.spring.app.security.config.SecurityConfig 클래스에서 
	             // formLogin() 작성시 successHandler(myAuthenticationSuccessHandler("/index")) 라고 설정을 해두었기에 
	             // 인증(로그인)이 성공한 후, 시작 페이지인 index 로 이동을 하게 된다.    
	                
	            }
	            
	        } 
			
			else {
				 super.onAuthenticationSuccess(request, response, authentication);
				// super.onAuthenticationSuccess(request, response, authentication); 메소드로 인해서 
	            // Spring Security 가 제공하는 디폴트 타겟 URL로 이동한다.
	            // 디폴트 타겟 URL은 com.spring.app.security.config.SecurityConfig 클래스에서 
	            // formLogin() 작성시 successHandler(myAuthenticationSuccessHandler("/index")) 라고 설정을 해두었기에 
	            // 인증(로그인)이 성공한 후, 시작 페이지인 index 로 이동을 하게 된다.
	        }
			
	}// end of onAuthenticationSuccess()-------------------------------------
	
}
