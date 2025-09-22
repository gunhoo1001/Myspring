package com.spring.app.board.controller;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.support.RequestContextUtils;

import com.spring.app.board.domain.BoardDTO;
import com.spring.app.board.domain.CommentDTO;
import com.spring.app.board.service.BoardService;
import com.spring.app.common.FileManager;
import com.spring.app.common.MyUtil;
import com.spring.app.member.domain.MemberDTO;
import com.spring.app.member.service.MemberService;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

// === 컨트롤러 선언 === //
@Controller
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
@RequestMapping(value="/board/")
public class BoardController {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
	private final BoardService service;
	private final FileManager fileManager;
	
	
	// ==== 게시판 글쓰기 폼페이지 요청 ==== //
	@GetMapping("add") 
	public ModelAndView requiredLogin_add(HttpServletRequest request,
			                              HttpServletResponse response,
			                              ModelAndView mav) {
		
		// ==== 답변글쓰기가 추가된 경우 시작 ==== //
		String subject = request.getParameter("subject");
		
		if(subject == null) { // 원글쓰기인 경우
			subject = "";
		}
		else { // 답변글쓰기가 있을 경우
			subject = "[답변] " + subject;
		}
		
		String fk_seq = request.getParameter("fk_seq");
		
		if(fk_seq == null) { // 원글쓰기인 경우
			fk_seq = "";
		}
		
		String groupno = request.getParameter("groupno");
		String depthno = request.getParameter("depthno");
		
	/*
	    view.jsp 에서 "답변글쓰기" 를 할때 글제목에 [ 또는 ] 이 들어간 경우 아래와 같은 오류가 발생한다.
	          
	    HTTP 상태 400 – 잘못된 요청
	        메시지 : 요청 타겟에서 유효하지 않은 문자가 발견되었습니다. 
	               유효한 문자들은 RFC 7230과 RFC 3986에 정의되어 있습니다.
	    
	    HTTP Status 400 – Bad Request
	        Message : Invalid character found in the request target    
	                  The valid characters are defined in RFC 7230 and RFC 3986
	                      
	    원인 : get 방식으로 보내는 데이터 값에 [ ] 와 같은 문자가 들어갈 경우임.    
	    
	    해결책은 
	    1. 외장톰캣을 사용할 경우에는 톰캣의 C:\SW\apache-tomcat-10.1.31\conf\server.xml 에서 
	    <Connector port="9090" protocol="HTTP/1.1"
           connectionTimeout="20000"
           redirectPort="8443"
           maxParameterCount="1000" /> 
           
           에 가서
           
        <Connector port="9090" protocol="HTTP/1.1"
           connectionTimeout="20000"
           redirectPort="8443"
           maxParameterCount="1000" 
           relaxedQueryChars="[]()^|&quot;" />  
                 
           와 같이 relaxedQueryChars="[]()^|&quot;" 을 추가해주면 된다.
           
           
        2. 내장톰캣을 사용할 경우에는    
		package com.spring.app.config;
		
		import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
		import org.springframework.boot.web.server.WebServerFactoryCustomizer;
		import org.springframework.context.annotation.Configuration;
		
		@Configuration
		public class EmbeddedTomcatConfig implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
		
			@Override
		    public void customize(TomcatServletWebServerFactory factory) {
		        factory.addConnectorCustomizers(connector -> connector.setProperty("relaxedQueryChars", "<>[\\]^`{|}"));
		    }
		
		}
    
	*/		
		
		mav.addObject("subject", subject);
		mav.addObject("fk_seq", fk_seq);
		mav.addObject("groupno", groupno);
		mav.addObject("depthno", depthno);
		// ==== 답변글쓰기가 추가된 경우 끝 ==== //
		
		mav.setViewName("mycontent1/board/add");
		//  /WEB-INF/views/mycontent1/board/add.jsp 파일을 만들어야 한다.
		
		return mav;
	}
	
	
	// ==== 게시판 글쓰기 완료 요청 ==== //
	@PostMapping("add")
 	@Transactional(value="transactionManager_mymvc_user", propagation=Propagation.REQUIRED, isolation=Isolation.READ_COMMITTED, rollbackFor= {Throwable.class})
	public ModelAndView pointPlus_add(Map<String, String> paraMap, ModelAndView mav, BoardDTO boardDto, HttpServletRequest request) {
		             // AfterReturning Advice 가 적용되는 메소드
		
		MultipartFile attach = boardDto.getAttach();
			
		// === 사용자(클라이언트)가 쓴 글에 파일이 첨부되어 있으면 클라이언트가 올리려고 하는 첨부파일을 가져와서 
		//     WAS 의 disk 상에 파일을 올려주어야 한다. === 
		if(!attach.isEmpty()) {
			// attach(첨부파일)이 있으면
			
			/*
			   1. 사용자가 보낸 첨부파일을 WAS(톰캣)의 특정 폴더에 저장해주어야 한다.
			   >>> 파일이 업로드 되어질 특정 경로(폴더)지정해주기 
			       우리는 WAS 의 /myspring/src/main/webapp/resources/files 라는 폴더를 생성해서 여기로 업로드 해주도록 할 것이다. 
			*/
			
			// WAS 의 webapp 의 절대경로를 알아와야 한다.
			HttpSession session = request.getSession();
			String root = session.getServletContext().getRealPath("/");
			
		//	System.out.println("~~~ 확인용 webapp 의 절대경로 ==> " + root);
		//	C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\
			
			String path = root+"resources"+File.separator+"files";
			/* File.separator 는 운영체제에서 사용하는 폴더와 파일의 구분자이다.
		       운영체제가 Windows 이라면 File.separator 는  "\" 이고,
		       운영체제가 UNIX, Linux, 매킨토시(맥) 이라면  File.separator 는 "/" 이다. 
		    */
			
			// path 가 첨부파일이 저장될 WAS(톰캣)의 폴더가 된다.
			// System.out.println("~~~ 확인용 path ==> " + path);
			// ~~~ 확인용 path ==> C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\resources\files
			
			/*
			   2. 파일첨부를 위한 변수의 설정 및 값을 초기화 한 후 파일 올리기
			*/
			String newFileName = "";
			// WAS(톰캣)의 디스크에 저장될 파일명
			
			byte[] bytes = null;
			// 첨부파일의 내용물을 담는 것
			
			long fileSize = 0;
			// 첨부파일의 크기
			
			try {
				bytes = attach.getBytes(); 
				// 첨부파일의 내용물을 읽어오는 것
				
				String originalFilename = attach.getOriginalFilename();
				// attach.getOriginalFilename() 이 첨부파일명의 파일명(예: 강아지.png) 이다.
				
			//	System.out.println("~~~~ 확인용 originalFilename => " + originalFilename);
				// ~~~~ 확인용 originalFilename => 쉐보레전면.jpg
				
				// 첨부되어진 파일을 업로드 하는 것이다.
				newFileName = fileManager.doFileUpload(bytes, originalFilename, path);
				
			//	System.out.println(newFileName);
				// 20250725123356_f47b5c587f1045af89d553dfa61d2ac8.pdf
				
			// === BoardDTO boardDto 에 fileName 값과 orgFilename 값과 fileSize 값을 넣어주기 === //
				boardDto.setFileName(newFileName);
				// WAS의 disk 상에 저장된 파일명(20250725123356_f47b5c587f1045af89d553dfa61d2ac8.pdf)
				
				boardDto.setOrgFilename(originalFilename);
				// 게시판 페이지에서 첨부된 파일(강아지.png)을 보여줄 때 사용.
				// 또한 사용자가 파일을 다운로드 할때 사용되어지는 파일명으로 사용.
				
				fileSize = attach.getSize(); // 첨부파일의 크기(단위는 byte임)
				boardDto.setFileSize(String.valueOf(fileSize));
				
			} catch (Exception e) {
				e.printStackTrace();
			}
			
		}// end of if(!attach.isEmpty())----------------------------------------------
			
		
		int n = 0;
		
		if(attach.isEmpty()) {
			// 첨부파일이 없는 경우라면
			n = service.add(boardDto); // <== 파일첨부가 없는 글쓰기 
		}
		else {
			// 첨부파일이 있는 경우라면
			n = service.add_withFile(boardDto); // <== 파일첨부가 있는 글쓰기 
		}
		
		if(n==1) {
			mav.setViewName("redirect:/board/list");
		}
		
		// === 아래는 AfterReturning Advice 때문에 필요한 것 임 ===
		//     글쓰기를 한 이후에는 회원의 포인트를 100점 증가    
		paraMap.put("userid", boardDto.getFk_userid());
		paraMap.put("point", "100");
		
		return mav;
	}
	
	
	// ==== 글목록 보기 페이지 요청 ==== //
	@GetMapping("list")
	public ModelAndView list(ModelAndView mav, HttpServletRequest request, 
			                 @RequestParam(name="searchType", defaultValue="") String searchType,
			                 @RequestParam(name="searchWord", defaultValue="") String searchWord, 
			                 @RequestParam(name="currentShowPageNo", defaultValue="1") String currentShowPageNo, 
			                 HttpServletResponse response) {
		
		List<BoardDTO> boardList = null;
		
		/* ======================================================== 
		   글조회수(readCount)증가 (DML문 update)는 
		   반드시 목록보기에 와서 해당 글제목을 클릭했을 경우에만 증가되고,
		   웹브라우저에서 새로고침(F5)을 했을 경우에는 증가가 되지 않도록 해야 한다. 
		   이것을 하기 위해서는 session 을 사용하여 처리하면 된다.
		   =========================================================
		*/
		HttpSession session = request.getSession();
		session.setAttribute("readCountPermission", "yes");
		/*
			session 에  "readCountPermission" 키값으로 저장된 value값은 "yes" 이다.
			session 에  "readCountPermission" 키값에 해당하는 value값 "yes"를 얻으려면 
			반드시 웹브라우저에서 주소창에 "/board/list" 이라고 입력해야만 얻어올 수 있다. 
		*/
		
		
		// ==== 페이징 처리를 안한 검색어가 없는 전체 글목록 보여주기 ==== //
	//	boardList = service.boardListNoSearch();
		
		// ==== 페이징 처리를 "안한" 검색어가 있는 전체 글목록 보여주기 ==== //
		// GET 방식인데 검색어가 있으므로 사용자가 URL 주소에 검색어를 직접 입력하여 장난칠 수 있으므로 이것을 방지하고자 Referer 를 사용하도록 한다. 
		String referer = request.getHeader("Referer");
		if(referer == null) {
			mav.setViewName("redirect:/index");
			return mav;
		}
		
		Map<String, String> paraMap = new HashMap<>();
		paraMap.put("searchType", searchType);
		paraMap.put("searchWord", searchWord);
		
	//	boardList = service.boardListSearch(paraMap); // <== 페이징 처리를 "안한" 검색어가 있는 전체 글목록 보여주기 
		
		
		// ==== 페이징 처리를 "한" 검색어가 있는 전체 글목록 보여주기 ==== //
		
		// 먼저, 총 게시물 건수(totalCount)를 구해와야 한다.
		// 총 게시물 건수(totalCount)는 검색조건이 있을 때와 검색조건이 없을때로 나뉘어진다.
		int totalCount = 0;    // 총 게시물 건수
		int sizePerPage = 10;  // 한 페이지당 보여줄 게시물 건수
		int totalPage = 0;     // 총 페이지수(웹브라우저상에서 보여줄 총 페이지 개수, 페이지바)
		
		// 총 게시물 건수(totalCount)
		totalCount = service.getTotalCount(paraMap);
	//	System.out.println("~~~~ 확인용 totalCount : " + totalCount);
		// ~~~~ 확인용 totalCount : 214  ==> 22 페이지
		// ~~~~ 확인용 totalCount : 101  ==> 11 페이지
		// ~~~~ 확인용 totalCount : 204  ==> 21 페이지
		// ~~~~ 확인용 totalCount : 3    ==>  1 페이지
		// ~~~~ 확인용 totalCount : 0    ==>  0 페이지 
		
		// 만약에 총 게시물 건수(totalCount)가 124 개 이라면 총 페이지수(totalPage)는 13 페이지가 되어야 한다.
		// 만약에 총 게시물 건수(totalCount)가 120 개 이라면 총 페이지수(totalPage)는 12 페이지가 되어야 한다. 
		totalPage = (int) Math.ceil((double)totalCount/sizePerPage);
		// 	(double)124/10 ==> 12.4  ==> Math.ceil(12.4) ==> 13.0  ==> 13
        //	(double)120/10 ==> 12.0  ==> Math.ceil(12.0) ==> 12.0  ==> 12
		
		paraMap.put("currentShowPageNo", currentShowPageNo); // Oracle 12c 이상으로 사용하는 것.
		
		boardList = service.boardListSearch_withPaging(paraMap); // <== 페이징 처리를 "한" 검색어가 있는 전체 글목록 보여주기 
		// 글목록 가져오기(페이징 처리했으며, 검색어가 있는 것 또는 검색어가 없는 것 모두 포함한 것이다.) 
		
		mav.addObject("boardList", boardList);
		
		// === 검색시 검색조건(searchType) 및 검색어(searchWord) 유지 시키기 및 
		//     이전글제목 보기, 다음글제목 보기를 할 때 검색이 있는 이전글,다음글 인지 여부를 넘겨주기  === //
		if(!"".equals(searchType)) {
			mav.addObject("paraMap", paraMap);	
		}
		
		// === 페이지바 만들기 시작 === //
		int blockSize = 10;
		// blockSize 는 1개 블럭(토막)당 보여지는 페이지번호의 개수이다.
		/*
			              1  2  3  4  5  6  7  8  9 10 [다음][마지막]  -- 1개블럭
			[맨처음][이전]  11 12 13 14 15 16 17 18 19 20 [다음][마지막]  -- 1개블럭
			[맨처음][이전]  21 22 23
		*/
		
		int loop = 1;
		/*
	    	loop는 1부터 증가하여 1개 블럭을 이루는 페이지번호의 개수[ 지금은 10개(== blockSize) ] 까지만 증가하는 용도이다.
	    */
		
		int pageNo = (( Integer.parseInt(currentShowPageNo) - 1)/blockSize) * blockSize + 1;
		// *** !! 공식이다. !! *** //
		
	/*
	    1  2  3  4  5  6  7  8  9  10  -- 첫번째 블럭의 페이지번호 시작값(pageNo)은 1 이다.
	    11 12 13 14 15 16 17 18 19 20  -- 두번째 블럭의 페이지번호 시작값(pageNo)은 11 이다.
	    21 22 23 24 25 26 27 28 29 30  -- 세번째 블럭의 페이지번호 시작값(pageNo)은 21 이다.
	    
	    currentShowPageNo         pageNo
	   ----------------------------------
	         1                      1 = ((1 - 1)/10) * 10 + 1
	         2                      1 = ((2 - 1)/10) * 10 + 1
	         3                      1 = ((3 - 1)/10) * 10 + 1
	         4                      1
	         5                      1
	         6                      1
	         7                      1 
	         8                      1
	         9                      1
	         10                     1 = ((10 - 1)/10) * 10 + 1
	        
	         11                    11 = ((11 - 1)/10) * 10 + 1
	         12                    11 = ((12 - 1)/10) * 10 + 1
	         13                    11 = ((13 - 1)/10) * 10 + 1
	         14                    11
	         15                    11
	         16                    11
	         17                    11
	         18                    11 
	         19                    11 
	         20                    11 = ((20 - 1)/10) * 10 + 1
	         
	         21                    21 = ((21 - 1)/10) * 10 + 1
	         22                    21 = ((22 - 1)/10) * 10 + 1
	         23                    21 = ((23 - 1)/10) * 10 + 1
	         ..                    ..
	         29                    21
	         30                    21 = ((30 - 1)/10) * 10 + 1
	*/
		
		String pageBar = "<ul style='list-style:none;'>";
		String url = "list";
		
		// === [맨처음][이전] 만들기 === //
		pageBar += "<li style='display:inline-block; width:70px; font-size:12pt;'><a href='"+url+"?searchType="+searchType+"&searchWord="+searchWord+"&currentShowPageNo=1'>[맨처음]</a></li>"; 
		
		if(pageNo != 1) {
			pageBar += "<li style='display:inline-block; width:50px; font-size:12pt;'><a href='"+url+"?searchType="+searchType+"&searchWord="+searchWord+"&currentShowPageNo="+(pageNo-1)+"'>[이전]</a></li>"; 
		}
		
		while(!(loop > blockSize || pageNo > totalPage)) {
			
			if(pageNo == Integer.parseInt(currentShowPageNo)) {
				pageBar += "<li style='display:inline-block; width:30px; font-size:12pt; border:solid 1px gray; color:red; padding:2px 4px;'>"+pageNo+"</li>";
			}
			else {
				pageBar += "<li style='display:inline-block; width:30px; font-size:12pt;'><a href='"+url+"?searchType="+searchType+"&searchWord="+searchWord+"&currentShowPageNo="+pageNo+"'>"+pageNo+"</a></li>"; 
			}
			
			loop++;
			pageNo++;
		}// end of while-----------------------
		
		// === [다음][마지막] 만들기 === //
		if(pageNo <= totalPage) {
			pageBar += "<li style='display:inline-block; width:50px; font-size:12pt;'><a href='"+url+"?searchType="+searchType+"&searchWord="+searchWord+"&currentShowPageNo="+pageNo+"'>[다음]</a></li>";  
		}
		
		pageBar += "<li style='display:inline-block; width:70px; font-size:12pt;'><a href='"+url+"?searchType="+searchType+"&searchWord="+searchWord+"&currentShowPageNo="+totalPage+"'>[마지막]</a></li>"; 
		
		pageBar += "</ul>";
		
		mav.addObject("pageBar", pageBar);
		// === 페이지바 만들기 끝 === //
		
		// ======== 아래의 것은 페이징 처리시 보여주는 순번을 나타내기 위한 것임. ========= //
		mav.addObject("totalCount", totalCount);
		mav.addObject("currentShowPageNo", currentShowPageNo);
		mav.addObject("sizePerPage", sizePerPage);
		// ============================================================= //
		
		
		// 페이징 처리되어진 후 특정 글제목을 클릭하여 상세내용을 본 이후
		// 사용자가 "검색된결과목록보기" 버튼을 클릭했을때 돌아갈 페이지를 알려주기 위해
		// 현재 페이지 URL 주소를 쿠키에 저장한다.
		String listURL = MyUtil.getCurrentURL(request);
	//	System.out.println("~~~ 확인용 listURL : " + listURL);
		// ~~~ 확인용 listURL : /board/list
		// ~~~ 확인용 listURL : /board/list?searchType=&searchWord=&currentShowPageNo=7
		// ~~~ 확인용 listURL : /board/list?searchType=subject&searchWord=입니다&currentShowPageNo=7
		
		Cookie cookie = new Cookie("listURL", listURL);
		// new Cookie(쿠키명, 쿠키값); 
		// Cookie 클래스 임포트시 jakarta.servlet.http.Cookie 임.
		
		cookie.setMaxAge(24*60*60); // 쿠키수명은 1일로 함.
		cookie.setPath("/myspring/board/"); // 쿠키가 브라우저에서 전송될 URL 경로 범위(Path)를 지정하는 설정임.
		/* 
		    Path를 /myspring/board/ 로 설정하면:
	        /myspring/board/view_2, /myspring/board/view 등 /myspring/board/ 로 시작하는 경로에서만 쿠키가 전송된다. 
	        /myspring/, /myspring/index, /myspring/login 등의 다른 경로에서는 이 쿠키는 사용되지 않음.   
	    */
		response.addCookie(cookie); // 접속한 클라이언트 PC로 쿠키를 보내줌
		
		
		mav.setViewName("mycontent1/board/list");
		//  /WEB-INF/views/mycontent1/board/list.jsp 파일을 만들어야 한다.
		
		return mav;
	}
	
	
	// ==== 글 1개를 보여주는 페이지 요청 ==== //
 //	@GetMapping("view")
 //	@PostMapping("view")
	@RequestMapping("view")
	public ModelAndView view(ModelAndView mav, HttpServletRequest request) {
		
		String seq = ""; 
		String searchType = "";
		String searchWord = "";
				
		// ==== view_2 에서 redirect 해온것을 처리해주기 시작 ==== //
		Map<String, ?> inputFlashMap = RequestContextUtils.getInputFlashMap(request);
		// redirect 되어서 넘어온 데이터가 있는지 꺼내어 와본다.
		
		if(inputFlashMap != null) { // redirect 되어서 넘어온 데이터가 있다라면
			
			@SuppressWarnings("unchecked") // 경고 표시를 하지 말라는 뜻이다. 
			Map<String, String> redirect_map = (Map<String, String>) inputFlashMap.get("redirect_map"); 
			// "redirect_map" 값은  /board/view_2 에서  redirectAttr.addFlashAttribute("키", 밸류값); 을 할때 준 "키" 이다. 
			// "키" 값을 주어서 redirect 되어서 넘어온 데이터를 꺼내어 온다. 
			// "키" 값을 주어서 redirect 되어서 넘어온 데이터의 값은 Map<String, String> 이므로 Map<String, String> 으로 casting 해준다.
			
			seq = redirect_map.get("seq");
			searchType = redirect_map.get("searchType");
			
			try {
				searchWord = URLDecoder.decode(redirect_map.get("searchWord"), "UTF-8"); // 한글데이터가 포함되어 있으면 반드시 한글로 복구해 주어야 한다. 
			} catch (UnsupportedEncodingException e) {
				e.printStackTrace();
			} 
			
		//	System.out.println("~~~ 확인용 seq : " + seq);
		//	System.out.println("~~~ 확인용 searchType : " + searchType);
		//	System.out.println("~~~ 확인용 searchWord : " + searchWord);
			/*
			    ~~~ 확인용 seq : 6
                ~~~ 확인용 searchType : subject
                ~~~ 확인용 searchWord : java 
                
                ~~~ 확인용 seq : 9
				~~~ 확인용 searchType : subject
				~~~ 확인용 searchWord : 자바
			 */
			
		} // ==== view_2 에서 redirect 해온것을 처리해주기 끝 ==== //		
		
		else { // redirect 되어서 넘어온 데이터가 아닌 경우 
			seq = request.getParameter("seq");
		
			/* === !!! 이전글제목보기, 다음글제목보기를 한 다음에 새로고침을 할 경우 시작 !!! === 
                   seq 값이 null 이 되어서 오류가 발생하므로 @RequestMapping("view_2") 에서 쿠키에 저장한 seq 값을 꺼내쓰도록 한다. */
		 // System.out.println("############## 확인용 seq : " + seq);
		    // ############## 확인용 seq : null 
		
		    if(seq == null) {
		    	 Cookie[] cookies = request.getCookies();	// 쿠키읽기
		    	 if(cookies != null) {
		    		 for(Cookie cookie : cookies) {
		    			 System.out.println("쿠키명 : " + cookie.getName() + ", 쿠키값 : " + cookie.getValue());
		    			 /*
		    			    쿠키명 : seq, 쿠키값 : 8
                            쿠키명 : JSESSIONID, 쿠키값 : 5FB08818206E1120945FE7F86B43F384 
		    			 */
		    			// 쿠키명 JSESSIONID 는 Java 웹 애플리케이션(Servlet, JSP) 에서 세션을 식별하기 위해 자동으로 생성되는 쿠키 이름이다. 
			        	// JSESSIONID 는 서버(Servlet 컨테이너)가 자동으로 생성 및 관리된다.
			        	// JSESSIONID 사용목적은 로그인 상태, 장바구니, 사용자 데이터 등 세션 기반 상태 유지를 하기 위함이다. 
		    			 
		    			if("seq".equals(cookie.getName())) {
		    				seq = cookie.getValue();
		    				break;
		    			}
		    			 
		    		 }// end of for----------------------------
		    	 }
		    }
		    // === !!! 이전글제목보기, 다음글제목보기를 한 다음에 새로고침을 할 경우 끝 !!! ===
			
		    searchType = request.getParameter("searchType");
		    searchWord = request.getParameter("searchWord");
		    
		    if(searchType == null) {
		    	searchType = "";
		    }
		    
		    if(searchWord == null) {
		    	searchWord = "";
		    }
		    
		}// end of if ~ else-------------------------------------------
		
		
	 	HttpSession session = request.getSession();
	 	MemberDTO loginuser = (MemberDTO) session.getAttribute("loginuser");
		
	 	String login_userid = null;
	 	if(loginuser != null) {
	 		login_userid = loginuser.getUserid();
	 	}
	 	
	 	Map<String, String> paraMap = new HashMap<>();
	 	paraMap.put("seq", seq);
	 	paraMap.put("login_userid", login_userid);
	 	
	 	// === 이전글제목 보기, 다음글제목 보기를 할 때 검색이 있는 이전글,다음글 인지 여부를 넘겨주기 === //
	 	paraMap.put("searchType", searchType);
	 	paraMap.put("searchWord", searchWord);
	 	
	 	
	 	//  ==== !!! 중요 !!! ==== 
        //  글1개를 보여주는 페이지 요청은 select 와 함께 
		//  DML문(지금은 글조회수 증가인 update문)이 포함되어져 있다.
		//  이럴경우 웹브라우저에서 페이지 새로고침(F5)을 했을때 DML문이 실행되어
		//  매번 글조회수 증가가 발생한다.
		//  그래서 우리는 웹브라우저에서 페이지 새로고침(F5)을 했을때는
		//  단순히 select만 해주고 DML문(지금은 글조회수 증가인 update문)은 
		//  실행하지 않도록 해주어야 한다. !!! === //
	 	
	 	// 글목록보기(/board/list) 에서 session.setAttribute("readCountPermission", "yes"); 해두었다.  
	 	BoardDTO boardDto = null; 
	 	
	 	if("yes".equals( (String) session.getAttribute("readCountPermission") )) {
	 		// 글목록보기(/board/list) 페이지를 클릭한 다음에 특정글을 조회해온 경우이다.
	 	
	 	 //	System.out.println("~~~~~~~ 확인용 session yes 있음 ");
	 		
	 		boardDto = service.getView(paraMap); 
		 	// 글 조회수 증가와 함께 글 1개를 조회해오는 것
	 		
	 		session.removeAttribute("readCountPermission");
	 		// 중요함!!! session 에 저장된 readCountPermission 을 삭제한다.
	 	}
	 	else {
	 	    // 글목록에서 특정 글제목을 클릭하여 본 상태에서
		    // 웹브라우저에서 새로고침(F5)을 클릭한 경우이다.
	 		
	 	//	System.out.println("~~~~~~~ 확인용 session yes 없음 ");
	 		
	 		boardDto = service.getView_no_increase_readCount(paraMap); 
		 	// 글 조회수 증가는 없고, 단순히 글1개만 조회를 해오는 것
	 	}
	 	
		
	 	mav.addObject("boardDto", boardDto);
	 	
	 	// 이전글제목 보기, 다음글제목 보기시 검색조건을 넘겨주기 위한것
	 	mav.addObject("paraMap", paraMap);
	 	
	 	mav.setViewName("mycontent1/board/view");
	 	//  /WEB-INF/views/mycontent1/board/view.jsp 파일을 만들어야 한다.
	 	
		return mav;
	}
	
	
	// === 이전글제목 보기, 다음글제목 보기를 할때 글조회수 증가를 하기 위한 것이다. ===
	@PostMapping("view_2")
	public ModelAndView view_2(ModelAndView mav, 
			                   @RequestParam(name="seq") String seq,
			                   @RequestParam(name="searchType") String searchType,  // 이전글제목 보기, 다음글제목 보기시 검색조건이 있을 경우에는 검색조건내에서 이전글과 다음글이 나와야 하므로 
			                   @RequestParam(name="searchWord") String searchWord,  // 글번호 이외에 검색조건까지 받아와야 한다. 
			                   HttpServletRequest request,
			                   RedirectAttributes redirectArr,
			                   HttpServletResponse response) {
		
		/* === !!! 이전글제목보기, 다음글제목보기를 한 다음에 새로고침을 할 경우 시작 !!! ===
	       @RequestMapping("view") 에서 seq 값이 null 이 되어서 오류가 발생하므로 이것을 방지 하기 위해
	       이전글제목보기, 다음글제목보기를 할때 조회할 글번호 seq 값을 쿠키에 저장하여 
	       @RequestMapping("view") 에서 seq 값을 꺼내쓰도록 만들어 준다.  
	    */
		Cookie cookie = new Cookie("seq", seq);
		// new Cookie(쿠키명, 쿠키값); 
		// Cookie 클래스 임포트시 jakarta.servlet.http.Cookie 임.
		
		cookie.setMaxAge(24*60*60); // 쿠키수명은 1일로 함.
		cookie.setPath("/myspring/board/"); // 쿠키가 브라우저에서 전송될 URL 경로 범위(Path)를 지정하는 설정임.
		/* 
		    Path를 /myspring/board/ 로 설정하면:
	        /myspring/board/view_2, /myspring/board/view 등 /myspring/board/ 로 시작하는 경로에서만 쿠키가 전송된다. 
	        /myspring/, /myspring/index, /myspring/login 등의 다른 경로에서는 이 쿠키는 사용되지 않음.   
	    */
		
		response.addCookie(cookie); // 접속한 클라이언트 PC로 쿠키를 보내줌
        /* === !!! 이전글제목보기, 다음글제목보기를 한 다음에 새로고침을 할 경우 끝 !!! === */
		
		
		HttpSession session = request.getSession();
		session.setAttribute("readCountPermission", "yes");
		
		// ==== redirect(GET방식임) 시 데이터를 넘길때 GET 방식이 아닌 POST 방식처럼 데이터를 넘기려면 RedirectAttributes 를 사용하면 된다. 시작 ==== // 
		Map<String, String> redirect_map = new HashMap<>();
		redirect_map.put("seq", seq);
		redirect_map.put("searchType", searchType);
		redirect_map.put("searchWord", searchWord);
				
		redirectArr.addFlashAttribute("redirect_map", redirect_map);
		// redirectAttr.addFlashAttribute("키", 밸류값); 으로 사용하는데 오로지 1개의 데이터만 담을 수 있으므로 여러개의 데이터를 담으려면 Map 을 사용해야 한다. 
		
		mav.setViewName("redirect:/board/view"); // 실제로 redirect:/board/view 은 POST 방식이 아닌 GET 방식이다. 
		// ==== redirect(GET방식임) 시 데이터를 넘길때 GET 방식이 아닌 POST 방식처럼 데이터를 넘기려면 RedirectAttributes 를 사용하면 된다. 끝 ==== //
		
		return mav;
	}
	
	
	// === 검색어 입력시 자동글 완성하기 3 === //
	@GetMapping("wordSearchShow")
	@ResponseBody
	public List<Map<String, String>> wordSearchShow(@RequestParam Map<String, String> paraMap) {
		
		List<String> wordList = service.wordSearchShow(paraMap);
		
		List<Map<String, String>> mapList = new ArrayList<>();
		
		if(wordList != null) {
			for(String word : wordList) {
				Map<String, String> map = new HashMap<>();
				map.put("word", word);
				
				mapList.add(map);
			}// end of for---------------------
		}
		
		return mapList;
	}
	
	
	// === 댓글쓰기(Ajax 로 처리) === //
	@PostMapping("addComment")
	@ResponseBody
	public Map<String, Object> addComment(CommentDTO commentDTO) {
		// 첨부파일이 없는 댓글쓰기인 경우
		
		int n = 0;
		
		try {
			n = service.addComment(commentDTO);
			// 댓글쓰기(insert) 쓰기 
		    // 이어서 회원의 포인트를 50점을 증가하도록 한다. (tbl_member 테이블에 point 컬럼의 값을 50 증가하도록 update 한다.) 
		} catch (Throwable e) {
			e.printStackTrace();
		}
		
		Map<String, Object> map = new HashMap<>();
		map.put("name", commentDTO.getName());
		map.put("n", n);
		
		return map;
		// {"name":"서영학", "n":1}
		// 또는
		// {"name":"서영학", "n":0}
	}
	
	
	// === 댓글쓰기(Ajax 로 처리) === //
	@PostMapping("addComment_withAttach")
	@ResponseBody
	public Map<String, Object> addComment_withAttach(CommentDTO commentDTO,
			                                         HttpServletRequest request) {
		// 첨부파일이 있는 댓글쓰기인 경우
		
		// 댓글쓰기에 첨부파일이 있는 경우
		// !!! 먼저, 오라클에서 tbl_comment 테이블에 fileName, orgFilename, fileSize 컬럼을 추가한다.
		// !!! 그런 다음에 CommentDTO 클래스에 가서 fileName, orgFilename, fileSize 필드를 추가하고, getter, setter 해야 한다.  
		
		// ======== 첨부파일 업로드 시작 ========= //
		MultipartFile attach = commentDTO.getAttach();
		
		/*
		   1. 사용자가 보낸 첨부파일을 WAS(톰캣)의 특정 폴더에 저장해주어야 한다.
		   >>> 파일이 업로드 되어질 특정 경로(폴더)지정해주기 
		       우리는 WAS 의 /myspring/src/main/webapp/resources/files 라는 폴더를 생성해서 여기로 업로드 해주도록 할 것이다. 
		*/
			
		// WAS 의 webapp 의 절대경로를 알아와야 한다.
		HttpSession session = request.getSession();
		String root = session.getServletContext().getRealPath("/");
			
		//	System.out.println("~~~ 확인용 webapp 의 절대경로 ==> " + root);
		//	C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\
			
		String path = root+"resources"+File.separator+"files";
		/* File.separator 는 운영체제에서 사용하는 폴더와 파일의 구분자이다.
		   운영체제가 Windows 이라면 File.separator 는  "\" 이고,
		   운영체제가 UNIX, Linux, 매킨토시(맥) 이라면  File.separator 는 "/" 이다. 
		*/
			
		// path 가 첨부파일이 저장될 WAS(톰캣)의 폴더가 된다.
		// System.out.println("~~~ 확인용 path ==> " + path);
		// ~~~ 확인용 path ==> C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\resources\files
			
		/*
		   2. 파일첨부를 위한 변수의 설정 및 값을 초기화 한 후 파일 올리기
		*/
		String newFileName = "";
		// WAS(톰캣)의 디스크에 저장될 파일명
			
		byte[] bytes = null;
		// 첨부파일의 내용물을 담는 것
			
		long fileSize = 0;
		// 첨부파일의 크기
			
		try {
			bytes = attach.getBytes(); 
			// 첨부파일의 내용물을 읽어오는 것
				
			String originalFilename = attach.getOriginalFilename();
			// attach.getOriginalFilename() 이 첨부파일명의 파일명(예: 강아지.png) 이다.
				
		//	System.out.println("~~~~ 확인용 originalFilename => " + originalFilename);
			// ~~~~ 확인용 originalFilename => 쉐보레전면.jpg
				
			// 첨부되어진 파일을 업로드 하는 것이다.
			newFileName = fileManager.doFileUpload(bytes, originalFilename, path);
				
		//	System.out.println(newFileName);
		 // 20250725123356_f47b5c587f1045af89d553dfa61d2ac8.pdf
				
		// === CommentDTO commentDTO 에 fileName 값과 orgFilename 값과 fileSize 값을 넣어주기 === //
		    commentDTO.setFileName(newFileName);
			// WAS의 disk 상에 저장된 파일명(20250725123356_f47b5c587f1045af89d553dfa61d2ac8.pdf)
				
		    commentDTO.setOrgFilename(originalFilename);
			// 게시판 페이지에서 첨부된 파일(강아지.png)을 보여줄 때 사용.
			// 또한 사용자가 파일을 다운로드 할때 사용되어지는 파일명으로 사용.
				
			fileSize = attach.getSize(); // 첨부파일의 크기(단위는 byte임)
			commentDTO.setFileSize(String.valueOf(fileSize));
				
			} catch (Exception e) {
				e.printStackTrace();
			}
		// ======== 첨부파일 업로드 끝 =========== //
		
		int n = 0;
		
		try {
			n = service.addComment(commentDTO);
			// 댓글쓰기(insert) 쓰기 
		    // 이어서 회원의 포인트를 50점을 증가하도록 한다. (tbl_member 테이블에 point 컬럼의 값을 50 증가하도록 update 한다.) 
		} catch (Throwable e) {
			e.printStackTrace();
		}
		
		Map<String, Object> map = new HashMap<>();
		map.put("name", commentDTO.getName());
		map.put("n", n);
		
		return map;
		// {"name":"서영학", "n":1}
		// 또는
		// {"name":"서영학", "n":0}
	}
	
	
	
	
	
	// === 원게시물에 딸린 댓글들을 페이징 처리해서 조회해오기 (Ajax로 처리) === //
	@GetMapping("readComment")
	@ResponseBody
	public String readComment(@RequestParam Map<String, String> paraMap) { 
		
		int sizePerPage = 3; // 한 페이지당 3개의 댓글을 보여줄 것임.
		
		paraMap.put("sizePerPage", String.valueOf(sizePerPage));
		
		List<CommentDTO> commentList = service.getCommentList(paraMap);
		
		int totalCount = service.getCommentTotalCount(paraMap.get("boardSeq")); // 페이징 처리시 보여주는 순번을 나타내기 위한 것임. 
		
		JSONArray jsonArr = new JSONArray(); // []
		
		if(commentList != null) {
			for(CommentDTO cmtdto : commentList) {
				// {"seq":"6","fk_userid":"seoyh","name":"서영학","content":"여섯번째 댓글 쓰기 입니다.","regDate":"2025-07-22 12:35:05","boardSeq":null,"parentSeq":null,"status":null,"ddcnt":"6" 
				JSONObject jsonObj = new JSONObject();           // {}
				jsonObj.put("seq", cmtdto.getSeq());             // {"seq":"6"}
				jsonObj.put("fk_userid", cmtdto.getFk_userid()); // {"seq":"6","fk_userid":"seoyh"}
				jsonObj.put("name", cmtdto.getName());           // {"seq":"6","fk_userid":"seoyh","name":"서영학"}
				jsonObj.put("content", cmtdto.getContent());     // 생략
				jsonObj.put("regDate", cmtdto.getRegDate());
				jsonObj.put("ddcnt", cmtdto.getDdcnt());
				jsonObj.put("sizePerPage", sizePerPage); // 페이징 처리시 보여주는 순번을 나타내기 위한 것임.
				jsonObj.put("totalCount", totalCount);   // 페이징 처리시 보여주는 순번을 나타내기 위한 것임.
				
				jsonObj.put("fileName", cmtdto.getFileName());
				jsonObj.put("orgFilename", cmtdto.getOrgFilename());
				jsonObj.put("fileSize", cmtdto.getFileSize());
				
				jsonArr.put(jsonObj);
			}// end of for----------------------------
		}
		
		return jsonArr.toString();
	   /*
		 [{"name":"서영학","regDate":"2025-07-24 11:42:31","ddcnt":"0","sizePerPage":3,"totalCount":21,"fk_userid":"seoyh","seq":"37","content":"7월 24일 열세번째 댓글 쓰기 입니다."}
	     ,{"name":"서영학","regDate":"2025-07-24 11:42:24","ddcnt":"0","sizePerPage":3,"totalCount":21,"fk_userid":"seoyh","seq":"36","content":"7월 24일 열둘번째 댓글 쓰기 입니다."}
	     ,{"name":"서영학","regDate":"2025-07-24 11:42:19","ddcnt":"0","sizePerPage":3,"totalCount":21,"fk_userid":"seoyh","seq":"35","content":"7월 24일 열하나번째 댓글 쓰기 입니다."}]
	   */  
	}
	
	
	// === 글을 삭제하는 페이지 요청 === //
	@GetMapping("del/{seq}")
	public ModelAndView requiredLogin_del(HttpServletRequest request, 
			                              HttpServletResponse response,
			                              ModelAndView mav,
			                              @PathVariable("seq") String seq) {
		
		String referer = request.getHeader("Referer");
		
		if(referer == null) {
			mav.setViewName("redirect:/index");
			return mav; // 종료
		}
		
		else {
			// 삭제해야할 글 1개 내용가져오기
			
			Map<String, String> paraMap = new HashMap<>();
			paraMap.put("seq", seq);
			
			BoardDTO boardDto = service.getView_no_increase_readCount(paraMap);
			
			if(boardDto == null) {
				mav.setViewName("redirect:/board/list");
			}
			else {
				HttpSession session = request.getSession();
				MemberDTO loginuser = (MemberDTO) session.getAttribute("loginuser");
				
				if(loginuser.getUserid().equals(boardDto.getFk_userid())) {
					// 자신의 글을 삭제할 경우
					// 가져온 1개글을 글삭제할 폼이 있는 view 단으로 보내준다.
					
					mav.addObject("boardDto", boardDto);
					mav.setViewName("mycontent1/board/del");
					//   /WEB-INF/views/mycontent1/board/del.jsp 파일을 만들어야 한다.
				}
				else {
					// 자신의 글이 아닌 다른 사람의 글을 삭제할 경우
					
					mav.addObject("message", "다른 사용자의 글은 삭제가 불가합니다.");
					mav.addObject("loc", "javascript:history.back()");
					
					mav.setViewName("msg");
				}
					
			}
			
			return mav;	
		}
		
	}
	
	
	
	// === 글을 삭제하기 완료 === //
	@PostMapping("del")
	public ModelAndView del(ModelAndView mav,
			                @RequestParam(name="seq") String seq,
			                HttpServletRequest request) {
		
		// === 파일첨부 또는 사진첨부 또는 파일첨부 및 사진첨부가 된 글이라면 글 삭제시 먼저 첨부파일, 사진파일을 삭제해주어야 한다. 시작 === // 
		Map<String, String> boardMap = service.getView_delete(seq);
		
		String filename = boardMap.get("filename");
		// 20250728092732_9dbf4dee2822444fad195d2b721899cd.pdf  이것이 바로 WAS(톰캣) 디스크에 저장된 '첨부 파일명' 이다.
		
		Map<String, String> paraMap = new HashMap<>();
		
		if(filename != null && !"".equals(filename)) {
			// 첨부파일이 존재하는 경우
			
			// 첨부파일이 저장되어 있는 WAS(톰캣) 디스크 경로명을 알아와야만 다운로드를 해줄 수 있다.
	    	// 이 경로는 우리가 파일첨부를 위해서 @PostMapping("add") 에서 설정해두었던 경로와 똑같아야 한다.  
			// WAS 의 webapp 의 절대경로를 알아와야 한다. 
			HttpSession session = request.getSession(); 
			String root = session.getServletContext().getRealPath("/");  
			
		 // System.out.println("~~~ 확인용 webapp 의 절대경로 => " + root);
			// ~~~ 확인용 webapp 의 절대경로 => C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\
								
			String filepath = root+"resources"+File.separator+"files";
			/* File.separator 는 운영체제에서 사용하는 폴더와 파일의 구분자이다.
			   운영체제가 Windows 이라면 File.separator 는  "\" 이고,
			   운영체제가 UNIX, Linux, 매킨토시(맥) 이라면  File.separator 는 "/" 이다. 
			*/
			
			// file_path 가 첨부파일이 저장될 WAS(톰캣)의 폴더가 된다.
		 //	System.out.println("~~~ 확인용 filepath => " + filepath);
			// ~~~ 확인용 filepath => C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\resources\files
			
			paraMap.put("filepath", filepath); // 삭제해야할 첨부파일이 저장된 경로
			paraMap.put("filename", filename); // 삭제해야할 첨부파일명 
		}
		
		
		// === 글내용중에 사진이미지가 들어가 있는 경우라면 사진이미지 파일도 삭제해주어야 한다.
		String photofilename = boardMap.get("photofilename");
		
	//	System.out.println("~~~ 확인용 photofilename => " + photofilename);
		/*
		    ~~~ 확인용 photofilename => null
		    ~~~ 확인용 photofilename => 20250728092526_af5181d351424c4ab7c1ae8fe36e1033.jpg/20250728092526_afbdbf5b8d5a478a86459da0ad30e3e1.jpg/20250728092526_806b81930a9845d785bec4357e3bcf1b.jpg/20250728092526_09d311eda19b4515b5febe4b2b17df24.jpg
		*/
		
		if(photofilename != null) {
			// 글내용중에 사진이미지가 들어가 있는 경우라면
			
			HttpSession session = request.getSession(); 
			String root = session.getServletContext().getRealPath("/");  
			
			String photo_upload_path = root+"resources"+File.separator+"photo_upload";
			
			paraMap.put("photo_upload_path", photo_upload_path); // 삭제해야할 사진이미지 파일이 저장된 경로
			paraMap.put("photofilename", photofilename);         // 삭제해야할 사진이미지 파일명 
		}
		// === 파일첨부 또는 사진첨부 또는 파일첨부 및 사진첨부가 된 글이라면 글 삭제시 먼저 첨부파일, 사진파일을 삭제해주어야 한다. 끝 === //
		
		
		paraMap.put("seq", seq); // 삭제할 글번호 
		
		int n = service.del(paraMap); // 삭제할 글번호 및 파일첨부, 사진이미지가 들어있는 경우의 글삭제하기 
		
		if(n==1) {
			mav.addObject("message", "글 삭제 성공!!");
			mav.addObject("loc", request.getContextPath()+"/board/list");
			mav.setViewName("msg");
		}
		
		return mav;
	}
	
	
	// === 글을 수정하는 페이지 요청 === //
	@GetMapping("edit/{seq}")
	public ModelAndView requiredLogin_edit(HttpServletRequest request, 
			                               HttpServletResponse response,
			                               ModelAndView mav,
			                               @PathVariable("seq") String seq) {
		
		String referer = request.getHeader("Referer");
		
		if(referer == null) {
			mav.setViewName("redirect:/index");
			return mav; // 종료
		}
		
		else {
			// 수정해야할 글 1개 내용가져오기
			
			Map<String, String> paraMap = new HashMap<>();
			paraMap.put("seq", seq);
			
			BoardDTO boardDto = service.getView_no_increase_readCount(paraMap);
			
			if(boardDto == null) {
				mav.setViewName("redirect:/board/list");
			}
			else {
				HttpSession session = request.getSession();
				MemberDTO loginuser = (MemberDTO) session.getAttribute("loginuser");
				
				if(loginuser.getUserid().equals(boardDto.getFk_userid())) {
					// 자신의 글을 수정할 경우
					// 가져온 1개글을 글수정할 폼이 있는 view 단으로 보내준다.
					
					mav.addObject("boardDto", boardDto);
					mav.setViewName("mycontent1/board/edit");
					//   /WEB-INF/views/mycontent1/board/edit.jsp 파일을 만들어야 한다.
				}
				else {
					// 자신의 글이 아닌 다른 사람의 글을 수정할 경우
					
					mav.addObject("message", "다른 사용자의 글은 수정이 불가합니다.");
					mav.addObject("loc", "javascript:history.back()");
					
					mav.setViewName("msg");
				}
					
			}
			
			return mav;	
		}
		
	}
	
	
	// === 글을 수정하기 완료 === //
	@PostMapping("edit")
	public ModelAndView edit(ModelAndView mav,
			                 BoardDTO boardDto,
			                 HttpServletRequest request) {
		
		int n = service.edit(boardDto);
		
		if(n==1) {
			mav.addObject("message", "글 수정 성공!!");
			mav.addObject("loc", request.getContextPath()+"/board/view?seq="+boardDto.getSeq());
			mav.setViewName("msg");
		}
		
		return mav;
	}
	
	
	
	// === 댓글 삭제 === //
	@DeleteMapping("deleteComment")
	@ResponseBody
	public Map<String, Integer> deleteComment(@RequestParam(name="seq") String seq) {
				
		int n = service.deleteComment(seq);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("n", n);
		
		return map; // {"n":1}
	}
	
	
	// === 댓글 수정 === //
    @PutMapping("updateComment")
    @ResponseBody
    public Map<String, Integer> updateComment(@RequestParam Map<String, String> paraMap) {
    	
    	int n = service.updateComment(paraMap);
		
		Map<String, Integer> map = new HashMap<>();
		map.put("n", n);
		
		return map; // {"n":1}
    }
	
	
    // === 댓글에 딸린 댓글들을 조회해오기 (댓글의 답글 즉, 대댓글 읽어오기) === //
    @GetMapping("ddCommentList")
    @ResponseBody
    public List<Map<String, String>> ddCommentList(@RequestParam(name="parentSeq") String parentSeq) {
    	
    	List<Map<String, String>> ddCommentList = service.ddCommentList(parentSeq);
    	return ddCommentList;
    }
    
    
    // === 첨부파일 다운로드 받기 === //
    @GetMapping("download")
    public void requiredLogin_download(HttpServletRequest request
    		                         , HttpServletResponse response) {  
    	
         String seq = request.getParameter("seq");
         // 첨부파일이 있는 글번호 
       
         /*
	        첨부파일이 있는 글번호에서
	        20250725141351_8626f26d50cc4b3993934e38954c9040.pdf 처럼
	        이러한 fileName 값을 DB에서 가져와야 한다.
	        또한 orgFilename 값도 DB에서 가져와야 한다.
	     */
       
         // **** 웹브라우저에 출력하기 시작 **** //
         // HttpServletResponse response 객체는 전송되어져온 데이터를 조작해서 결과물을 나타내고자 할때 쓰인다.
         response.setContentType("text/html; charset=UTF-8");
       
         PrintWriter out = null;
         // out 은 웹브라우저에 기술하는 대상체라고 생각하자.
         
         Map<String, String> paraMap = new HashMap<>();
		 paraMap.put("seq", seq);
         
         BoardDTO boardDto = service.getView_no_increase_readCount(paraMap);
       
         try {
         
	         if(boardDto == null || (boardDto != null && boardDto.getFileName() == null) ) {
	        	 out = response.getWriter();
				 // out 은 웹브라우저에 기술하는 대상체라고 생각하자.
					
				 out.println("<script type='text/javascript'>alert('파일다운로드가 불가합니다.'); history.back();</script>"); 
				 return;
	         }
	         
	         else {
	        	 // 정상적으로 다운로드가 되어질 경우 
	        	 
	        	 String fileName = boardDto.getFileName();
	        	 // 이것이 20250725141351_8626f26d50cc4b3993934e38954c9040.pdf 와 같은 
	        	 // 바로 WAS 디스크에 저장된 파일명이다.
	        	 
	        	 String orgFilename = boardDto.getOrgFilename();
	        	 // Electrolux냉장고_사용설명서.pdf   
	        	 // 다운로드시 보여줄 파일명
	        	 
	        	 /*
				    첨부파일이 저장되어있는 WAS(톰캣) 디스크 경로명을 알아와야만 다운로드를 해줄 수 있다.
				    이 경로는 우리가 파일첨부를 위해서 @PostMapping("add") 에서 설정해두었던 경로와 똑같아야 한다.    
				 */
				 // WAS 의 webapp 의 절대경로를 알아와야 한다.
				 HttpSession session = request.getSession();
				 String root = session.getServletContext().getRealPath("/");
				 
              // System.out.println("~~~ 확인용 webapp 의 절대경로 ==> " + root);
			  // C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\
						
				 String path = root+"resources"+File.separator+"files";
				 /* File.separator 는 운영체제에서 사용하는 폴더와 파일의 구분자이다.
				    운영체제가 Windows 이라면 File.separator 는  "\" 이고,
				    운영체제가 UNIX, Linux, 매킨토시(맥) 이라면  File.separator 는 "/" 이다. 
				 */
						
				 // path 가 첨부파일이 저장될 WAS(톰캣)의 폴더가 된다.
				 // System.out.println("~~~ 확인용 path ==> " + path);
				 // ~~~ 확인용 path ==> C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\resources\files 
	        	 
				 // **** file 다운로드하기 **** //
				 boolean flag = false; // file 다운로드 성공, 실패인지 여부를 알려주는 용도
				 flag = fileManager.doFileDownload(fileName, orgFilename, path, response);
				 // file 다운로드 성공시 flag 는 true,
				 // file 다운로드 실패시 flag 는 false 를 가진다.
				 
				 if(!flag) {
					// 다운로드가 실패한 경우 메시지를 띄운다.
					out = response.getWriter();
					// out 은 웹브라우저에 기술하는 대상체라고 생각하자.
					
					out.println("<script type='text/javascript'>alert('파일다운로드가 실패되었습니다.'); history.back();</script>"); 
				 }
				 
	         }
         
         } catch(Exception e) {
        	 
        	 try {
	        	 out = response.getWriter();
				 // out 은 웹브라우저에 기술하는 대상체라고 생각하자.
					
				 out.println("<script type='text/javascript'>alert('파일다운로드가 불가합니다.'); history.back();</script>");
        	 } catch(Exception e1) {
        		 e1.printStackTrace();
        	 }
         }
     	
    }
    
    
    // === 첨부파일 다운로드 받기 === //
    @GetMapping("downloadComment")
    public void requiredLogin_downloadComment(HttpServletRequest request
    		                                , HttpServletResponse response) {  
    	
         String seq = request.getParameter("seq");
         // 첨부파일이 있는 글번호 
       
         /*
	        첨부파일이 있는 글번호에서
	        20250725141351_8626f26d50cc4b3993934e38954c9040.pdf 처럼
	        이러한 fileName 값을 DB에서 가져와야 한다.
	        또한 orgFilename 값도 DB에서 가져와야 한다.
	     */
       
         // **** 웹브라우저에 출력하기 시작 **** //
         // HttpServletResponse response 객체는 전송되어져온 데이터를 조작해서 결과물을 나타내고자 할때 쓰인다.
         response.setContentType("text/html; charset=UTF-8");
       
         PrintWriter out = null;
         // out 은 웹브라우저에 기술하는 대상체라고 생각하자.
         
         Map<String, String> paraMap = new HashMap<>();
		 paraMap.put("seq", seq);
         
		 CommentDTO commentDto = service.getCommentOne(seq); 
       
         try {
         
	         if(commentDto == null || (commentDto != null && commentDto.getFileName() == null) ) {
	        	 out = response.getWriter();
				 // out 은 웹브라우저에 기술하는 대상체라고 생각하자.
					
				 out.println("<script type='text/javascript'>alert('파일다운로드가 불가합니다.'); history.back();</script>"); 
				 return;
	         }
	         
	         else {
	        	 // 정상적으로 다운로드가 되어질 경우 
	        	 
	        	 String fileName = commentDto.getFileName();
	        	 // 이것이 20250725141351_8626f26d50cc4b3993934e38954c9040.pdf 와 같은 
	        	 // 바로 WAS 디스크에 저장된 파일명이다.
	        	 
	        	 String orgFilename = commentDto.getOrgFilename();
	        	 // Electrolux냉장고_사용설명서.pdf   
	        	 // 다운로드시 보여줄 파일명
	        	 
	        	 /*
				    첨부파일이 저장되어있는 WAS(톰캣) 디스크 경로명을 알아와야만 다운로드를 해줄 수 있다.
				    이 경로는 우리가 파일첨부를 위해서 @PostMapping("add") 에서 설정해두었던 경로와 똑같아야 한다.    
				 */
				 // WAS 의 webapp 의 절대경로를 알아와야 한다.
				 HttpSession session = request.getSession();
				 String root = session.getServletContext().getRealPath("/");
				 
              // System.out.println("~~~ 확인용 webapp 의 절대경로 ==> " + root);
			  // C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\
						
				 String path = root+"resources"+File.separator+"files";
				 /* File.separator 는 운영체제에서 사용하는 폴더와 파일의 구분자이다.
				    운영체제가 Windows 이라면 File.separator 는  "\" 이고,
				    운영체제가 UNIX, Linux, 매킨토시(맥) 이라면  File.separator 는 "/" 이다. 
				 */
						
				 // path 가 첨부파일이 저장될 WAS(톰캣)의 폴더가 된다.
				 // System.out.println("~~~ 확인용 path ==> " + path);
				 // ~~~ 확인용 path ==> C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\resources\files 
	        	 
				 // **** file 다운로드하기 **** //
				 boolean flag = false; // file 다운로드 성공, 실패인지 여부를 알려주는 용도
				 flag = fileManager.doFileDownload(fileName, orgFilename, path, response);
				 // file 다운로드 성공시 flag 는 true,
				 // file 다운로드 실패시 flag 는 false 를 가진다.
				 
				 if(!flag) {
					// 다운로드가 실패한 경우 메시지를 띄운다.
					out = response.getWriter();
					// out 은 웹브라우저에 기술하는 대상체라고 생각하자.
					
					out.println("<script type='text/javascript'>alert('파일다운로드가 실패되었습니다.'); history.back();</script>"); 
				 }
				 
	         }
         
         } catch(Exception e) {
        	 
        	 try {
	        	 out = response.getWriter();
				 // out 은 웹브라우저에 기술하는 대상체라고 생각하자.
					
				 out.println("<script type='text/javascript'>alert('파일다운로드가 불가합니다.'); history.back();</script>");
        	 } catch(Exception e1) {
        		 e1.printStackTrace();
        	 }
         }
     	
    }    
    
    
    // ==== #스마트에디터. 드래그앤드롭을 사용한 다중사진 파일업로드 ====
    @PostMapping("image/multiplePhotoUpload")
    public void multiplePhotoUpload(HttpServletRequest request, HttpServletResponse response) {
		
		/*
		   1. 사용자가 보낸 파일을 WAS(톰캣)의 특정 폴더에 저장해주어야 한다.
		   >>>> 파일이 업로드 되어질 특정 경로(폴더)지정해주기
		        우리는 WAS 의 webapp/resources/photo_upload 라는 폴더로 지정해준다.
		*/
		
		// WAS 의 webapp 의 절대경로를 알아와야 한다.
		HttpSession session = request.getSession();
		String root = session.getServletContext().getRealPath("/");
		String path = root + "resources"+File.separator+"photo_upload";
		// path 가 첨부파일들을 저장할 WAS(톰캣)의 폴더가 된다.
		
    //  System.out.println("~~~ 확인용 path => " + path);
    //  ~~~ 확인용 path => C:\NCS\workspace_spring_boot_17\myspring\src\main\webapp\resources\photo_upload 
	
		File dir = new File(path);
		if(!dir.exists()) {
			dir.mkdirs();
		}
		
		try {
			String filename = request.getHeader("file-name"); // 파일명(문자열)을 받는다 - 일반 원본파일명
			// 네이버 스마트에디터를 사용한 파일업로드시 싱글파일업로드와는 다르게 멀티파일업로드는 파일명이 header 속에 담겨져 넘어오게 되어있다. 
			
			/*
			    [참고]
			    HttpServletRequest의 getHeader() 메소드를 통해 클라이언트 사용자의 정보를 알아올 수 있다. 
	
				request.getHeader("Referer");           // 접속 경로(이전 URL)
				request.getHeader("user-agent");        // 클라이언트 사용자의 시스템 정보
				request.getHeader("User-Agent");        // 클라이언트 브라우저 정보 
				request.getHeader("X-Forwarded-For");   // 클라이언트 ip 주소 
				request.getHeader("host");              // Host 네임  예: 로컬 환경일 경우 ==> localhost:9090    
			*/
			
		//	System.out.println(">>> 확인용 filename ==> " + filename);
			// >>> 확인용 filename ==> berkelekle%EB%8B%A8%EA%B0%80%EB%9D%BC%ED%8F%AC%EC%9D%B8%ED%8A%B803.jpg 
			
			InputStream is = request.getInputStream(); // is는 네이버 스마트 에디터를 사용하여 사진첨부하기 된 이미지 파일임.
			
			String newFilename = fileManager.doFileUpload(is, filename, path);
			
			String ctxPath = request.getContextPath(); //  /myspring
			
			String strURL = "";
			strURL += "&bNewLine=true&sFileName="+newFilename; 
			strURL += "&sFileURL="+ctxPath+"/resources/photo_upload/"+newFilename;
			
			// === 웹브라우저 상에 사진 이미지를 쓰기 === //
			PrintWriter out = response.getWriter();
			out.print(strURL);
			
			// 글쓰기 또는 글수정시 이미지를 추가한 후 이미지를 마우스로 클릭하면
			// 사진 사이즈 조절 레이어 에디터가 보여진다. 여기서 사진의 크기를 조절하면 된다.!!
			// 사진의 크기 조절은 네이버 스마트에디터 소스속에 자바스크립트로 구현이 되어진 것이다.
			// Ctrl + Alt + Shit + L 하여 검색어에 '사진 사이즈 조절 레이어' 를 하면 보여진다.
			
		} catch(Exception e) {
			e.printStackTrace();
		}
		
	}
    
	
}








