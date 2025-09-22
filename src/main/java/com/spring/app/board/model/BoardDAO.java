package com.spring.app.board.model;

import java.util.List;
import java.util.Map;

import com.spring.app.board.domain.BoardDTO;
import com.spring.app.board.domain.CommentDTO;

public interface BoardDAO {

	// 파일첨부가 없는 글쓰기
	int add(BoardDTO boardDto);
	
	// 첨부파일이 있는 글쓰기
	int add_withFile(BoardDTO boardDto);

	// 페이징 처리를 안한 검색어가 없는 전체 글목록 보여주기 
	List<BoardDTO> boardListNoSearch();

	// 글 1개 조회하기
	BoardDTO getView(Map<String, String> paraMap);

	// 글조회수 1증가 하기 
	int increase_readCount(String string);

	// 검색어 입력시 자동글 완성하기 
	List<String> wordSearchShow(Map<String, String> paraMap);

	// 페이징 처리를 안한 검색어가 있는 전체 글목록 보여주기 
	List<BoardDTO> boardListSearch(Map<String, String> paraMap);

	// 총 게시물 건수(totalCount) 구하기 ==> 검색이 있을 때와 검색이 없을때로 나뉜다.
	int getTotalCount(Map<String, String> paraMap);

	// 글목록 가져오기(페이징 처리했으며, 검색어가 있는 것 또는 검색어가 없는 것 모두 포함한 것이다.) 
	List<BoardDTO> boardListSearch_withPaging(Map<String, String> paraMap);

	// ===================================================================== //
	int addComment(CommentDTO commentDTO); // 댓글쓰기(tbl_comment 테이블에 insert)
	int updateMemberPoint(Map<String, String> paraMap); // tbl_member 테이블의 point 컬럼의 값을 50점을 증가(update)
	// ===================================================================== //

	// 원게시물에 딸린 댓글들을 페이징 처리해서 조회해오기 (Ajax로 처리)
	List<CommentDTO> getCommentList(Map<String, String> paraMap);

	// 1개글 삭제할 때 먼저 사진이미지파일명 및 첨부파일명을 알아오기 위한 것
	Map<String, String> getView_delete(String seq);
	
	// 글 1개 삭제하기 
	int del(String seq);

	// 글 1개 수정하기
	int edit(BoardDTO boardDto);

	// 댓글 삭제 
	int deleteComment(String seq);

	// 댓글 수정 
	int updateComment(Map<String, String> paraMap);

	// 댓글에 딸린 댓글들을 조회해오기 (댓글의 답글 즉, 대댓글 읽어오기)
	List<Map<String, String>> ddCommentList(String parentSeq);

	// 페이징 처리시 보여주는 순번을 나타내기 위한 것임.
	int getCommentTotalCount(String boardSeq);

	// tbl_board 테이블에서 groupno 컬럼의 최대값 알아오기
	int getGroupnoMax();

	// 파일첨부가 되어진 댓글 1개에서 서버에 업로드 되어진 파일명과 오리지널파일명을 조회해주는 것 
	CommentDTO getCommentOne(String seq);

	// CommonAOP 클래스에서 사용하는 것으로 특정 회원에게 특정 점수만큼 포인트를 증가하기 위한 것
	void pointPlus(Map<String, String> paraMap);
	

}











