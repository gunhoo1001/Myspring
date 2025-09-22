<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<%-- Spring security taglib을 사용 --%>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>     

<jsp:include page="../../../header/header1.jsp" />

<div class="container">
	<div class="h2 text-center text-info mb-4">회원정보 페이지</div>
	
	<table class="table" style="width: 50%; margin: 0 auto;">
	     <tr>
	        <th>아이디</th>
	        <td><sec:authentication property="principal.username"/></td>
	        <%-- principal 은 Spring Security 에서 인증받은(즉, 로그인되어진) 사용자인 UserDetails 구현한 CustomUserDetails 클래스 객체이다. --%> 
	     </tr>
	        
	     <tr>
	        <th>회원명</th>
	        <td><sec:authentication property="principal.name"/></td>
	     </tr>   
	     
	     <tr>
	        <th>권한</th>
	        <td><sec:authentication property="principal.authorities"/></td>
	     </tr>
	        
	     <tr>
	        <th>이메일</th>
	        <td><sec:authentication property="principal.email"/></td>
	     </tr> 
	     
	     <tr>
	        <th>휴대폰</th>
	        <td><sec:authentication property="principal.mobile"/></td>
	     </tr> 
	     
	     <tr>
	        <th>집주소</th>
	        <td><sec:authentication property="principal.address"/></td>
	     </tr> 
	     
	     <tr>
	        <th>가입일자</th>
	        <td><sec:authentication property="principal.registerday"/></td>
	     </tr>
	     
	     <tr>
	        <th>마지막로그인</th>
	        <td><sec:authentication property="principal.lastLoginDate"/></td>
	     </tr>
	     
	</table>
	
</div>

<jsp:include page="../../../footer/footer1.jsp" />
    