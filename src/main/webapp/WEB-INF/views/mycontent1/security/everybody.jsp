<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>

<jsp:include page="../../header/header1.jsp" />

<div class="container">
	<div class="h2 text-center mb-5">누구나 접근 가능한 페이지</div>
	
	<sec:authorize access="isAnonymous()">
	   <div class="h3 mb-4 text-center bg-primary text-white">
	       비로그인 경우에만 보여지는 것입니다.
	   </div>
	</sec:authorize>
	
	<sec:authorize access="isAuthenticated()">
	   <div class="h3 mb-4 text-center bg-success text-white">
	       인증받아 로그인 되어진 경우에만 보여지는 것입니다.
	   </div>
	</sec:authorize>
	
	<sec:authorize access="permitAll">
	   <div class="h3 mb-4 text-center bg-info text-white">
	       비로그인 및 인증받아 로그인 되어진 경우 모두다 보여지는 것입니다.
	   </div>
	</sec:authorize>
	
	<sec:authorize access="hasAnyRole('ROLE_ADMIN','ROLE_USER_SPECIAL')">
	   <div class="h3 mb-4 text-center bg-warning text-white">
	       권한이 ROLE_USER_SPECIAL 또는 ROLE_ADMIN 사용자에게만 보여지는 것입니다.
	   </div>
	</sec:authorize>
	
	<sec:authorize access="hasAnyRole('ROLE_ADMIN')">
	   <div class="h3 mb-4 text-center bg-danger text-white">
	       권한이 ROLE_ADMIN 사용자에게만 보여지는 것입니다.
	   </div>
	</sec:authorize>
	
</div>

<jsp:include page="../../footer/footer1.jsp" />
