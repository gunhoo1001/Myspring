package com.spring.app.board.model;

import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Repository;

import com.spring.app.board.domain.BoardDTO;
import com.spring.app.board.domain.CommentDTO;

import lombok.RequiredArgsConstructor;

// === Repository(DAO) 선언 ===
@Repository
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
public class BoardDAO_imple implements BoardDAO {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
	@Qualifier("sqlsession")
	private final SqlSessionTemplate sql;

	// 파일첨부가 없는 글쓰기
	@Override
	public int add(BoardDTO boardDto) {
		int n = sql.insert("board.add", boardDto);
		return n;
	}
	
	// 첨부파일이 있는 글쓰기
	@Override
	public int add_withFile(BoardDTO boardDto) {
		int n = sql.insert("board.add_withFile", boardDto);
		return n;
	} 

	// 페이징 처리를 안한 검색어가 없는 전체 글목록 보여주기 
	@Override
	public List<BoardDTO> boardListNoSearch() {
		List<BoardDTO> boardList = sql.selectList("board.boardListNoSearch");
		return boardList;
	}

	// 글 1개 조회하기
	@Override
	public BoardDTO getView(Map<String, String> paraMap) {
		BoardDTO boardDto = sql.selectOne("board.getView", paraMap);
		return boardDto;
	}

	// 글조회수 1증가 하기 
	@Override
	public int increase_readCount(String seq) {
		int n = sql.update("board.increase_readCount", seq);
		return n;
	}

	// === 검색어 입력시 자동글 완성하기 5 === //
	@Override
	public List<String> wordSearchShow(Map<String, String> paraMap) {
		List<String> wordList = sql.selectList("board.wordSearchShow", paraMap);
		return wordList;
	}

	// 페이징 처리를 안한 검색어가 있는 전체 글목록 보여주기 
	@Override
	public List<BoardDTO> boardListSearch(Map<String, String> paraMap) {
		List<BoardDTO> boardList = sql.selectList("board.boardListSearch", paraMap);
		return boardList;
	}

	// 총 게시물 건수(totalCount) 구하기 ==> 검색이 있을 때와 검색이 없을때로 나뉜다.
	@Override
	public int getTotalCount(Map<String, String> paraMap) {
		int totalCount = sql.selectOne("board.getTotalCount", paraMap);
		return totalCount;
	}

	// 글목록 가져오기(페이징 처리했으며, 검색어가 있는 것 또는 검색어가 없는 것 모두 포함한 것이다.)
	@Override
	public List<BoardDTO> boardListSearch_withPaging(Map<String, String> paraMap) {
		List<BoardDTO> boardList = sql.selectList("board.boardListSearch_withPaging", paraMap);
		return boardList;
	}

	
	// ====================================================== //
	// 댓글쓰기(tbl_comment 테이블에 insert)
	@Override
	public int addComment(CommentDTO commentDTO) {
		int n = sql.insert("board.addComment", commentDTO);
		return n;
	}

	// tbl_member 테이블의 point 컬럼의 값을 50점을 증가(update)
	@Override
	public int updateMemberPoint(Map<String, String> paraMap) {
		int n = sql.update("board.updateMemberPoint", paraMap);
		return n;
	}
	// ====================================================== //
	
	
	// 원게시물에 딸린 댓글들을 페이징 처리해서 조회해오기 (Ajax로 처리)
	@Override
	public List<CommentDTO> getCommentList(Map<String, String> paraMap) {
		List<CommentDTO> commentList = sql.selectList("board.getCommentList", paraMap);
		return commentList;
	}

	
	// 1개글 삭제할 때 먼저 사진이미지파일명 및 첨부파일명을 알아오기 위한 것
	@Override
	public Map<String, String> getView_delete(String seq) {
		Map<String, String> boardMap = sql.selectOne("board.getView_delete", seq);
		return boardMap;
	}
	
	// 글 1개 삭제하기
	@Override
	public int del(String seq) {
		int n = sql.delete("board.del", seq);
		return n;
	}

	// 글 1개 수정하기
	@Override
	public int edit(BoardDTO boardDto) {
		int n = sql.update("board.edit", boardDto);
		return n;
	}

	// 댓글 삭제
	@Override
	public int deleteComment(String seq) {
		int n = sql.delete("board.deleteComment", seq);
		return n;
	}

	// 댓글 수정
	@Override
	public int updateComment(Map<String, String> paraMap) {
		int n = sql.update("board.updateComment", paraMap);
		return n;
	}

	// 댓글에 딸린 댓글들을 조회해오기 (댓글의 답글 즉, 대댓글 읽어오기)
	@Override
	public List<Map<String, String>> ddCommentList(String parentSeq) {
		List<Map<String, String>> ddCommentList = sql.selectList("board.ddCommentList", parentSeq);
		return ddCommentList;
	}

	
	// 페이징 처리시 보여주는 순번을 나타내기 위한 것임.
	@Override
	public int getCommentTotalCount(String boardSeq) {
		int totalCount = sql.selectOne("board.getCommentTotalCount", boardSeq);
		return totalCount;
	}

	
	// tbl_board 테이블에서 groupno 컬럼의 최대값 알아오기
	@Override
	public int getGroupnoMax() {
		int groupnoMax = sql.selectOne("board.getGroupnoMax");
		return groupnoMax;
	}

	
	// 파일첨부가 되어진 댓글 1개에서 서버에 업로드 되어진 파일명과 오리지널파일명을 조회해주는 것
	@Override
	public CommentDTO getCommentOne(String seq) {
		CommentDTO commentDto = sql.selectOne("board.getCommentOne", seq);
		return commentDto;
	}

	
	// CommonAOP 클래스에서 사용하는 것으로 특정 회원에게 특정 점수만큼 포인트를 증가하기 위한 것
	@Override
	public void pointPlus(Map<String, String> paraMap) {
		sql.update("board.pointPlus", paraMap);
	}
	
	
}






