<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.net.InetAddress" %>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%-- ===== (#스프링시큐리티16) ===== --%>
<!-- Spring security taglib을 사용 -->
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>


<%-- ===== header 페이지 만들기 ===== --%>
<%
	String ctxPath = request.getContextPath();
    //     /myspring
%>    

<%
    // === (#웹채팅관련2) ===
    // === 서버 IP 주소 알아오기(사용중인 IP주소가 유동IP 이라면 IP주소를 알아와야 한다.) === 
    
    InetAddress inet = InetAddress.getLocalHost();
    String serverIP = inet.getHostAddress();
   
 // System.out.println("serverIP : " + serverIP);
 // serverIP : 192.168.10.210
 
 // String serverIP = "192.168.10.210";
 // String serverIP = "15.164.219.244"; 
    // 자신의 EC2 퍼블릭 IPv4 주소임. // 아마존(AWS)에 배포를 하기 위한 것임. 
    // 만약에 사용중인 IP주소가 고정IP 이라면 IP주소를 직접입력해주면 된다. 

    // === 서버 포트번호 알아오기 === //
    int portnumber = request.getServerPort();
 // System.out.println("portnumber : " + portnumber);
 // portnumber : 9090
 
    String serverName = "http://"+serverIP+":"+portnumber;
 // System.out.println("serverName : " + serverName);
 // serverName : http://192.168.10.210:9090 
    
%>

    <%-- 상단 네비게이션 시작 --%>
	<nav class="navbar navbar-expand-lg navbar-light bg-light fixed-top mx-4 py-3">
		<!-- Brand/logo --> 
		<a class="navbar-brand" href="<%=ctxPath%>/index" style="margin-right: 5%;"><img src="<%=ctxPath%>/images/sist_logo.png" /></a>
		
		<!-- 아코디언 같은 Navigation Bar 만들기 -->
	    <button class="navbar-toggler" type="button" data-toggle="collapse" data-target="#collapsibleNavbar">
	      <span class="navbar-toggler-icon"></span>
	    </button>
		
		<div class="collapse navbar-collapse" id="collapsibleNavbar">
		  <ul class="navbar-nav h6"> <%-- .h6 는 글자크기임 --%>  
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">Home</a> 
		                                     <%-- .text-info 는 글자색으로 청록색임 --%>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/index">Home</a>
		           <a class="dropdown-item" href="<%=serverName%><%=ctxPath%>/chatting/multichat">웹채팅</a>
		        </div>
		     </li>
		     
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">게시판</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/board/list">목록보기</a>
		    <%-- <c:if test="${not empty sessionScope.loginuser}"> --%>
		           <a class="dropdown-item" href="<%=ctxPath%>/board/add">글쓰기</a>
		    <%-- </c:if>  --%>
		        </div>
		     </li>
		     
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">로그인</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <c:if test="${empty sessionScope.loginuser}">
			           <a class="dropdown-item" href="#">회원가입</a>
			           <a class="dropdown-item" href="<%=ctxPath%>/member/login">로그인</a>
		           </c:if>
		           				
				   <c:if test="${not empty sessionScope.loginuser}">
					   <a class="dropdown-item" href="#">나의정보</a>
					   <a class="dropdown-item" href="<%=ctxPath%>/member/logout">로그아웃</a>
				   </c:if>
		        </div>
		     </li>
		     
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">인사관리</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/emp/employeeList">직원목록</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/emp/chart">통계차트</a>
		        </div>
		     </li>
		     
  <%-- <c:if test="${sessionScope.loginuser.gradelevel == 10 }">  --%> 
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">메일보내기(다중파일첨부)</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/email/emailWrite">email작성</a>
		        </div>
		     </li>
  <%-- </c:if>  --%> 
	 	    
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">일정관리</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/schedule/scheduleManagement">일정관리</a>
		        </div>
		     </li>
		     
		     <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">공공데이터</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/opendata/korea_tour_api">한국관광공사사진</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/opendata/seoul_bicycle_rental">서울따릉이지도</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/opendata/seoul_bicycle_rental_insert">오라클입력및조회</a>
		        </div>
		    </li>
		    
		    <!-- ==== 인터셉터 알아보기 ====  -->
		    <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">인터셉터알아보기</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           <a class="dropdown-item" href="<%=ctxPath%>/interceptor/anyone/anyone_a">누구나접근_A</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/interceptor/anyone/anyone_b">누구나접근_B</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/interceptor/member_only/member_a">회원누구나접근_A</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/interceptor/member_only/member_b">회원누구나접근_B</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/interceptor/special_member/special_member_a">특정회원만접근_A</a>
		           <a class="dropdown-item" href="<%=ctxPath%>/interceptor/special_member/special_member_b">특정회원만접근_B</a>
		        </div>
		    </li>
		    
		    <%-- ===== (#스프링시큐리티05) ===== --%>
            <%-- ===== (#스프링시큐리티17) ===== --%>
		    <li class="nav-item dropdown">
		        <a class="nav-link dropdown-toggle text-info" href="#" id="navbarDropdown" data-toggle="dropdown">스프링 보안</a>  
		        <div class="dropdown-menu" aria-labelledby="navbarDropdown">
		           
			        <sec:authorize access="isAnonymous()">
						<a class="dropdown-item" href="<%=ctxPath%>/security/member/memberRegister">회원가입</a>
						<a class="dropdown-item" href="<%=ctxPath%>/security/member/login">로그인</a>
					</sec:authorize>
				
					<sec:authorize access="isAuthenticated()">
						<a class="dropdown-item" href="<%=ctxPath%>/security/member/logout">로그아웃</a>
					</sec:authorize>
		           
		            <sec:authorize access="permitAll">	
					    <a class="dropdown-item" href="<%=ctxPath%>/security/everybody">누구나</a>
				    </sec:authorize>
				   
				    <sec:authorize access="hasAnyRole('ROLE_ADMIN','ROLE_USER_SPECIAL','ROLE_USER')"> <%-- 역할(권한)이 'ROLE_ADMIN','ROLE_USER_SPECIAL','ROLE_USER' 중에 하나라도 있는 회원은 아래의 메뉴가 보여지도록 한다. --%> 
					    <a class="dropdown-item" href="<%=ctxPath%>/security/member/memberOnly">회원정보보기</a>
				    </sec:authorize>
				   
				    <sec:authorize access="hasAnyRole('ROLE_ADMIN','ROLE_USER_SPECIAL','ROLE_USER')"> <%-- 역할(권한)이 'ROLE_ADMIN','ROLE_USER_SPECIAL','ROLE_USER' 중에 하나라도 있는 회원은 아래의 메뉴가 보여지도록 한다. --%> 
					    <a class="dropdown-item" href="<%=ctxPath%>/security/member/special/special_memberOnly">특별회원전용</a> 
				    </sec:authorize>
				   
				    <sec:authorize access="hasRole('ROLE_ADMIN')">  
					    <a class="dropdown-item" href="<%=ctxPath%>/security/admin/adminOnly">관리자전용</a>
				    </sec:authorize>
		        </div>
		    </li>
		    
     	 </ul>
       </div>
		
	  <%-- === 로그인이 성공되어지면 로그인되어진 사용자의 이메일 주소를 출력하기 === --%>
	   <c:if test="${not empty sessionScope.loginuser}">
		  <div style="float: right; font-size: 9pt;">
			 <span style="color: navy; font-weight: bold;">${sessionScope.loginuser.email}</span> 님<br>로그인중.. 
		  </div>
	   </c:if>
	   
	  <%-- ===== (#스프링시큐리티18) ===== --%>
	  <c:if test="${not empty sessionScope.sesMemberinfo}">
		<%-- 
		  <div style="float: right; font-size: 9pt;">
		     <span style="color: navy; font-weight: bold;">${sessionScope.sesMemberinfo.memberid}</span> 님<br>로그인중.. 
		  </div>
		--%>
		 <%-- === 또는 === --%>
		  <div style="float: right; font-size: 9pt;">
		     <span style="color: red; font-weight: bold;"><sec:authentication property="principal.username"/></span> 님<br>로그인중..
		     <%-- principal 은 Spring Security 에서 인증받은(즉, 로그인되어진) 사용자인 UserDetails 구현한 CustomUserDetails 클래스 객체이다. --%> 
		  </div>
	  </c:if>
	  
	</nav>
	<%-- 상단 네비게이션 끝 --%>
	

	<p class="h5" style="margin: auto">
		<marquee> [공지사항] 쌍용교육센터 7강의실 수강생 여러분들의 수료후 프로그래머 입사를 진심으로 기원합니다.</marquee>
	</p>			       
    