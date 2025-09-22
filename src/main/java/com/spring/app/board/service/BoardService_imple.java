package com.spring.app.board.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.spring.app.board.domain.BoardDTO;
import com.spring.app.board.domain.CommentDTO;
import com.spring.app.board.model.BoardDAO;
import com.spring.app.common.FileManager;

import lombok.RequiredArgsConstructor;


// === 서비스 선언 === //
// 트랜잭션을 처리를 담당하는 곳, 업무를 처리하는 곳, 비지니스(Business)단
@Service
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
public class BoardService_imple implements BoardService {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
	private final BoardDAO dao;
	private final FileManager fileManager;

	// 파일첨부가 없는 글쓰기
	@Override
	public int add(BoardDTO boardDto) {
		
		/*
		   글쓰기가 원글쓰기인지 아니면 답변글쓰기인지를 구분하여 
 		   tbl_board 테이블에 insert 를 해주어야 한다.
 		   원글쓰기 이라면 tbl_board 테이블의 groupno 컬럼의 값은 
 		   groupno 컬럼의 최대값(max)+1 로 해서 insert 해야하고,
 		   답변글쓰기 이라면 넘겨받은 값(boardDto)을 그대로 insert 해주어야 한다. 
		*/
		
		// == 원글쓰기인지, 답변글쓰기인지 구분하기 시작 == //
		if("".equals(boardDto.getFk_seq())) {
			// 원글쓰기인 경우
			// groupno 컬럼의 값은 groupno 컬럼의 최대값(max)+1 로 해야 한다.
			int groupno = dao.getGroupnoMax()+1;
			boardDto.setGroupno(String.valueOf(groupno));
		}
		// == 원글쓰기인지, 답변글쓰기인지 구분하기 끝 == //
		
		int n = dao.add(boardDto);
		return n;
	}

	
	// 파일첨부가 있는 글쓰기
	@Override
	public int add_withFile(BoardDTO boardDto) {
		
		/*
		   글쓰기가 원글쓰기인지 아니면 답변글쓰기인지를 구분하여 
		   tbl_board 테이블에 insert 를 해주어야 한다.
		   원글쓰기 이라면 tbl_board 테이블의 groupno 컬럼의 값은 
		   groupno 컬럼의 최대값(max)+1 로 해서 insert 해야하고,
		   답변글쓰기 이라면 넘겨받은 값(boardDto)을 그대로 insert 해주어야 한다. 
		*/
		
		// == 원글쓰기인지, 답변글쓰기인지 구분하기 시작 == //
		if("".equals(boardDto.getFk_seq())) {
			// 원글쓰기인 경우
			// groupno 컬럼의 값은 groupno 컬럼의 최대값(max)+1 로 해야 한다.
			int groupno = dao.getGroupnoMax()+1;
			boardDto.setGroupno(String.valueOf(groupno));
		}
		// == 원글쓰기인지, 답변글쓰기인지 구분하기 끝 == //
		
		int n = dao.add_withFile(boardDto); // 첨부파일이 있는 글쓰기
		return n;
	}
	
	
	// 페이징 처리를 안한 검색어가 없는 전체 글목록 보여주기 
	@Override
	public List<BoardDTO> boardListNoSearch() {
		List<BoardDTO> boardList = dao.boardListNoSearch();
		return boardList;
	}

	// 글 조회수 증가와 함께 글 1개를 조회해오는 것
	@Override
	public BoardDTO getView(Map<String, String> paraMap) {
		
		BoardDTO boardDto = dao.getView(paraMap); // 글 1개 조회하기 
		
		String login_userid = paraMap.get("login_userid");
		// paraMap.get("login_userid") 은 로그인을 한 상태이라면 로그인한 사용자의 userid 이고,
		// 로그인을 하지 않은 상태이라면 paraMap.get("login_userid") 은 null 이다.
 		
		if(login_userid != null &&
		   !login_userid.equals(boardDto.getFk_userid()) ) {
			// 글조회수 증가는 로그인을 한 상태에서 다른 사람의 글을 읽을때만 증가하도록 한다.
			
			int n = dao.increase_readCount(paraMap.get("seq")); // 글조회수 1증가 하기  
			
			if(n==1) {
				boardDto.setReadCount( String.valueOf((Integer.parseInt(boardDto.getReadCount()) + 1)) );	  
			}
		}
		
		return boardDto;
	}

	
	// 글 조회수 증가는 없고, 단순히 글1개만 조회를 해오는 것
	@Override
	public BoardDTO getView_no_increase_readCount(Map<String, String> paraMap) {
		BoardDTO boardDto = dao.getView(paraMap); // 글 1개 조회하기
		return boardDto;
	}

	
	// === 검색어 입력시 자동글 완성하기 4 === //
	@Override
	public List<String> wordSearchShow(Map<String, String> paraMap) {
		List<String> wordList = dao.wordSearchShow(paraMap);
		return wordList;
	}

	// 페이징 처리를 안한 검색어가 있는 전체 글목록 보여주기
	@Override
	public List<BoardDTO> boardListSearch(Map<String, String> paraMap) {
		List<BoardDTO> boardList = dao.boardListSearch(paraMap);
		return boardList;
	}

	// 총 게시물 건수(totalCount) 구하기 ==> 검색이 있을 때와 검색이 없을때로 나뉜다.
	@Override
	public int getTotalCount(Map<String, String> paraMap) {
		int totalCount = dao.getTotalCount(paraMap);
		return totalCount;
	}

	// 글목록 가져오기(페이징 처리했으며, 검색어가 있는 것 또는 검색어가 없는 것 모두 포함한 것이다.)
	@Override
	public List<BoardDTO> boardListSearch_withPaging(Map<String, String> paraMap) {
		List<BoardDTO> boardList = dao.boardListSearch_withPaging(paraMap);
		return boardList;
	}

	
	// 댓글쓰기(Transaction 처리)
	// tbl_comment 테이블에 insert 된 다음에 
	// 회원의 포인트를 50점을 증가하도록 한다.
	// 즉, 2개이상의 DML 처리를 해야하므로 Transaction 처리를 해야 한다.
	// >>>>> 트랜잭션처리를 해야할 메소드에 @Transactional 어노테이션을 설정하면 된다. 
	// rollbackFor={Throwable.class} 은 롤백을 해야할 범위를 말하는데 Throwable.class 은 error 및 exception 을 포함한 최상위 루트이다. 즉, 해당 메소드 실행시 발생하는 모든 error 및 exception 에 대해서 롤백을 하겠다는 말이다. 
	@Override
	@Transactional(value="transactionManager_mymvc_user", propagation=Propagation.REQUIRED, isolation=Isolation.READ_COMMITTED, rollbackFor= {Throwable.class})
	public int addComment(CommentDTO commentDTO) throws Throwable { 
		
		int n=0, result=0;
		
		n = dao.addComment(commentDTO); // 댓글쓰기(tbl_comment 테이블에 insert)
	//	System.out.println("~~~ 확인용 n : " + n);
		
		if(n==1) {
			
			Map<String, String> paraMap = new HashMap<>();
			paraMap.put("userid", commentDTO.getFk_userid());
			paraMap.put("point", "50");
			
			result = dao.updateMemberPoint(paraMap); // tbl_member 테이블의 point 컬럼의 값을 50점을 증가(update) 
         //	System.out.println("~~~ 확인용 result : " + result);	
		}
		
		return result;
	}

	
	// 원게시물에 딸린 댓글들을 페이징 처리해서 조회해오기 (Ajax로 처리) 
	@Override
	public List<CommentDTO> getCommentList(Map<String, String> paraMap) {
		List<CommentDTO> commentList = dao.getCommentList(paraMap);
		return commentList;
	}

	
	// 1개글 삭제할 때 먼저 사진이미지파일명 및 첨부파일명을 알아오기 위한 것
	@Override
	public Map<String, String> getView_delete(String seq) {
		Map<String, String> boardMap = dao.getView_delete(seq);
		return boardMap;
	}
	
	// 글 1개 삭제하기
	// 첨부파일 및 사진이미지가 있는 경우라면 파일도 삭제하면서 table 의 행도 delete 한다.
	@Override
	public int del(Map<String, String> paraMap) {
		
		int n = dao.del(paraMap.get("seq")); // 테이블에서 행삭제하기
		
		// === 첨부파일 및 사진이미지 파일 삭제하기 시작 === //
		if(n==1) {
			
			String filepath = paraMap.get("filepath"); // 삭제해야할 첨부파일이 저장된 경로
			String filename = paraMap.get("filename"); // 삭제해야할 첨부파명
			
			if(filename != null && !"".equals(filename)) {
				try {
					fileManager.doFileDelete(filename, filepath);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
			
			// ========================================================= //
			// 글내용에 사진이미지가 들어가 있는 경우라면 사진이미지 파일도 삭제해야 한다.
			String photofilename = paraMap.get("photofilename");
			
			if(photofilename != null) {
				
				String photo_upload_path = paraMap.get("photo_upload_path");
				
				if(photofilename.contains("/")) {
					// 사진이미지가 2개 이상 존재하는 경우 
					
					String[] arr_photofilename = photofilename.split("[/]");
					
					for(int i=0; i<arr_photofilename.length; i++) {
						try {
							fileManager.doFileDelete(arr_photofilename[i], photo_upload_path); 
						} catch (Exception e) {
							e.printStackTrace();
						}
					}// end of for-----------------
					
				}
				else {
					// 사진이미지가 1개만 존재하는 경우 
					try {
						fileManager.doFileDelete(photofilename, photo_upload_path);
					} catch (Exception e) {
						e.printStackTrace();
					}
				}
				
			}
		}
		// === 첨부파일 및 사진이미지 파일 삭제하기 끝 === //
		
		return n;
	}

	// 글 1개 수정하기
	@Override
	public int edit(BoardDTO boardDto) {
		
		int n = dao.edit(boardDto);
		return n;
	}

	// 댓글 삭제 
	@Override
	public int deleteComment(String seq) {

        int n = dao.deleteComment(seq);    
		return n;
	}

	// 댓글 수정
	@Override
	public int updateComment(Map<String, String> paraMap) {
		
		int n = dao.updateComment(paraMap);    
		return n;
	}

	
	// 댓글에 딸린 댓글들을 조회해오기 (댓글의 답글 즉, 대댓글 읽어오기) 
	@Override
	public List<Map<String, String>> ddCommentList(String parentSeq) {
		List<Map<String, String>> ddCommentList = dao.ddCommentList(parentSeq);
		return ddCommentList;
	}

	
	// 페이징 처리시 보여주는 순번을 나타내기 위한 것임.
	@Override
	public int getCommentTotalCount(String boardSeq) {
		int totalCount = dao.getCommentTotalCount(boardSeq);
		return totalCount;
	}


	// 파일첨부가 되어진 댓글 1개에서 서버에 업로드 되어진 파일명과 오리지널파일명을 조회해주는 것
	@Override
	public CommentDTO getCommentOne(String seq) {
		CommentDTO commentDto = dao.getCommentOne(seq);
		return commentDto;
	}


	// CommonAOP 클래스에서 사용하는 것으로 특정 회원에게 특정 점수만큼 포인트를 증가하기 위한 것
	@Override
	public void pointPlus(Map<String, String> paraMap) {
		dao.pointPlus(paraMap);
	}


	
	
	
}






