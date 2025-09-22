package com.spring.app.springscheduler.model;

import java.util.List;
import java.util.Map;

import org.mybatis.spring.SqlSessionTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
@Qualifier("springSchedulerDAO_mymvcuser_imple")
@Primary
public class SpringSchedulerDAO_mymvcuser_imple implements SpringSchedulerDAO_mymvcuser {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
	@Qualifier("sqlsession")
	private final SqlSessionTemplate sql; 
	
	
	// === 스프링스케줄러 (email을 수신할 대상 알아오기) === 
	@Override
	public List<Map<String, String>> getReservationList() {
		List<Map<String, String>> reservationList = sql.selectList("springScheduler_mymvcuser.getReservationList");
		return reservationList;
	}


	// e메일을 발송한 행은 발송했다는 표시해주기 
	@Override
	public void updateMailSendCheck(String[] arr_reservationSeq) {
		sql.update("springScheduler_mymvcuser.updateMailSendCheck", arr_reservationSeq);
	}

}
