<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<jsp:include page="../../../header/header1.jsp" />

<div class="container-fluid">
	<div class="h2 text-center text-success">관리자 전용 페이지</div>
	
	<table class="table" style="width: 100%; margin: 0 auto;">
	  <thead>
	    <tr>
	      <th>아이디</th>
	      <th>회원명</th>
	      <th>이메일</th>
	      <th>휴대폰</th>
	      <th>집주소</th>
	      <th>가입일자</th>
	      <th>마지막로그인</th>
	      <th>권한</th>
	    </tr>
	  </thead>
	  
	  <tbody>
	    <c:forEach var="dto" items="${requestScope.memberDtoList}" varStatus="status" >
	       <tr>
	         <td>${dto.memberid}</td>
	         <td>${dto.name}</td>
	         <td>${dto.email}</td>
	         <td>${dto.mobile}</td>
	         <td>${dto.address}</td>
	         <td>${dto.registerday}</td>
	         <td>${dto.last_login_date}</td>
	         <td>${String.join(", ", dto.authorities)}</td>
	       </tr>
	    </c:forEach>
	  </tbody>
	</table>
	
</div>

<jsp:include page="../../../footer/footer1.jsp" />
