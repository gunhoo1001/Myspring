package com.spring.app.springscheduler.model;

import java.util.Map;

import org.apache.ibatis.annotations.Mapper;
import org.springframework.beans.factory.annotation.Qualifier;

@Mapper 
@Qualifier("springSchedulerDAO_hr")
public interface SpringSchedulerDAO_hr {

	// === 스프링스케줄러 연습(매 1분 마다 insert) ===
	void testInsert(Map<String, String> paraMap);

	
}
