package com.spring.app.security.controller;

import java.util.List;

import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.spring.app.security.domain.SecurityMemberDTO;
import com.spring.app.security.service.SecurityMemberService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;


/* ===== (#스프링시큐리티06) ===== */
@Controller
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다. 
@RequestMapping(value="/security/")
public class SecurityMemberController {
 
	private final SecurityMemberService memberService;
	private final PasswordEncoder passwordEncoder; // com.spring.app.security.config.SecurityConfig 클래스에서 빈으로 생성두었다.
	
	// 회원가입 form 페이지
	@GetMapping("member/memberRegister")
	public String memberRegister(){
		
		return "mycontent1/security/member/memberRegisterForm";
	}
	
	
	// 아이디 중복검사
	@PostMapping("member/member_id_check")
	@ResponseBody
	public String member_id_check(HttpServletRequest request){
		
		String memberid = request.getParameter("memberid");
				
		int n = memberService.member_id_check(memberid);
		
		boolean isExists = false;
		if(n==1) {
			isExists = true;
		}
		
		JSONObject jsonObj = new JSONObject(); // {}
		// import org.springframework.boot.configurationprocessor.json.JSONObject 이 아니라
		// org.json.JSONObject 으로 import 해야만 배포가 가능해진다.
		
		try {
			jsonObj.put("isExists", isExists);	// {"isExists":false}  {"isExists":true}
		} catch (JSONException e) {
			// org.springframework.boot.configurationprocessor.json.JSONException 이 아니라
			// org.json.JSONException 으로 import 해야만 배포가 가능해진다.
			e.printStackTrace();
		}  
		
		return jsonObj.toString(); // "{"isExists":false}"  "{"isExists":true}"
	}
	
	
	// email 중복검사
	@PostMapping("member/emailDuplicateCheck")
	@ResponseBody
	public String emailDuplicateCheck(HttpServletRequest request){
		
		String email = request.getParameter("email");
				
		int n = memberService.emailDuplicateCheck(email);
		
		boolean isExists = false;
		if(n==1) {
			isExists = true;
		}
		
		JSONObject jsonObj = new JSONObject(); // {}
		try {
			jsonObj.put("isExists", isExists); // {"isExists":false}  {"isExists":true}
		} catch (JSONException e) {
			e.printStackTrace();
		}  
		
		return jsonObj.toString(); // "{"isExists":false}"  "{"isExists":true}"
	}
	
	
	// 약관 iframe
	@GetMapping("member/agree")
	public String memberAgree(){
		
		return "mycontent1/security/member/memberAgree"; 
	}
	
	
	// 회원가입 DB에 insert 하기 
	@PostMapping("member/memberRegisterEnd")
	public String memberRegisterEnd(SecurityMemberDTO membervo, HttpServletRequest request){
		
		// >>>> 사용자 패스워드 암호화 하기
		/*
		    비밀번호 암호화를 위해 BCryptPasswordEncodr의 해시 함수를 이용하여 비밀번호를 암호화하여 DB에 저장하도록 한다.
		    이를 위해 BCryptPasswordEncoder 를 빈으로 등록하여 사용한다.
		    passwordEncoder.encode(암호화할 비밀번호) 를 사용하면 암호화 된 값이 나오고,
	        비교할 때는 if문을 사용하여 passwordEncoder.matches(입력받은 비밀번호, 암호화된 비밀번호)로 비교해주면 된다!
		 */
	 //	String hashedUserPwd = passwordEncoder.encode(membervo.getPassword());
		String hashedUserPwd = passwordEncoder.encode(membervo.getPasswd());
	 // System.out.println(">>>> 암호화 hashedUserPwd : " + hashedUserPwd);
		// >>>> 암호화 hashedUserPwd : $2a$10$R2rV0/IedVXZ65J7ZGv2KODnFhlHqeTh5i.2LADueIDIo6tGyCdve  동일한 qwer1234$ 이지만 암호화시 salt(암호화키)가 내부적으로 추가되기 때문에 암호화가 된 값은 매번 바뀐다. 암호화가 강력하다.
		// >>>> 암호화 hashedUserPwd : $2a$10$C9ZujzlAdaxIzYVqGu5GaOZSruM3dR2VUqx13MhHHGWfkHEACmQIy  동일한 qwer1234$ 이지만 암호화시 salt(암호화키)가 내부적으로 추가되기 때문에 암호화가 된 값은 매번 바뀐다. 암호화가 강력하다. 
		
	 //	membervo.setPassword(hashedUserPwd);
		membervo.setPasswd(hashedUserPwd);

		try {
			  memberService.insert_member(membervo);
			  
		//	  request.setAttribute("success", "1");
			  
			  StringBuilder sb = new StringBuilder();
			  sb.append("<span style='font-weight: bold;'>"+ membervo.getName() + "</span>님의 회원 가입이 정상적으로 처리되었습니다.<br/>");
			  sb.append("메인메뉴에서 \"스프링보안 > 로그인\" 을 클릭하여 로그인 하시기 바랍니다.<br/>");
			  
			  request.setAttribute("message", sb.toString());
			  
		} catch(Exception e) {
		//	  request.setAttribute("success", "0");
			
			  request.setAttribute("message", "장애가 발생되어 회원가입이 실패했습니다.");
			  e.printStackTrace();
		}
		
		return "mycontent1/security/member/complete"; 
	}
	
	
	// 로그인 인증 form 페이지 보여주기
	@GetMapping(value="member/login")
	public String login(HttpServletRequest request){
		
		// !!!!!!!!! //
		// login 인증 페이지(http://localhost:9090/myspring/security/member/login)로 접속하기 이전의 URL 주소를 알아내어 세션에 저장한다.  
		
		String referer = request.getHeader("referer"); 
		// request.getHeader("referer"); 를 사용하여 
		// http://localhost:9090/myspring/security/member/login 로 접속하기 이전의 URL 주소를 알아내어 세션에 저장한다.  
		
	//	System.out.println("~~~ 확인용 referer => " + referer);
		// ~~~ 확인용 referer => http://localhost:9090/myspring/index
		// ~~~ 확인용 referer => http://localhost:9090/myspring/security/member/login
		// ~~~ 확인용 referer => http://localhost:9090/myspring/security/member/login?loginFail=true
		// ~~~ 확인용 referer => http://localhost:9090/myspring/board/list 
		
		if(referer == null || 
		   referer.endsWith("/security/member/login") || 
		   referer.endsWith("/security/member/login?loginFail=true")) {
			referer = "http://localhost:9090/myspring/index";
		}
		
		HttpSession session = request.getSession();
		session.setAttribute("prevURLPage", referer);
		
	    // login 실패여부 체크하기
		String loginFail = request.getParameter("loginFail");
		
		String msg = "";
		
		if("true".equals(loginFail)) {
			msg = "로그인 실패!! 아이디 또는 암호를 잘못 입력하셨습니다.";
		}
		
		request.setAttribute("msg", msg);
		
		return "mycontent1/security/security_login/loginform";
		
	}
	
	
	// 인증 실패시 URL  /* ===== (#스프링시큐리티14) ===== */
	@GetMapping(value="noAuthenticated")
	public String noAuthenticated(){
		
		return "mycontent1/security/noAuthenticated";
	}
	
	
	// 권한 실패시 URL  /* ===== (#스프링시큐리티15) ===== */
	@GetMapping(value="noAuthorized")
	public String noAuthorized(){
		
		return "mycontent1/security/noAuthorized";
	}
	
	
	// 누구나 접근 가능한 URL
	@GetMapping(value="everybody")
	public String everybody(){
		
		return "mycontent1/security/everybody";
	}
	
	
	// 회원 권한이 있는 URL
	@GetMapping(value="member/memberOnly")
	public String memberOnly(){
		
		return "mycontent1/security/member/memberOnly";
	}
	
	
	// 특별회원 권한이 있는 URL
	@GetMapping(value="member/special/special_memberOnly")
	public String special_memberOnly(){
		
		return "mycontent1/security/member/special_memberOnly";
	}
	
	
	// 관리자 권한을 가진 사용자만 접근 가능한 URL
	@GetMapping(value="admin/adminOnly")
	public String adminOnly(Model model){
		
		List<SecurityMemberDTO> memberDtoList = memberService.getAllMember();
		
		model.addAttribute("memberDtoList", memberDtoList);
		
		return "mycontent1/security/admin/adminOnly";
	}
	
}
