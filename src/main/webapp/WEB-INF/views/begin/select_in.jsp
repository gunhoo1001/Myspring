<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>    
    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>SQL 구문의 WHERE 절에 in( ) 을 사용하는 예제</title>

<style type="text/css">
    table, th, td {
    	border: solid 1px gray;
    	border-collapse: collapse;
    }
</style>

</head>
<body>

	<h3>SQL 구문의 WHERE 절에 in(List) 을 사용하는 예제</h3>
	<table>
		<tr>
			<th>학생번호</th>
			<th>성명</th>
			<th>이메일</th>
		</tr>
		
		<c:forEach var="haksaengDto" items="${requestScope.haksaengDtoList}">
		   <tr>
		      <td>${haksaengDto.hakbun}</td>
		      <td>${haksaengDto.name}</td>
		      <td>${haksaengDto.email}</td>
		   </tr> 
		</c:forEach>
		
	</table>
	
	<br><br>
	
	<h3>SQL 구문의 WHERE 절에 in(배열) 을 사용하는 예제</h3>
	<table>
		<tr>
			<th>학생번호</th>
			<th>성명</th>
			<th>이메일</th>
		</tr>
		
		<c:forEach var="haksaengDto" items="${requestScope.haksaengDtoList2}">
		   <tr>
		      <td>${haksaengDto.hakbun}</td>
		      <td>${haksaengDto.name}</td>
		      <td>${haksaengDto.email}</td>
		   </tr> 
		</c:forEach>
		
	</table>
	
		
</body>
</html>


