package com.spring.app.security.domain;

import java.util.List;

import lombok.Data;

/* ===== (#스프링시큐리티03) ===== */
// == Lombok 라이브러리에서 제공하는 어노테이션 == 
// @Getter                   // private 으로 설정된 필드 변수를 외부에서 접근하여 사용하도록 getter()메소드를 만들어 주는 것.
// @Setter                   // private 으로 설정된 필드 변수를 외부에서 접근하여 수정하도록 setter()메소드를 만들어 주는 것.
// @ToString                 // 객체를 문자열로 표현할 때 사용
// @RequiredArgsConstructor  // final 이거나 @NonNull이 붙은 필드만 포함하는 생성자를 자동으로 생성해준다.
// @AllArgsConstructor       // 모든 필드 값을 파라미터로 받는 생성자를 만들어주는 것
// @NoArgsConstructor        // 파라미터가 없는 기본생성자를 만들어주는 것
@Data                        // lombok 에서 사용하는 @Data 어노테이션은 @Getter, @Setter, @ToString, @EqualsAndHashCode, @RequiredArgsConstructor 를 모두 합쳐놓은 종합선물세트인 것이다.
public class SecurityMemberDTO {
 /* 먼저 오라클에서 
    회원 테이블(인증 테이블)인 tbl_member_security 테이블과 
    어쏘러티(권한, 역할) 테이블인 tbl_authorities 테이블을 만들어야 한다. */ 
	
 //	private String username;           // 회원아이디
	private String memberid;           // 회원아이디

 //	private String password;           // 비밀번호 (Spring Security 에서 제공해주는 SHA-256 암호화를 사용하는 대상) 
	private String passwd;             // 비밀번호 (Spring Security 에서 제공해주는 SHA-256 암호화를 사용하는 대상) 

	private String enabled;            // !!! Spring Security 에서는 enabled 컬럼의 값이 1이어야만 회원이 존재하는것으로 인식한다. 반드시 enabled 컬럼이 존재해야만 한다.!!!  
 
	private String name;               // 회원명
	private String birthday;           // 생년월일
	private String email;              // 이메일 (AES-256 암호화/복호화 대상) 
	private String hp1;                // DB 컬럼명이 아님 
	private String hp2;                // DB 컬럼명이 아님
	private String hp3;                // DB 컬럼명이 아님 
	private String mobile;             // 연락처 (AES-256 암호화/복호화 대상) 
	private String postcode;           // 우편번호 
	private String address;            // 주소      
	private String detail_address;     // 상세주소   
	private String extra_address;      // 참고항목   
	private String registerday;        // 가입일자 
	private String modify_date;        // 회원정보수정일자 
	private String last_login_date;    // 마지막으로 로그인한 날짜
 
	private List<String> authorities;  // 권한
	
}
