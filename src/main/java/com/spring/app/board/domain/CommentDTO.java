package com.spring.app.board.domain;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CommentDTO {

	private String seq;         // 댓글번호
	private String fk_userid;   // 사용자ID
	private String name;        // 성명
	private String content;     // 댓글내용
	private String regDate;     // 작성일자
	private String boardSeq;    // 원게시글 글번호
	private String parentSeq;   // 원댓글 글번호
	private String status;      // 글삭제여부	
	
	// tbl_comment 테이블과 SELF JOIN 하여 group by parentSeq 되어진 count(*) 값인 댓글번호별 대댓글 개수가 매핑되어지는 값임.  
	private String ddcnt;       // 대댓글수
	
	private MultipartFile attach;
	/*
	    form 태그에서 type="file" 인 파일을 받아서 저장되는 필드이다. 
	    진짜파일 ==> WAS(톰캣) 디스크에 저장됨.
        조심할것은 MultipartFile attach 는 오라클 데이터베이스 tbl_comment 테이블의 컬럼이 아니다.
        /myspring/src/main/webapp/WEB-INF/views/mycontent1/board/view.jsp 파일에서 input type="file" 인 name 의 이름(attach) 과 
        동일해야만 파일첨부가 가능해진다.!!!!           
	*/
	
	private String fileName;    // WAS(톰캣)에 저장될 파일명(2025020709291535243254235235234.png)                                       
	private String orgFilename; // 진짜 파일명(강아지.png)  // 사용자가 파일을 업로드 하거나 파일을 다운로드 할때 사용되어지는 파일명 
	private String fileSize;    // 파일크기
	
}
