<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>

<%
	String ctxPath = request.getContextPath();
    //     /myspring
%>

<jsp:include page="../../header/header1.jsp" />

<style type="text/css">
	
	span.move  {cursor: pointer; color: navy;}
	.moveColor {color: #660029; font-weight: bold; background-color: #ffffe6;}

    td.comment {text-align: center;}

    a {text-decoration: none !important;}
</style>

<script type="text/javascript">
   $(function(){
	   
	   goReadComment(1); // 페이징 처리를 "한" 댓글 읽어오기
	   
	   $('span.move').hover(function(e){
		   $(e.target).addClass("moveColor");
	   }, function(e){
		   $(e.target).removeClass("moveColor");
	   });
	   
	   
	   // 댓글쓰기에 있어서 내용물을 입력 후 엔터를 하면 댓글쓰기가 되어야 한다.
	   $('input:text[name="content"]').bind("keyup", function(e){
		   if(e.keyCode == 13) { // 엔터
			  // goAddWrite();
		      // 또는
		      // $('button.btn-replay-ok').click();
			  // 또는
		         $('button.btn-replay-ok').trigger("click");
		   }
	   });
	   
	   
	   
	   // ==== 댓글 수정 ==== //
	   let origin_comment_content = "";
	   
	   $(document).on('click', 'button.btnUpdateComment', function(e){
		   
		   const $btn = $(e.target);
		   
		   if($btn.text() == "수정") {
			// alert("댓글수정");
			// alert($btn.parent().parent().children("td:nth-child(2)").text());  // 수정전 댓글내용
			  
			   origin_comment_content = $btn.parent().parent().children("td:nth-child(2)").text(); // 수정전 댓글내용  
			   const $content = $btn.parent().parent().children("td:nth-child(2)");
			   
			   $content.html(`<input id='comment_update' type='text' value='\${origin_comment_content}' size='40' />`); // 댓글내용을 수정할 수 있도록 input 태그를 만들어 준다.
			   
			   $btn.text("완료").removeClass("btn-secondary").addClass("btn-info");
			   $btn.next().text("취소").removeClass("btn-secondary").addClass("btn-danger");
			   
			   $(document).on("keyup", "input#comment_update", function(e){
				   if(e.keyCode == 13) {
					   $btn.click(); // "완료"버튼을 클릭
				   }
			   });
			   
		   }
		   
		   else if($btn.text() == "완료") {
			 // alert("댓글수정완료");
			 // alert($btn.val());  // 수정해야할 댓글번호 
			 // alert($btn.parent().parent().children("td:nth-child(2)").children("input").val());  // 수정해야할 새로운 댓글내용    
			   
			    const content = $btn.parent().parent().children("td:nth-child(2)").children("input").val(); // 수정해야할 새로운 댓글내용 
			  
			    $.ajax({
			    	url:"${pageContext.request.contextPath}/board/updateComment",
			    	type:"put",
			    	data:{"seq":$btn.val()
			    		 ,"content":content},
			    	dataType:"json",
			    	success:function(json){
			    		console.log(JSON.stringify(json));
			    		// {"n":1}
			    		
			    		if(json.n == 1) {
			    			goReadComment(1); // 페이징 처리를 "한" 댓글 읽어오기
			    		}
			    		
			    		$btn.text("수정").removeClass("btn-info").addClass("btn-secondary");
					    $btn.next().text("삭제").removeClass("btn-danger").addClass("btn-secondary");
			    	},
			    	error: function(request, status, error){
				        alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
				    }
			    });
			   
		   }
		   
	   });
	   
	   
	   // ==== 댓글수정취소 / 댓글 삭제 ==== //
	   $(document).on('click', 'button.btnDeleteComment', function(e){
		   
		   const $btn = $(e.target);
		   
		   if($btn.text() == "취소") {
			  // alert("댓글수정취소");
			   
			  // alert( $btn.parent().parent().children("td:nth-child(2)").html() );
			  // <input id="comment_update" type="text" value="여섯번째 댓글 쓰기 입니다." size="40">
			    
			     const $content = $btn.parent().parent().children("td:nth-child(2)");
			     $content.html(`\${origin_comment_content}`);
			     
			     $btn.prev().text("수정").removeClass("btn-info").addClass("btn-secondary");
			     $btn.text("삭제").removeClass("btn-danger").addClass("btn-secondary");
		   }
		   
		   else if($btn.text() == "삭제") {
		    // alert("댓글삭제");
			   
			   if(confirm("정말로 삭제하시겠습니까?")) {
				   
				// alert($btn.val()); // 삭제해야할 댓글번호
				   
				   $.ajax({
					   url:"${pageContext.request.contextPath}/board/deleteComment",
					   type:"delete",
					   data:{"seq":$btn.val()},
					   dataType:"json",
					   success:function(json){
						   console.log(JSON.stringify(json));
						   // {"n":1}
						   
						   if(json.n == 1) {
							   goReadComment(1); // 페이징 처리를 "한" 댓글 읽어오기  
						   }
					   },
					   error: function(request, status, error){
					      alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
					   }
				   });
				  
			   }
		   }
		   
	   });// end of $(document).on('click', 'button.btnDeleteComment', function(e){})------------
	   
	   
	   // 대댓글 보여주는 것을 닫아주기
	   $(document).on('click', 'button.btn-daedaek-close', function(e){
		   $(e.target).parent().parent().parent().parent().parent().empty();
	   });// end of $(document).on('click', 'button.btn-daedaek-close', function(e){})-----------
	   
	   
   });// end of $(function(){})--------------------------------------------------------
   
   
   // Function Declaration
   function goView(seq) {
	  <%--
	      // GET방식
	      location.href = `<%= ctxPath%>/board/view?seq=\${seq}`;
	  --%>
	  
	  // POST 방식
	  const frm = document.goViewFrm;
      frm.seq.value = seq;
		
 <%-- === 이전글제목 보기, 다음글제목 보기를 할때 글조회수 증가를 하기 위한 것이다. === --%> 
      if(${not empty requestScope.paraMap}) { // 검색조건이 있을 경우 검색조건내에서 이전글과 다음글이 나와야 하므로 글번호 이외에 검색조건까지 넘겨야 한다. 
    	   frm.searchType.value = "${requestScope.paraMap.searchType}";  // 검색대상
           frm.searchWord.value = "${requestScope.paraMap.searchWord}";  // 검색어    	  
      }
      
      frm.method = "post";
      <%-- frm.action = "<%= ctxPath%>/board/view"; --%>
      
      frm.action = "<%= ctxPath%>/board/view_2";
	  frm.submit();
	  
   }// end of function goView(seq)-----------------
   
   
   // === 검색된결과 목록보기 === //
   function goSearchedList() {
	   
	   <%-- === 쿠키(Cookie) 값을 읽어올 때 자바스크립트를 이용하는 경우 시작 === --%>
	   const cookies = document.cookie;  // 자바스크립트에서 접근 가능한 쿠키값을 읽어오는 것	
	                                     // HttpOnly 쿠키(예: JSESSIONID)는 JavaScript 로 접근할 수 없다.
	// console.log("쿠키 : ", cookies);
	   // 쿠키 :  seq=6; listURL=/board/list?searchType=subject&searchWord=%EC%9E%85%EB%8B%88%EB%8B%A4&currentShowPageNo=7 
	   
	   if(cookies != "") {
		  // console.log("쿠키가 존재해요");
		  
		     let cookie_value = "";
		     
		     const arr_cookie = cookies.split("; ");
		     
		     for(let i=0; i<arr_cookie.length; i++) {
		    	 const cookie_name = arr_cookie[i].substring(0, arr_cookie[i].indexOf("="));
		    	 console.log(cookie_name);
		    	 /*
		    	    seq
		    	    listURL
		    	 */ 
		    	 
		    	 if(cookie_name == "listURL") {
		    		 cookie_value = arr_cookie[i].substring(arr_cookie[i].indexOf("=")+1);
		    		 console.log(cookie_value);
		    		 //  /board/list?searchType=subject&searchWord=%EC%9E%85%EB%8B%88%EB%8B%A4&currentShowPageNo=7 
		    		 break;
		    	 }
		     }// end of for-------------------
		     
             location.href=`<%= ctxPath%>\${cookie_value}`;		     
	   }
	   else {
		  // console.log("쿠키가 없어요");
	   }
	   <%-- === 쿠키(Cookie) 값을 읽어올 때 자바스크립트를 이용하는 경우 끝 === --%>
	   
   }// end of function goSearchedList()---------------------------
   
   
   // === 댓글쓰기 === //
   function goAddWrite() {
	   
	   const comment_content = $('input:text[name="content"]').val().trim();
	   if(comment_content == "") {
		   alert("댓글 내용을 입력하세요!!");
		   return; // 종료
	   }
	   
	   <%-- == 댓글쓰기에 첨부파일이 있는 경우와, 첨부파일이 없는 경우 == --%>
	   
	   if($('input:file[name="attach"]').val() == "") { 
		   // 첨부파일이 없는 댓글쓰기인 경우
	       goAddWrite_noAttach();
	   }
	   else {
		   // 첨부파일이 있는 댓글쓰기인 경우
		   goAddWrite_withAttach();
	   }
	   
   }// end of function goAddWrite()-------------------------------
   
   
   // 첨부파일이 없는 댓글쓰기인 경우
   function goAddWrite_noAttach() {
	   
	   <%--
	         // 보내야할 데이터를 선정하는 또 다른 방법
		     // jQuery에서 사용하는 것으로써,
		     // form태그의 선택자.serialize(); 을 해주면 form 태그내의 모든 값들을 name값을 키값으로 만들어서 보내준다. 
		     const queryString = $("form[name='addWriteFrm']").serialize();
	   --%>
	   
	   const queryString = $("form[name='addWriteFrm']").serialize();
   //  console.log(queryString);
	   // fk_userid=seoyh&name=서영학&content=댓글쓰기입니다&boardSeq=213 
	 
	   $.ajax({
		  url:"<%= ctxPath%>/board/addComment",
		  data:queryString,
		  type:"post",
		  dataType:"json",
		  success:function(json){
			  console.log(JSON.stringify(json));
			  // {"name":"서영학", "n":1}
			  // 또는
			  // {"name":"서영학", "n":0}
			  
			  if(json.n == 0) {
			  	  alert(json.name + "님의 포인트는 300점을 초과할 수 없으므로 댓글쓰기가 불가합니다.");
			  }
			  else {
			      goReadComment(1); // 페이징 처리를 "한" 댓글 읽어오기
			  }
			  
			  $('input:text[name="content"]').val("");
		  },
		  error: function(request, status, error){
		      alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
		  }
	   });
	 
   }// end of function goAddWrite_noAttach()-------
   
   
   // 첨부파일이 있는 댓글쓰기인 경우
   function goAddWrite_withAttach() {
	   
  <%-- 
       FormData 객체는 ajax 로 폼 전송을 가능하게 해주는 자바스크립트 객체이다.
       즉, FormData란 HTML5 의 <form> 태그를 대신 할 수 있는 자바스크립트 객체로서,
       자바스크립트 단에서 ajax 를 사용하여 폼 데이터를 다루는 객체라고 보면 된다. 
       FormData 객체가 필요하는 경우는 ajax로 파일을 업로드할 때 필요하다.

   /*
     === FormData 의 사용방법 2가지 ===
     <form id="myform">
        <input type="text" id="title" name="title" />
        <input type="file" id="imgFile" name="imgFile" />
     </form>
          
     >> 첫번째 방법, 폼에 작성된 전체 데이터 보내기 <<   
     
     var formData = new FormData($("form#myform").get(0));  // 폼에 작성된 모든것       
     
     또는
     
     var formData = new FormData($("form#myform")[0]);  // 폼에 작성된 모든것
         // jQuery선택자.get(0) 은 jQuery 선택자인 jQuery Object 를 DOM(Document Object Model) element 로 바꿔주는 것이다. 
	     // DOM element 로 바꿔주어야 순수한 javascript 문법과 명령어를 사용할 수 있게 된다. 
  
	 또는
     
     var formData = new FormData(document.getElementById('myform'));  // 폼에 작성된 모든것
   
 
     >> 두번째 방법, 폼에 작성된 것 중 필요한 것만 선택하여 데이터 보내기 << 
     var formData = new FormData();
  // formData.append("key", value값); // "key" 값이 폼태그의 name명에 해당하는 것이 되고, value값이 실제 값이 되는 것이다.  
     formData.append("title", $("input#title").val());
     formData.append("imgFile", $("input#imgFile")[0].files[0]);
      
 --%>		   
	   
      const formData = new FormData($('form[name="addWriteFrm"]').get(0)); // 폼에 작성된 모든 것
      
       $.ajax({
		  url:"<%= ctxPath%>/board/addComment_withAttach",
		  type:"post",
		  data:formData,
		  processData:false,  // 파일 전송시 설정 
          contentType:false,  // 파일 전송시 설정
		  dataType:"json",
		  success:function(json){
			  console.log(JSON.stringify(json));
			  // {"name":"서영학", "n":1}
			  // 또는
			  // {"name":"서영학", "n":0}
			  
			  if(json.n == 0) {
			  	  alert(json.name + "님의 포인트는 300점을 초과할 수 없으므로 댓글쓰기가 불가합니다.");
			  }
			  else {
			      goReadComment(1); // 페이징 처리를 "한" 댓글 읽어오기
			  }
			  
			  $('input:text[name="content"]').val("");
			  $('input:file[name="attach"]').val("");
		  },
		  error: function(request, status, error){
		      alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
		  }
	   });
      /*
           processData 관련하여, 일반적으로 서버에 전달되는 데이터는 query string(쿼리 스트링)이라는 형태로 전달된다. 
           ex) http://localhost:9090/board/list?searchType=subject&searchWord=안녕
               ? 다음에 나오는 searchType=subject&searchWord=안녕 이라는 것이 query string(쿼리 스트링) 이다. 

           data 파라미터로 전달된 데이터를 jQuery에서는 내부적으로 query string 으로 만든다. 
           하지만 파일 전송의 경우 내부적으로 query string 으로 만드는 작업을 하지 않아야 한다.
           이와 같이 내부적으로 query string 으로 만드는 작업을 하지 않도록 설정하는 것이 processData: false 이다.
       */
      
	   /*
	       contentType 은 default 값이 "application/x-www-form-urlencoded; charset=UTF-8" 인데, 
	       "multipart/form-data" 로 전송이 되도록 하기 위해서는 false 로 해야 한다. 
	       만약에 false 대신에 "multipart/form-data" 를 넣어보면 제대로 작동하지 않는다.
	   */
 
   }// end of function goAddWrite_withAttach()-------

   
   // 페이징 처리를 "한" 댓글 읽어오기 
   function goReadComment(currentShowPageNo) {
	   
	   $.ajax({
		   url:"<%= ctxPath%>/board/readComment",
		   data:{"boardSeq":"${requestScope.boardDto.seq}"
			     ,"currentShowPageNo":currentShowPageNo},
		   dataType:"json",
		   success:function(json){
			   console.log(JSON.stringify(json));
			   /*
			     [{"name":"서영학","regDate":"2025-07-24 11:42:31","ddcnt":"0","sizePerPage":3,"totalCount":21,"fk_userid":"seoyh","seq":"37","content":"7월 24일 열세번째 댓글 쓰기 입니다."}
			     ,{"name":"서영학","regDate":"2025-07-24 11:42:24","ddcnt":"0","sizePerPage":3,"totalCount":21,"fk_userid":"seoyh","seq":"36","content":"7월 24일 열둘번째 댓글 쓰기 입니다."}
			     ,{"name":"서영학","regDate":"2025-07-24 11:42:19","ddcnt":"0","sizePerPage":3,"totalCount":21,"fk_userid":"seoyh","seq":"35","content":"7월 24일 열하나번째 댓글 쓰기 입니다."}]  
			     
			     또는
			     
			     []
			   */
			   
			   let v_html = ``;
			   if(json.length > 0) {
				   $.each(json, function(index, item){ 
					   
					   const cnt = Number(item.ddcnt); // 댓글의답글 개수(대댓글 개수)
					   const reply_seq = item.seq;     // 원댓글번호
					   
					   const sunbun = item.totalCount - (currentShowPageNo - 1) * item.sizePerPage - index; // 순번 
					   <%-- >>> 페이징 처리시 보여주는 순번 공식 <<<
	                         데이터개수 - (페이지번호 - 1) * 1페이지당보여줄개수 - 인덱스번호 => 순번 
	                  
		                     <예제>
		                     데이터개수 : 12
		                     1페이지당보여줄개수 : 5
		                  
		                     ==> 1 페이지       
		                     12 - (1-1) * 5 - 0  => 12
		                     12 - (1-1) * 5 - 1  => 11
		                     12 - (1-1) * 5 - 2  => 10
		                     12 - (1-1) * 5 - 3  =>  9
		                     12 - (1-1) * 5 - 4  =>  8
		                  
		                     ==> 2 페이지
		                     12 - (2-1) * 5 - 0  =>  7
		                     12 - (2-1) * 5 - 1  =>  6
		                     12 - (2-1) * 5 - 2  =>  5
		                     12 - (2-1) * 5 - 3  =>  4
		                     12 - (2-1) * 5 - 4  =>  3
		                  
		                     ==> 3 페이지
		                     12 - (3-1) * 5 - 0  =>  2
		                     12 - (3-1) * 5 - 1  =>  1 
	                   --%>
					   
					   v_html += `<tr>
					                 <td class='comment'>\${sunbun}</td>
					                 <td>\${item.content}</td>`;
					                 
					                 if(cnt > 0){
										 v_html += `<td>
										                <span class="badge badge-danger" style="cursor: pointer;">\${item.ddcnt}</span>
										                <span style="display:none;">\${reply_seq}</span>`;
						                 
						                 if(${sessionScope.loginuser != null}) {
						                	 v_html += `&nbsp;<button type='button' class='btn btn-secondary btn-sm btn-daedaek' onclick='show_frmDaedaek(this)'>쓰기</button>`;
						                 }
						                 
					                 }
					                 else { 
					                	 v_html += `<td>`;
						                 
						                 if(${sessionScope.loginuser != null}) {
						                	 v_html += `&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;<button type='button' class='btn btn-secondary btn-sm btn-daedaek' onclick='show_frmDaedaek(this)'>쓰기</button>`;
						                 }
					                	 
					                 }
					                 
					      v_html += `</td>`;
					     
					      if(${sessionScope.loginuser != null}) {
					      	v_html += `<td><a href='<%= ctxPath%>/board/downloadComment?seq=\${item.seq}'>\${item.orgFilename}</a></td>`;
					      }
					      else {           
					      	v_html += `<td>\${item.orgFilename}</td>`;
					      }
					                 
					      v_html += `<td>\${Number(item.fileSize).toLocaleString('en')}</td>
					                 <td class='comment'>\${item.name}</td>
					                 <td class='comment'>\${item.regDate}</td>`;
					                 
					                 if(${sessionScope.loginuser != null} && 
					                	"${sessionScope.loginuser.userid}" == item.fk_userid) { 
					                
					                	v_html += `<td class='comment'>
						                              <button type='button' class='btn btn-secondary btn-sm btnUpdateComment' value='\${item.seq}'>수정</button>
						                              <button type='button' class='btn btn-secondary btn-sm btnDeleteComment' value='\${item.seq}'>삭제</button>   
						                           </td>`;
					                 }
					                 else {
					                	 v_html += `<td>&nbsp;</td>`;
					                 }
					                 
					     v_html += `</tr>
					                <tr class='dd_show_reply'></tr>
					                <tr>
					                   <td colspan='8'>
					                      <%-- === 대댓글 쓰기 폼 === --%>
					                      <form name='frmDaedaek' style='display: none; clear: both;'>
					                         <input type="text" name="content" maxlength="1000" size="120" style='height:50px;' />
					                         <input type="text" style="display:none" />
					                         <input type="hidden" name="parentSeq" value="\${item.seq}" />
					                         <input type="hidden" name="fk_userid" value="${sessionScope.loginuser.userid}" />
					                         <input type="hidden" name="name" value="${sessionScope.loginuser.name}" />
					                         <input type="hidden" name="boardSeq" value="${requestScope.boardDto.seq}" />
					                         <button type="button" class="btn btn-primary btn-sm ml-4 mr-2 btn-daedaek-ok" onclick="daedaek_write_ok(this)">완료</button>
					                         <button type="button" class="btn btn-danger btn-sm btn-daedaek-cancle" onclick="daedaek_write_cancle(this)">취소</button>
					                      </form>
					                   </td>
					                </tr>`;
					                
				   }); // end of $.each(json, function(index, item){})-------------------
			   }
			   
			   else {
				   v_html = `<tr>
				                <td colspan='8'>댓글이 없습니다</td>
				             </tr>`;
			   }
			   
			   $('tbody#commentDisplay').html(v_html);
			   
			   
			   // ===== 페이지바 함수 호출 ===== //
			   const totalPage = Math.ceil(json[0].totalCount/json[0].sizePerPage);  
			   //  26(댓글의개수)/3(한페이지당보여줄개수) = 8.666666666666667
			   //  Math.ceil(8.666666666666667) => 9
			   
			   //  27(댓글의개수)/3(한페이지당보여줄개수) = 9
			   //  Math.ceil(9) => 9
				   
			   makeCommentPageBar(currentShowPageNo, totalPage);
			   
		   },
		   error: function(request, status, error){
		       alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
		   }
	   });
      
	   
   }// end of function goReadComment(currentShowPageNo)---------------- 
   
   
   // 대댓글 폼 보여주기 
   function show_frmDaedaek(btn) {
	   
	    const index = $('button.btn-daedaek').index(btn);
    //	alert(index);
    
        $('form[name="frmDaedaek"]').each(function(idx, elmt){ 
           
        	if(index == idx) {
        	//	$(elmt).css({"display":"block"}); // 대댓글 내용을 쓰고 지우지 않은채 다른 댓글의 답글보기의 쓰기버튼을 눌렀다가 다시 해당글의 답글보기의 쓰기버튼을 누르면 대댓글 내용이 그대로 보여지는 이상한 점이 생기게 되어서 아래와 같은 코드로 수정한다.
        		$(elmt).css({"display":"block"}).find('input[name="content"]').val("");
        	}
        	else {
        		$(elmt).css({"display":"none"});
        	}
        });
	   
   }// end of function show_frmDaedaek(btn) {}-----------------------
   
   
   // 대댓글 쓰기 취소
   function daedaek_write_cancle(btn) {
	   const index = $('button.btn-daedaek-cancle').index(btn);
	   $('form[name="frmDaedaek"]').eq(index).find('input[name="content"]').val("");
	   $('form[name="frmDaedaek"]').eq(index).css({"display":"none"});
   }// end of function daedaek_write_cancle(btn) {}-------------------
   
   
   // 대댓글 쓰기 완료
   function daedaek_write_ok(btn) {
	   const index = $('button.btn-daedaek-ok').index(btn);
	   
	   const content = $('form[name="frmDaedaek"]').eq(index).find('input[name="content"]').val(); // 대댓글내용 
	   const parentSeq = $('form[name="frmDaedaek"]').eq(index).find('input[name="parentSeq"]').val(); // 원댓글 글번호 
	   
	// alert(parentSeq + " , " + content);
	   
	   if(content.trim().length == 0) {
		   alert("내용을 입력하셔야 합니다.");
		   $('form[name="frmDaedaek"]').eq(index).find('input[name="content"]').val("");
		   return; // 종료
	   }
	   
	   const queryString = $('form[name="frmDaedaek"]').eq(index).serialize();
   //  console.log(queryString);
	   /* 
	     content=대댓글쓰기연습&parentSeq=13&fk_userid=seoyh&name=서영학&boardSeq=214
	   */  
	   
	   $.ajax({
		   url:"<%= ctxPath%>/board/addComment",
		   data:queryString,
		   type:"post",
		   async:false, // 동기  
		   dataType:"json",
		   success:function(json){
			    console.log(JSON.stringify(json));
			    // {"name":"서영학", "n":1}
				// 또는
				// {"name":"서영학", "n":0}
				
				if(json.n == 0) {
					alert(json.name + "님의 포인트는 300점을 초과할 수 없으므로 댓글쓰기가 불가합니다.");
				}
				else {
				   // alert("대댓글 쓰기 완료");
					
				   // == 해당 댓글의 대댓글 출력해주기 시작 == //
					  let v_html = ``;
				      
				      $.ajax({
				    	  url:"<%= ctxPath%>/board/ddCommentList",
				    	  data:{"parentSeq":parentSeq},
				    	  type:"get",
				    	  async:false, // 동기
				    	  dataType:"json",
				    	  success:function(json) {
				    	    // console.log(JSON.stringify(json));
				    		  /*
				    		    [ {"content":"첫번째 대댓글 입니다."}
                                 ,{"content":"두번째 대댓글 입니다."}
                                 ,{"content":"세번째 대댓글 입니다."}]
				    		  */
				    		  
				    		  $.each(json, function(index, item){
				    			  v_html += `<tr><td>↪️&nbsp;\${item.content}</td></tr>`;
				    		  });
				    	  },
				    	  error: function(request, status, error){
						     alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
						  }
				      });
					
				      const elmt = $('tr.dd_show_reply').eq(index); // <tr class='dd_show_reply'></tr> 태그임 
				      
				      elmt.html(`<td colspan='8'>
				                    <table width='100%'>
				                       \${v_html}
				                       <tr><td><button type='button' class='btn btn-secondary btn-sm btn-daedaek-close'>CLOSE</button></td></tr>
				                    </table> 
				                 </td>`);
					
				   // == 해당 댓글의 대댓글 출력해주기 끝 == //
				   
				   $('form[name="frmDaedaek"]').eq(index).find('input[name="content"]').val(""); // 입력한 대댓글내용 비우기 
				}
		   },
		   error: function(request, status, error){
		       alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
		   }
	   });
	   
   }// end of function daedaek_write_ok(btn) {}------------------------
   
   
   // 원댓글번호를 입력받아서 해당 원댓글번호에 딸린 대댓글 보여주기
   $(function(){
	   
	   $(document).on('click', 'span.badge', function(e){
		   
		   const reply_seq = $(e.target).next().text(); // 원댓글번호
		   
		   let v_html = ``;
		      
	       $.ajax({
	    	   url:"<%= ctxPath%>/board/ddCommentList",
	    	   data:{"parentSeq":reply_seq},
	    	   type:"get",
	    	   async:false, // 동기
	    	   dataType:"json",
	    	   success:function(json) {
	    	    // console.log(JSON.stringify(json));
	    		  /*
	    		    [ {"content":"첫번째 대댓글 입니다."}
                     ,{"content":"두번째 대댓글 입니다."}
                     ,{"content":"세번째 대댓글 입니다."}]
	    		  */
	    		  
	    		   $.each(json, function(index, item){
	    			   v_html += `<tr><td>↪️&nbsp;\${item.content}</td></tr>`;
	    		   });
	    	   },
	    	   error: function(request, status, error){
			      alert("code: "+request.status+"\n"+"message: "+request.responseText+"\n"+"error: "+error);
			   }
	       });
		
	       const elmt = $(e.target).parent().parent().next(); // <tr class='dd_show_reply'></tr> 태그임 
	      
	       elmt.html(`<td colspan='8'>
	                    <table width='100%'>
	                       \${v_html}
	                       <tr><td><button type='button' class='btn btn-secondary btn-sm btn-daedaek-close'>CLOSE</button></td></tr>
	                    </table> 
	                 </td>`);
	       
	   });// end of $(document).on('click', 'span.badge', function(e){})-------------
	   
   });// end of $(function(){})---------------------------------------
   
   
   // 대댓글 쓰기시 대댓글 입력하고서 엔터를 할 경우 대댓글 쓰기 완료가 되도록 한다.
   $(function(){
	   
	   $(document).on('keyup', 'form[name="frmDaedaek"] > input[name="content"]', function(e){
		   if(e.keyCode == 13) {
			// $(e.target).parent().find('button.btn-daedaek-ok').click(); // "완료" 버튼을 클릭
			// 또는
			   $(e.target).parent().find('button.btn-daedaek-ok').trigger("click"); 
		   }
	   });
	   
   });// end of $(function(){})----------------------------
   
   
   
   // 페이지바 함수 
   function makeCommentPageBar(currentShowPageNo, totalPage) {

	    const blockSize = 5;
		// blockSize 는 1개 블럭(토막)당 보여지는 페이지번호의 개수이다.
		/*
			              1  2  3  4  5  [다음][마지막]  -- 1개블럭
			[맨처음][이전]  6  7  8  9  10 [다음][마지막]  -- 1개블럭
			[맨처음][이전]  11 12 13
		*/
		
		let loop = 1;
		/*
	    	loop는 1부터 증가하여 1개 블럭을 이루는 페이지번호의 개수[ 지금은 5개(== blockSize) ] 까지만 증가하는 용도이다.
	    */
		
		let pageNo = Math.floor( (currentShowPageNo - 1)/blockSize ) * blockSize + 1;
		// *** !! 공식이다. !! *** //
		
	/*
	    1  2  3  4   5    -- 첫번째 블럭의 페이지번호 시작값(pageNo)은 1 이다.
	    6  7  8  9  10    -- 두번째 블럭의 페이지번호 시작값(pageNo)은 6 이다.
	    11 12 13 14 15   -- 세번째 블럭의 페이지번호 시작값(pageNo)은 11 이다.
	    
	    currentShowPageNo         pageNo
	   ----------------------------------
	         1                      1 = Math.floor((1 - 1)/5) * 5 + 1
	         2                      1 = Math.floor((2 - 1)/5) * 5 + 1
	         3                      1 = Math.floor((3 - 1)/5) * 5 + 1
	         4                      1
	         5                      1
	         
	         6                      6 = Math.floor((6 - 1)/5) * 5 + 1
	         7                      6 
	         8                      6
	         9                      6
	         10                     6 = Math.floor((10 - 1)/5) * 5 + 1
	        
	         11                    11 = Math.floor((11 - 1)/5) * 5 + 1
	         12                    11 
	         13                    11 
	         14                    11
	         15                    11 = Math.floor((15 - 1)/5) * 5 + 1
	         
	*/
		
		let pageBar_HTML = "<ul style='list-style:none;'>";
		
		// === [맨처음][이전] 만들기 === //
		pageBar_HTML += "<li style='display:inline-block; width:70px; font-size:12pt;'><a href='javascript:goReadComment(1)'>[맨처음]</a></li>"; 
		
		if(pageNo != 1) {
			pageBar_HTML += "<li style='display:inline-block; width:50px; font-size:12pt;'><a href='javascript:goReadComment("+(pageNo-1)+")'>[이전]</a></li>"; 
		}
		
		while(!(loop > blockSize || pageNo > totalPage)) {
			
			if(pageNo == currentShowPageNo) {
				pageBar_HTML += "<li style='display:inline-block; width:30px; font-size:12pt; border:solid 1px gray; color:red; padding:2px 4px;'>"+pageNo+"</li>";
			}
			else {
				pageBar_HTML += "<li style='display:inline-block; width:30px; font-size:12pt;'><a href='javascript:goReadComment("+pageNo+")'>"+pageNo+"</a></li>"; 
			}
			
			loop++;
			pageNo++;
		}// end of while-----------------------
		
		// === [다음][마지막] 만들기 === //
		if(pageNo <= totalPage) {
			pageBar_HTML += "<li style='display:inline-block; width:50px; font-size:12pt;'><a href='javascript:goReadComment("+pageNo+")'>[다음]</a></li>";  
		}
		
		pageBar_HTML += "<li style='display:inline-block; width:70px; font-size:12pt;'><a href='javascript:goReadComment("+totalPage+")'>[마지막]</a></li>"; 
		
		pageBar_HTML += "</ul>";
		   
	    // 댓글 페이지바 출력하기
	    $('div#pageBar').html(pageBar_HTML);
		
   }// end of function makeCommentPageBar(currentShowPageNo, totalPage)--------
   
</script>

<div style="display: flex;">
  <div style="width: 80%; margin: auto; padding-left: 3%;">

	 <h2 style="margin-bottom: 30px;">글내용보기</h2>
	 
	 <c:if test="${not empty requestScope.boardDto}">
	    <table class="table table-bordered table-dark" style="width: 100%; word-wrap: break-word; table-layout: fixed;">
	 	   <tr>
	 	      <th style="width: 15%">글번호</th>
	 	      <td>${requestScope.boardDto.seq}</td>
	 	   </tr>
	 	   
	 	   <tr>
	 	      <th>성명</th>
	 	      <td>${requestScope.boardDto.name}</td>
	 	   </tr>
	 	   
	 	   <tr>
	 	      <th>제목</th>
	 	      <td>${requestScope.boardDto.subject}</td>
	 	   </tr>
	 	   
	 	   <tr>
	 	      <th>내용</th>
	 	      <td>
	 	         <p style="word-break: break-all;">
	 	            ${requestScope.boardDto.content}
	 	         <%-- 
				    style="word-break: break-all; 은 공백없는 긴영문일 경우 width 크기를 뚫고 나오는 것을 막는 것임. 
				    그런데 style="word-break: break-all; 나 style="word-wrap: break-word; 은
				    테이블태그의 <td>태그에는 안되고 <p> 나 <div> 태그안에서 적용되어지므로 <td>태그에서 적용하려면
				    <table>태그속에 style="word-wrap: break-word; table-layout: fixed;" 을 주면 된다.
				 --%>
	 	         </p>   
	 	      </td>
	 	   </tr>
	 	   
	 	   <tr>
	 	      <th>조회수</th>
	 	      <td>${requestScope.boardDto.readCount}</td>
	 	   </tr>
	 	   
	 	   <tr>
	 	      <th>날짜</th>
	 	      <td>${requestScope.boardDto.regDate}</td>
	 	   </tr>
	 	   
	 	   <tr>
	 	      <th>첨부파일</th>
	 	      <td>
	 	          <c:if test="${sessionScope.loginuser != null}">
	 	             <a href="<%= ctxPath%>/board/download?seq=${requestScope.boardDto.seq}">${requestScope.boardDto.orgFilename}</a>
	 	          </c:if>
	 	          
	 	          <c:if test="${sessionScope.loginuser == null}">
	 	             ${requestScope.boardDto.orgFilename}
	 	          </c:if>
	 	      </td>
	 	   </tr>
	 	</table>   
	 </c:if>
	 
	 <c:if test="${empty requestScope.boardDto}">
	    <div style="padding: 20px 0; font-size: 16pt; color: red;">존재하지 않습니다</div> 
	 </c:if>
	 
	 <div class="mt-5">
	    <%-- === 이전글제목, 다음글제목 보기 시작 --%>
	    <div style="margin-bottom: 1%;">이전글&nbsp;제목&nbsp;&nbsp;<span class="move" onclick="goView('${requestScope.boardDto.previousseq}')">${requestScope.boardDto.previoussubject}</span></div>
	    <div style="margin-bottom: 1%;">다음글&nbsp;제목&nbsp;&nbsp;<span class="move" onclick="goView('${requestScope.boardDto.nextseq}')">${requestScope.boardDto.nextsubject}</span></div>
	    <%-- === 이전글제목, 다음글제목 보기 끝 --%>
	    
	    <button type="button" class="btn btn-secondary btn-sm mr-3" onclick="javascript:location.href='<%= ctxPath%>/board/list'">전체목록보기</button>
	    <button type="button" class="btn btn-secondary btn-sm mr-3" onclick="goSearchedList()">검색된결과목록보기</button> 
	    
	    <c:if test="${not empty sessionScope.loginuser && sessionScope.loginuser.userid == requestScope.boardDto.fk_userid}">
	    	<button type="button" class="btn btn-secondary btn-sm mr-3" onclick="javascript:location.href='<%= ctxPath%>/board/edit/${requestScope.boardDto.seq}'">글수정하기</button>
	    	<button type="button" class="btn btn-secondary btn-sm mr-3" onclick="javascript:location.href='<%= ctxPath%>/board/del/${requestScope.boardDto.seq}'">글삭제하기</button>
	    </c:if>
	    
	    <%-- === 어떤 글에 대한 답변글쓰기는 로그인 되어진 회원의 gradelevel 컬럼의 값이 10인 직원들만 답변글쓰기가 가능하다. === --%>
	    <c:if test="${not empty sessionScope.loginuser && sessionScope.loginuser.gradelevel == 10}">
	        <button type="button" class="btn btn-secondary btn-sm mr-3" onclick="javascript:location.href='<%= ctxPath%>/board/add?subject=${requestScope.boardDto.subject}&fk_seq=${requestScope.boardDto.seq}&groupno=${requestScope.boardDto.groupno}&depthno=${requestScope.boardDto.depthno}'">답변글쓰기</button> 
	    </c:if>
	    	    
	    <%-- === 댓글쓰기 폼 추가 === --%>
	    <c:if test="${not empty sessionScope.loginuser}">
	       <h3 style="margin-top: 50px;">댓글쓰기</h3>
	       
	       <form name="addWriteFrm" id="addWriteFrm" style="margin-top: 20px;">
		       <table class="table" style="width: 100%;">
				   <tr style="height: 30px;">
				      <th width="10%">성명</th>
	                  <td>
	                     <input type="hidden" name="fk_userid" value="${sessionScope.loginuser.userid}" readonly />
	                     <input type="text" name="name" value="${sessionScope.loginuser.name}" readonly />
	                  </td>
	               </tr> 
	               
	               <tr style="height: 30px;">
				      <th>댓글내용</th>
	                  <td>
	                     <input type="text" name="content" size="100" maxlength="1000" />
	                     
	                     <%-- 댓글에 달리는 원게시물 글번호(즉, 댓글의 부모글 글번호) --%>
	                     <input type="hidden" name="boardSeq" value="${requestScope.boardDto.seq}" readonly />
	                  </td>
	               </tr> 
	               
	               <%-- 댓글쓰기에 파일첨부하기 --%> 
	               <tr style="height: 30px;">
	                  <th>파일첨부</th>
	                  <td>
	                     <input type="file" name="attach" /> 
	                  </td>
	               </tr>
	               
	               <tr>
	                  <th colspan="2">
	                     <button type="button" class="btn btn-success btn-sm mr-3 btn-replay-ok" onclick="goAddWrite()">댓글쓰기 확인</button>
	                     <button type="reset" class="btn btn-success btn-sm">댓글쓰기 취소</button>
	                  </th>
	               </tr>
	               
	            </table>   
             </form>	       
	    </c:if>
	    
	    
	    <%-- === 댓글 내용 보여주기 === --%>
	    <h3 style="margin-top: 50px;">댓글내용</h3>
		<table class="table" style="width: 100%; margin-top: 2%; margin-bottom: 3%;">
			<thead>
			   <tr>
				  <th style="width: 6%;">순번</th>
				  <th style="width: 36%; text-align: center;">내용</th>
				  <th style="width:  8%; text-align: center;">답글보기</th>
	    
	              <%-- 댓글쓰기에 첨부파일이 있는 경우 시작 --%>
	              <th style="width: 10%;">첨부파일</th>
				  <th style="width: 8%;">bytes</th>
				  <%-- 댓글쓰기에 첨부파일이 있는 경우 끝 --%>
				  
				  <th style="width:  8%; text-align: center;">작성자</th>
				  <th style="width: 12%; text-align: center;">작성일자</th>
				  <th style="width: 12%; text-align: center;">수정/삭제</th>
			   </tr>
			</thead>
			<tbody id="commentDisplay"></tbody>
		</table>	
			
		<%-- 댓글 페이지바가 보여지는 곳 --%>
		<div style="display: flex; margin-bottom: 50px;">
	        <div id="pageBar" style="margin: auto; text-align: center;"></div>
	    </div>
	    
	 </div>
	 
  </div>	 
</div>

<%--  이전글제목 보기, 다음글제목 보기 할때 POST 방식으로 넘기기 위해 form 태그를 만들겠다.
      또한 이전글제목 보기, 다음글제목 보기시 검색조건이 있을 경우에는 검색조건내에서 이전글과 다음글이 나와야 하므로 
      글번호 이외에 검색조건까지 넘겨야 한다. --%>
<form name="goViewFrm">
   <input type="hidden" name="seq" />
   <input type="hidden" name="searchType" />
   <input type="hidden" name="searchWord" />
</form>

<jsp:include page="../../footer/footer1.jsp" />



