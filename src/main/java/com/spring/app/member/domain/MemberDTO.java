package com.spring.app.member.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import lombok.AccessLevel;

//== Lombok 라이브러리에서 제공하는 어노테이션 == 
@Getter                    // private 으로 설정된 필드 변수를 외부에서 접근하여 사용하도록 getter()메소드를 만들어 주는 것.
@Setter                    // private 으로 설정된 필드 변수를 외부에서 접근하여 수정하도록 setter()메소드를 만들어 주는 것.
// @ToString                // 객체를 문자열로 표현할 때 사용
// @RequiredArgsConstructor // final 이거나 @NonNull이 붙은 필드만 포함하는 생성자를 자동으로 생성해준다.
// @AllArgsConstructor      // 모든 필드 값을 파라미터로 받는 생성자를 만들어주는 것
// @NoArgsConstructor       // 파라미터가 없는 기본생성자를 만들어주는 것
// @Data                    // lombok 에서 사용하는 @Data 어노테이션은 @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor 를 모두 합쳐놓은 종합선물세트인 것이다.
public class MemberDTO {
		
	/*
		// userid 필드에 대해서 getter, setter 를 생성하지 않으려면 아래와 같이 한다. 
		@Getter(AccessLevel.NONE)  // 먼저 import lombok.AccessLevel; 해야 함.
	    @Setter(AccessLevel.NONE)
		private String userid;  
	*/	
	
	/*
		MemberDTO 클래스 위에 @Getter @Setter 를 삭제하고 특정 필드 userid 에 대해서만 getter, setter 를 생성하고자 할 때 아래와 같이 함.           
	
		@Getter @Setter
	    private String userid;
	*/
	    
	    private String userid;             // 회원아이디
		private String pwd;                // 비밀번호 (SHA-256 암호화 대상)
		private String name;               // 회원명
		private String email;              // 이메일 (AES-256 암호화/복호화 대상)
		private String mobile;             // 연락처 (AES-256 암호화/복호화 대상) 
		private String postcode;           // 우편번호
		private String address;            // 주소
		private String detailaddress;      // 상세주소
		private String extraaddress;       // 참고항목
		private String gender;             // 성별   남자:1  / 여자:2
		private String birthday;           // 생년월일   
		private int coin;                  // 코인액
		private int point;                 // 포인트 
		private String registerday;        // 가입일자 
		private String lastpwdchangedate;  // 마지막으로 암호를 변경한 날짜  
		private int status;                // 회원탈퇴유무   1: 사용가능(가입중) / 0:사용불능(탈퇴) 
		private int idle;                  // 휴면유무      0 : 활동중  /  1 : 휴면중	
		
		// only select 용 
		private boolean requirePwdChange = false;
		// 마지막으로 암호를 변경한 날짜가 현재시각으로 부터 3개월이 지났으면 true
		// 마지막으로 암호를 변경한 날짜가 현재시각으로 부터 3개월이 지나지 않았으면 false
	    
		private int pwdchangegap;          // select 용. 지금으로 부터 마지막으로 암호를 변경한지가 몇개월인지 알려주는 개월수(3개월 동안 암호를 변경 안 했을시 암호를 변경하라는 메시지를 보여주기 위함)
		private int lastlogingap;          // select 용. 지금으로 부터 마지막으로 로그인한지가 몇개월인지 알려주는 개월수(12개월 동안 로그인을 안 했을 경우 해당 로그인 계정을 비활성화 시키려고 함)  
	
		private int gradelevel;            // gradelevel 컬럼의 값이 10 인 직원들만 답변글쓰기가 가능함.
		
}
