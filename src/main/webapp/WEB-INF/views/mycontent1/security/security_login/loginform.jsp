<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%-- ===== (#스프링시큐리티10) ===== --%>

<%
	String ctxPath = request.getContextPath();
    //     /myspring
%>

<jsp:include page="../../../header/header1.jsp" />

<script type="text/javascript">

  $(document).ready(function(){
	  
	  $("button#btnLOGIN").click(function(){
		  func_Login();
	  });
	  
	  
	  $("input#passwd").keydown(function(event){
		  
		  if(event.keyCode == 13) { // 엔터를 했을 경우
			  func_Login();
		  }
	  });
	  
  });// end of $(document).ready(function(){})------------------------------
  
  
  // Function Declaration
  
  function func_Login() {
	  
	  const memberid = $("input#memberid").val(); 
	  const passwd = $("input#passwd").val(); 
	
	  if(memberid.trim()=="") {
	 	 alert("아이디를 입력하세요!!");
		 $("input#memberid").val(""); 
		 $("input#memberid").focus();
		 return; // 종료 
	  }
	
	  if(passwd.trim()=="") {
		 alert("비밀번호를 입력하세요!!");
		 $("input#passwd").val(""); 
		 $("input#passwd").focus();
		 return; // 종료 
	  }
	  
	  const frm = document.loginFrm;
	  
	  frm.action = "<%= ctxPath%>/security/member/loginEnd";  
	  /* 
	     Spring Security 를 사용한 로그인 처리를 하는 것이므로 
	     Controller 인 com.spring.app.security.controller.SecurityMemberController 파일에는 
	     URL "member/loginEnd" 을 넣지 않고,
	     /myspring/src/main/java/com/spring/app/security/config/SecurityConfig.java 파일에서 
	     loginProcessingUrl("/security/member/loginEnd") 을 처리해주는 것이다.!!!!
	  */
	  frm.method = "POST";
	  frm.submit();
	  
  }// end of function func_Login()------------------------
  
</script>

<div class="container">
	<div class="row" style="display: flex; border: solid 0px red;">
		<div class="col-md-8 col-md-offset-2" style="margin: auto; border: solid 0px blue;">
			<h2 class="text-muted">Spring Security(스프링 보안) 로그인</h2>
			<hr style="border: solid 1px orange">
			
			<div class="col-md-12 text-danger">${requestScope.msg}</div>
			
			<form name="loginFrm" class="mt-5">
				<div class="form-row">    
				    <div class="form-group col-md-6">
						<label class="text-muted font-weight-bold" for="memberid">아이디</label>
						<input type="text" class="form-control" name="memberid" id="memberid" value=""/> <%-- 부트스트랩에서 input 태그에는 항상 class form-control 이 사용되어져야 한다. --%>
		            </div>
		
					<div class="form-group col-md-6">
						<label class="text-muted font-weight-bold text-muted" for="passwd">비밀번호</label>
						<input type="password" class="form-control" name="passwd" id="passwd" value="" /> 
					</div>
				</div>
			</form>
		</div>
		
		<div class="col-md-8 col-md-offset-2" style="margin: auto; display: flex; border: solid 0px blue;">
			<div style="margin: auto; border: solid 0px blue;">
				<button style="width: 150px; height: 40px;" class="btn btn-primary" type="button" id="btnLOGIN">확인</button>
			</div>
		</div>
	</div>
</div>  

<jsp:include page="../../../footer/footer1.jsp" />
    