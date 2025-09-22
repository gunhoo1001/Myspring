<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%
    String ctxPath = request.getContextPath();
    //     /myspring
%>

<jsp:include page="../../../header/header1.jsp" />

<div class="container text-center">
		<div>${requestScope.message}</div>
		
		<div class="mt-3">    
		    <a href="<%= ctxPath%>/index" class="btn btn-secondary">메인페이지로 이동</a>          
		</div>  
        
</div>

<jsp:include page="../../../footer/footer1.jsp" />
