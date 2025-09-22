package com.spring.app.springscheduler.service;

public interface SpringSechedulerService {

	// === 먼저 com.spring.app.MyspringApplication 에 가서 @EnableScheduling 을 해주어야 한다. ===
	
	// === Spring Scheduler(스프링 스케줄러) 연습 (매 1분 마다 DB에 insert 하기) ===
	// !!<주의>!! 스프링 스케줄러로 사용되는 메소드는 반드시 리턴타입은 void 이어야 하고, 파라미터가 없어야 한다.!!!! 
	void testSchedulerInsert();
	
	
	// === Spring Scheduler 를 사용하여 email 발송하기 === 
    // <주의> 스케줄러로 사용되어지는 메소드는 반드시 리턴타입은 void 이어야 하고, 파라미터가 없어야 한다.!!!!
    // 매일 새벽 4시 마다 고객이 예약한 2일전에 고객에게 예약이 있다는 e메일을 자동 발송 하도록 하는 예제를 만들어 본다. 
    // 고객들의 email 주소는 List<String(e메일주소)> 으로 만들면 된다.
    // 또는 e메일 자동 발송 대신에 휴대폰 문자를 자동 발송하는 것도 가능하다.  	
    void reservationEmailSending() throws Exception;
	
}
