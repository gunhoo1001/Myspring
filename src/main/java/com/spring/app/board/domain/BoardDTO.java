package com.spring.app.board.domain;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

// DTO 생성하기
// 먼저, 오라클에서 tbl_board 테이블을 생성해야 한다.

//== Lombok 라이브러리에서 제공하는 어노테이션 == 
@Getter                    // private 으로 설정된 필드 변수를 외부에서 접근하여 사용하도록 getter()메소드를 만들어 주는 것.
@Setter                    // private 으로 설정된 필드 변수를 외부에서 접근하여 수정하도록 setter()메소드를 만들어 주는 것.
// @ToString                // 객체를 문자열로 표현할 때 사용
// @RequiredArgsConstructor // final 이거나 @NonNull이 붙은 필드만 포함하는 생성자를 자동으로 생성해준다.
// @AllArgsConstructor      // 모든 필드 값을 파라미터로 받는 생성자를 만들어주는 것
// @NoArgsConstructor       // 파라미터가 없는 기본생성자를 만들어주는 것
// @Data                    // lombok 에서 사용하는 @Data 어노테이션은 @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor 를 모두 합쳐놓은 종합선물세트인 것이다.
public class BoardDTO {

	private String seq;         // 글번호
	private String fk_userid;   // 사용자ID
	private String name;        // 글쓴이 
	private String subject;     // 글제목
	private String content;     // 글내용   
	private String pw;          // 글암호
	private String readCount;   // 글조회수
	private String regDate;     // 글쓴시간
	private String status;      // 글삭제여부   1:사용가능한 글,  0:삭제된글
	
	// select 용
	private String previousseq;     // 이전글번호
	private String previoussubject; // 이전글제목
	private String nextseq;         // 다음글번호
	private String nextsubject;     // 다음글제목 
	
	// 댓글형 게시판을 위한 commentCount 필드 추가하기 
	// tbl_comment 테이블과 JOIN 하여 group by boardseq 되어진 count(*) 값인 게시글번호별 댓글 개수가 매핑되어지는 값임.
	private String commentCount;     // 댓글수 
	
	
	private String groupno;    
	/* 답변글쓰기에 있어서 그룹번호 
       원글(부모글)과 답변글은 동일한 groupno 를 가진다.
       답변글이 아닌 원글(부모글)인 경우 groupno 의 값은 groupno 컬럼의 최대값(max)+1 로 한다.
    */

	private String fk_seq; 
	/* fk_seq 컬럼은 절대로 foreign key가 아니다.!!!!!!
       fk_seq 컬럼은 자신의 글(답변글)에 있어서 
       원글(부모글)이 누구인지에 대한 정보값이다.
       답변글쓰기에 있어서 답변글이라면 fk_seq 컬럼의 값은 
       원글(부모글)의 seq 컬럼의 값을 가지게 되며,
       답변글이 아닌 원글일 경우 0 을 가지도록 한다.
    */

	private String depthno;
	/* 답변글쓰기에 있어서 답변글 이라면
       원글(부모글)의 depthno + 1 을 가지게 되며,
       답변글이 아닌 원글일 경우 0 을 가지도록 한다.
    */

	private MultipartFile attach;
	/*
	    form 태그에서 type="file" 인 파일을 받아서 저장되는 필드이다. 
	    진짜파일 ==> WAS(톰캣) 디스크에 저장됨.
        조심할것은 MultipartFile attach 는 오라클 데이터베이스 tbl_board 테이블의 컬럼이 아니다.
        /myspring/src/main/webapp/WEB-INF/views/mycontent1/board/add.jsp 파일에서 input type="file" 인 name 의 이름(attach) 과 
        동일해야만 파일첨부가 가능해진다.!!!!           
	*/
	
	private String fileName;    // WAS(톰캣)에 저장될 파일명(2025020709291535243254235235234.png)                                       
	private String orgFilename; // 진짜 파일명(강아지.png)  // 사용자가 파일을 업로드 하거나 파일을 다운로드 할때 사용되어지는 파일명 
	private String fileSize;    // 파일크기 
	
}






