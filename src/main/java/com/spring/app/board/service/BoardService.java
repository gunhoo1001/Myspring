package com.spring.app.board.service;

import java.util.List;
import java.util.Map;

import com.spring.app.board.domain.BoardDTO;
import com.spring.app.board.domain.CommentDTO;

public interface BoardService {

	// 파일첨부가 없는 글쓰기
	int add(BoardDTO boardDto);
	
	// 파일첨부가 있는 글쓰기
    int add_withFile(BoardDTO boardDto);

	// 페이징 처리를 안한 검색어가 없는 전체 글목록 보여주기 
	List<BoardDTO> boardListNoSearch();

	// 글 조회수 증가와 함께 글 1개를 조회해오는 것 
	BoardDTO getView(Map<String, String> paraMap);

	// 글 조회수 증가는 없고, 단순히 글1개만 조회를 해오는 것
	BoardDTO getView_no_increase_readCount(Map<String, String> paraMap);

	// === 검색어 입력시 자동글 완성하기 === //
	List<String> wordSearchShow(Map<String, String> paraMap);

	// 페이징 처리를 안한 검색어가 있는 전체 글목록 보여주기
	List<BoardDTO> boardListSearch(Map<String, String> paraMap);

	// 총 게시물 건수(totalCount) 구하기 ==> 검색이 있을 때와 검색이 없을때로 나뉜다.
	int getTotalCount(Map<String, String> paraMap);

	// 글목록 가져오기(페이징 처리했으며, 검색어가 있는 것 또는 검색어가 없는 것 모두 포함한 것이다.) 
	List<BoardDTO> boardListSearch_withPaging(Map<String, String> paraMap);

	// 댓글쓰기(Transaction 처리)
	int addComment(CommentDTO commentDTO) throws Throwable;

	// 원게시물에 딸린 댓글들을 페이징 처리해서 조회해오기 (Ajax로 처리) 
	List<CommentDTO> getCommentList(Map<String, String> paraMap);

	// 글 1개 삭제하기
	Map<String, String> getView_delete(String seq); // 1개글 삭제할 때 먼저 사진이미지파일명 및 첨부파일명을 알아오기 위한 것 
	int del(Map<String, String> paraMap);           // 첨부파일 및 사진이미지가 있는 경우라면 파일도 삭제하면서 table 의 행도 delete 한다. 

	// 글 1개 수정하기
	int edit(BoardDTO boardDto);

	// 댓글 삭제 
	int deleteComment(String seq);

	// 댓글 수정
	int updateComment(Map<String, String> paraMap);

	// 댓글에 딸린 댓글들을 조회해오기 (댓글의 답글 즉, 대댓글 읽어오기) 
	List<Map<String, String>> ddCommentList(String parentSeq);

	// 페이징 처리시 보여주는 순번을 나타내기 위한 것임.
	int getCommentTotalCount(String string);

	// 파일첨부가 되어진 댓글 1개에서 서버에 업로드 되어진 파일명과 오리지널파일명을 조회해주는 것 
	CommentDTO getCommentOne(String seq);

	// CommonAOP 클래스에서 사용하는 것으로 특정 회원에게 특정 점수만큼 포인트를 증가하기 위한 것
	void pointPlus(Map<String, String> paraMap);
		
}







