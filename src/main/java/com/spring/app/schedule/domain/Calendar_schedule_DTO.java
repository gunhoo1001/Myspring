package com.spring.app.schedule.domain;

import lombok.Getter;
import lombok.Setter;

// == Lombok 라이브러리에서 제공하는 어노테이션 == 
@Getter                  // private 으로 설정된 필드 변수를 외부에서 접근하여 사용하도록 getter()메소드를 만들어 주는 것.
@Setter                  // private 으로 설정된 필드 변수를 외부에서 접근하여 수정하도록 setter()메소드를 만들어 주는 것.
// @ToString                // 객체를 문자열로 표현할 때 사용
// @RequiredArgsConstructor // final 이거나 @NonNull이 붙은 필드만 포함하는 생성자를 자동으로 생성해준다.
// @AllArgsConstructor      // 모든 필드 값을 파라미터로 받는 생성자를 만들어주는 것
// @NoArgsConstructor       // 파라미터가 없는 기본생성자를 만들어주는 것
// @Data                    // lombok 에서 사용하는 @Data 어노테이션은 @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor 를 모두 합쳐놓은 종합선물세트인 것이다.
public class Calendar_schedule_DTO {

	private String scheduleno;    // 일정관리 번호
	private String startdate;     // 시작일자
	private String enddate;       // 종료일자
	private String subject;       // 제목
	private String color;         // 색상
	private String place;         // 장소
	private String joinuser;      // 공유자	
	private String content;       // 내용	
	private String fk_smcatgono;  // 캘린더 소분류 번호
	private String fk_lgcatgono;  // 캘린더 대분류 번호
	private String fk_userid;     // 캘린더 일정 작성자 유저아이디
	
}
