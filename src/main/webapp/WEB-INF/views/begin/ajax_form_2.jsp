<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
    
<%
	String ctxPath = request.getContextPath();
    //     /begin
%>    
    
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Ajax 연습</title>

<style type="text/css">
	table, th, td {
		border: solid 1px gray;
		border-collapse: collapse;
	}
</style>

<script type="text/javascript" src="<%= ctxPath%>/resources/js/jquery-3.7.1.min.js"></script>
<script type="text/javascript">
	$(function(){
		
		func_ajax_select();
		func_ajax_select_one();
		
		$("button#btnOK").click(function(){
						
			const no_val = $("input:text[name='no']").val();
			const name_val = $("input:text[name='name']").val();
			
			const reg_exp = /^[0-9]+$/;
			if( !reg_exp.test(no_val) ) {
				alert("숫자로만 입력하세요");
				return;
			}
			
			if(name_val.trim().length == 0) {
				alert("성명을 입력하세요");
				return;
			}
			
			const param = {"no" : no_val
				          ,"name" : name_val};
			
			$.ajax({
		   <%--	url:"<%= ctxPath%>/test/ajax_insert_2.action",  --%>
				url:"<%= ctxPath%>/test/ajax_insert_2_2.action",
				type:"post",
				
		   <%--	data:param,   --%>           /* url 이  ajax_insert_2.action 일때 사용함 */
				data:JSON.stringify(param),  /* url 이  ajax_insert_2_2.action 일때 사용함 */
				// data 는 JSON.stringify(param)으로 했으므로 JSON 모양을 띄는 문자열(string)이다.
				
				contentType:"application/json; charset=utf-8", /* url 이 ajax_insert_2_2.action 일때 사용함 */ 
			    // 전송하는 내용물의 타입은 json 형태를 띈 문자열임을 명시해주는 것임.
				// contentType 을 명시하지 않으면 기본은 "application/x-www-form-urlencoded" 이다.
				
				dataType:"json",
				success:function(json){
				//	console.log(JSON.stringify(json));
					// {"n":1}
					
					if(json.n == 1){
						func_ajax_select();
						func_ajax_select_one();
						
						$("input:text[name='no']").val("");
						$("input:text[name='name']").val("");
					}
					
				},
				error: function(request, status, error){
				   alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
				}
			});
			
		});
		
	});// end of $(document).ready(function(){})---------
	
	
	function func_ajax_select(){
		
		$.ajax({
			url:"<%= ctxPath%>/test/ajax_select_2.action",
			type:"get",
			dataType:"json",
			success:function(json){
				console.log(JSON.stringify(json));
			/*    
			   [{"no":"9006","name":"구천육","writeday":"2025-07-14 09:20:29"}
			   ,{"no":"9005","name":"구천오","writeday":"2025-07-11 17:31:10"}
			   ,{"no":"9004","name":"구천사","writeday":"2025-07-12 00:00:00"}
			   ,{"no":"9003","name":"구천삼","writeday":"2025-07-11 16:37:00"}
			   ,{"no":"9002","name":"구천이","writeday":"2025-07-11 16:28:30"}
			   ,{"no":"9001","name":"구천일","writeday":"2025-07-11 16:20:04"}
			   ,{"no":"6001","name":"육천일","writeday":"2025-07-14 11:40:28"}
			   ,{"no":"103","name":"변우석","writeday":"2025-07-11 11:42:29"}
			   ,{"no":"102","name":"김태희","writeday":"2025-07-11 11:42:29"}
			   ,{"no":"101","name":"이순신","writeday":"2025-07-11 12:44:28"}
			   ,{"no":"101","name":"이순신","writeday":"2025-07-11 10:19:14"}]
			*/ 
			   let v_html = `<table>
			                    <tr>
			                       <th>번호</th>
			                       <th>입력번호</th>
			                       <th>성명</th>
			                       <th>작성일자</th>
			                    </tr>`;
			                    
			    $.each(json, function(index, item){
			    	v_html += `<tr>
			    	              <td>\${index+1}</td>
			    	              <td>\${item.no}</td>
			    	              <td>\${item.name}</td>
			    	              <td>\${item.writeday}</td>
			    	           </tr>`;
			    });
		
		        v_html += `</table>`;
		        
		        $("div#view").html(v_html);
			},
			error: function(request, status, error){
			   alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
			}
		});
		
	}// end of function func_ajax_select() {}--------------
	
	
	function func_ajax_select_one() {
		
		$.ajax({
			url:"<%= ctxPath%>/test/ajax_select_dto_one.action",
			type:"get",
			dataType:"json",
			success:function(json){
				console.log(JSON.stringify(json));
			/*    
			    {"no":"5003","name":"오천삼","writeday":"2025-07-14 14:30:58"}
			  또는
			    {"no":null,"name":null,"writeday":null} 
			*/ 
			   let v_html = `<table>
			                    <tr>
			                       <th>입력번호</th>
			                       <th>성명</th>
			                       <th>작성일자</th>
			                    </tr>`;
			                    
			    if(json.no != null){
			    	v_html += `<tr>
			    	              <td>\${json.no}</td>
			    	              <td>\${json.name}</td>
			    	              <td>\${json.writeday}</td>
			    	           </tr>`;
			    }
				else {
					v_html += `<tr>
	    	                      <td colspan='3'>입력하신 데이터가 없습니다.</td>
	    	                   </tr>`;
				}
		        v_html += `</table>`;
		        
		        $("div#view_2").html(v_html);
			},
			error: function(request, status, error){
			   alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
			}
		});
		
	}// end of function func_ajax_select_one() {}--------------
	
	
</script>

</head>
<body>

    <h2>Ajax 연습</h2>
    <p>
        안녕하세요?<br>
        여기는 /test/ajax_form_2.action 페이지 입니다.
    </p>
	 
		번호 : <input type="text" name="no" /><br>
		성명 : <input type="text" name="name" /><br>
	    <button type="button" id="btnOK">확인</button>
	    <button type="reset" id="btnCancel">취소</button>
	    <br><br> 
	
	<div id="view"></div>
	
	<hr style="margin: 20px 0; border: solid 2px red;">

    <div id="view_2"></div>
    
</body>
</html>






