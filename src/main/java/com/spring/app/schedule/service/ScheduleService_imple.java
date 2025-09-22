package com.spring.app.schedule.service;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.spring.app.member.domain.MemberDTO;
import com.spring.app.schedule.domain.Calendar_schedule_DTO;
import com.spring.app.schedule.domain.Calendar_small_category_DTO;
import com.spring.app.schedule.model.ScheduleDAO;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다. 
public class ScheduleService_imple implements ScheduleService {

  /*
	@Autowired  // Type에 따라 알아서 Bean 을 주입해준다.
	private ScheduleDAO dao;
  */
	
  /*	
	private final ScheduleDAO dao;
	
	public ScheduleService_imple(ScheduleDAO dao) {
		this.dao = dao;
	}
  */	
	private final ScheduleDAO dao;
		
	// 사내 캘린더에 캘린더 소분류 추가하기
	@Override
	public int addComCalendar(Map<String, String> paraMap) throws Throwable {
		
		int n=0;
		String com_smcatgoname = paraMap.get("com_smcatgoname");
		
		// 사내 캘린더에 캘린더 소분류 명 존재 여부 알아오기
		int m = dao.existComCalendar(com_smcatgoname);
		
		if(m==0) {
			n = dao.addComCalendar(paraMap);
		}
		
		return n;
	}

	
	// 내 캘린더에 캘린더 소분류 추가하기
	@Override
	public int addMyCalendar(Map<String, String> paraMap) throws Throwable {
		
		int n=0;
		
		// 내 캘린더에 캘린더 소분류 명 존재 여부 알아오기
		int m = dao.existMyCalendar(paraMap);
		
		if(m==0) {
			n = dao.addMyCalendar(paraMap);
		}
		
		return n;
	}


	// 사내 캘린더에서 사내캘린더 소분류  보여주기 
	@Override
	public List<Calendar_small_category_DTO> showCompanyCalendar() {
		List<Calendar_small_category_DTO> calendar_small_category_VO_CompanyList = dao.showCompanyCalendar(); 
		return calendar_small_category_VO_CompanyList;
	}


	// 내 캘린더에서 내캘린더 소분류  보여주기
	@Override
	public List<Calendar_small_category_DTO> showMyCalendar(String fk_userid) {
		List<Calendar_small_category_DTO> calendar_small_category_VO_MyList = dao.showMyCalendar(fk_userid); 
		return calendar_small_category_VO_MyList;
	}


	// 일정 등록시 내캘린더,사내캘린더 선택에 따른 서브캘린더 종류를 알아오기 
	@Override
	public List<Calendar_small_category_DTO> selectSmallCategory(Map<String, String> paraMap) {
		List<Calendar_small_category_DTO> small_category_VOList = dao.selectSmallCategory(paraMap);
		return small_category_VOList;
	}


	// 공유자를 찾기 위한 특정글자가 들어간 회원명단 불러오기 
	@Override
	public List<MemberDTO> searchJoinUserList(String joinUserName) {
		List<MemberDTO> joinUserList = dao.searchJoinUserList(joinUserName);
		return joinUserList;
	}


	// 일정 등록하기
	@Override
	public int registerSchedule_end(Map<String, String> paraMap) throws Throwable {
		int n = dao.registerSchedule_end(paraMap);
		return n;
	}


	// 등록된 일정 가져오기
	@Override
	public List<Calendar_schedule_DTO> selectSchedule(String fk_userid) {
		List<Calendar_schedule_DTO> scheduleList = dao.selectSchedule(fk_userid);
		return scheduleList;
	}


	// 일정 상세 보기 
	@Override
	public Map<String,String> detailSchedule(String scheduleno) {
		Map<String,String> map = dao.detailSchedule(scheduleno);
		return map;
	}


	// 일정삭제하기 
	@Override
	public int deleteSchedule(String scheduleno) throws Throwable {
		int n = dao.deleteSchedule(scheduleno);
		return n;
	}


	// 일정수정하기
	@Override
	public int editSchedule_end(Calendar_schedule_DTO svo) throws Throwable {
		int n = dao.editSchedule_end(svo);
		return n;
	}


	// (사내캘린더 또는 내캘린더)속의  소분류 카테고리인 서브캘린더 삭제하기 
	@Override
	public int deleteSubCalendar(String smcatgono) throws Throwable {
		int n = dao.deleteSubCalendar(smcatgono);
		return n;
	}


	// (사내캘린더 또는 내캘린더)속의 소분류 카테고리인 서브캘린더 수정하기 
	@Override
	public int editCalendar(Map<String, String> paraMap) throws Throwable {
		int n = 0;
		
		int m = dao.existsCalendar(paraMap); 
		// 수정된 (사내캘린더 또는 내캘린더)속의 소분류 카테고리명이 이미 해당 사용자가 만든 소분류 카테고리명으로 존재하는지 유무 알아오기  
		
		if(m==0) {
			n = dao.editCalendar(paraMap);	
		}
		
		return n;
	}


	// 총 일정 검색 건수(totalCount)
	@Override
	public int getTotalCount(Map<String, String> paraMap) {
		int n = dao.getTotalCount(paraMap);
		return n;
	}


	// 페이징 처리한 캘린더 가져오기(검색어가 없다라도 날짜범위 검색은 항시 포함된 것임)
	@Override
	public List<Map<String,String>> scheduleListSearchWithPaging(Map<String, String> paraMap) {
		List<Map<String,String>> scheduleList = dao.scheduleListSearchWithPaging(paraMap);
		return scheduleList;
	}
	
	
	
	
}
