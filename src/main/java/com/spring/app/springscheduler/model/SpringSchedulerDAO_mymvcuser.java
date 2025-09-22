package com.spring.app.springscheduler.model;

import java.util.List;
import java.util.Map;

public interface SpringSchedulerDAO_mymvcuser {

	// === 스프링스케줄러 (email을 수신할 대상 알아오기) === 
	List<Map<String, String>> getReservationList();

	// e메일을 발송한 행은 발송했다는 표시해주기 
	void updateMailSendCheck(String[] arr_reservationSeq);

	
}
