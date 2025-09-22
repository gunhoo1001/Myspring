--------- **** spring 기초 **** --------

show user;
-- USER이(가) "MYMVC_USER"입니다.

create table spring_test
(no        number
,name      varchar2(100)
,writeday  date default sysdate
);
-- Table SPRING_TEST이(가) 생성되었습니다.

select no, name, to_char(writeday, 'yyyy-mm-dd hh24:mi:ss') AS writeday
from spring_test
order by writeday desc;


-----------------------------------------------------------------------------------

show user;
-- USER이(가) "HR"입니다.

create table spring_exam
(no        number
,name      varchar2(100)
,address   Nvarchar2(100)
,writeday  date default sysdate
);
-- Table SPRING_EXAM이(가) 생성되었습니다.

select no, name, address, to_char(writeday, 'yyyy-mm-dd hh24:mi:ss') AS writeday
from spring_exam
order by writeday desc;


----------------------------------------------------------------------------------------

show user;
-- USER이(가) "MYMVC_USER"입니다.

insert into spring_test(no, name, writeday)
values(102, '김태희', default);

insert into spring_test(no, name, writeday)
values(103, '변우석', default);  

commit;
      
select no, name, to_char(writeday, 'yyyy-mm-dd hh24:mi:ss') AS writeday
from spring_test
order by no desc;

desc spring_test;


select no, name, to_char(writeday, 'yyyy-mm-dd hh24:mi:ss') AS writeday
from spring_test
where 1=2
order by writeday desc;


-- === ArrayList 타입의 데이터를 DB에 insert 하는 예제 === //
show user;
-- USER이(가) "MYMVC_USER"입니다.

create table tbl_haksaeng
(hakbun   varchar2(10)
,name     Nvarchar2(20) not null
,email    varchar2(30) not null
,constraint PK_tbl_haksaeng_hakbun primary key(hakbun)
);
-- Table TBL_HAKSAENG이(가) 생성되었습니다.

select *
from tbl_haksaeng;
-- 데이터 없음. 

select *
from tbl_haksaeng; -- 아래처럼 5개의 행이 입력되어져 나옴.

/*
2025-1	이순신1	leess1@gmail.com
2025-2	이순신2	leess2@gmail.com
2025-3	이순신3	leess3@gmail.com
2025-4	이순신4	leess4@gmail.com
2025-5	이순신5	leess5@gmail.com
*/

select hakbun, name, email
from tbl_haksaeng
where name in('이순신2','이순신3','이순신4')
order by hakbun asc;


insert all
into tbl_haksaeng(hakbun, name, email) values ('101', '엄정화', 'eomjh@gmail.com') 
into tbl_haksaeng(hakbun, name, email) values ('102', '이순신', 'leess@gmail.com') 
into tbl_haksaeng(hakbun, name, email) values ('103', '홍길동', 'hongkd@gmail.com')
select * from dual;
-- 3개 행 이(가) 삽입되었습니다.

select *
from tbl_haksaeng;

rollback;
-- 롤백 완료.


---------------------------------------------------------------------
---------------------------------------------------------------------

show user;
-- USER이(가) "MYMVC_USER"입니다.

create table tbl_main_image_product
(imgno           number not null
,productname     Nvarchar2(20) not null
,imgfilename     varchar2(100) not null
,constraint PK_tbl_main_image_product primary key(imgno)
);
-- Table TBL_MAIN_IMAGE_PRODUCT이(가) 생성되었습니다.

create sequence seq_main_image_product
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence SEQ_MAIN_IMAGE_PRODUCT이(가) 생성되었습니다.

insert into tbl_main_image_product(imgno, productname, imgfilename) values(seq_main_image_product.nextval, '미샤', '미샤.png');  
insert into tbl_main_image_product(imgno, productname, imgfilename) values(seq_main_image_product.nextval, '원더플레이스', '원더플레이스.png'); 
insert into tbl_main_image_product(imgno, productname, imgfilename) values(seq_main_image_product.nextval, '레노보', '레노보.png'); 
insert into tbl_main_image_product(imgno, productname, imgfilename) values(seq_main_image_product.nextval, '동원', '동원.png'); 

commit;

select imgno, productname, imgfilename
from tbl_main_image_product
order by imgno asc;


------- ***** 로그인 처리 ***** -------
select *
from tbl_member;   


select *
from tbl_member
where userid = 'seoyh' and pwd = '9695b88a59a1610320897fa84cb7e144cc51f2984520efb77111d94b402a8382';

/*
delete from tbl_loginhistory;
commit;
*/

select historyno, fk_userid, to_char(logindate, 'yyyy-mm-dd hh24:mi:ss') as logindate, clientip
from tbl_loginhistory
order by historyno desc;

select userid, name, to_char(registerday, 'yyyy-mm-dd hh24:mi:ss') as registerday  
     , to_char(lastpwdchangedate, 'yyyy-mm-dd hh24:mi:ss') as lastpwdchangedate
     , status, idle
from tbl_member
where userid = 'leess';

update tbl_loginhistory set logindate = add_months(logindate, -14)
where historyno in (231, 232);

update tbl_member set registerday = add_months(registerday, -15), 
                      lastpwdchangedate = add_months(lastpwdchangedate, -15)
where userid = 'leess';                      

commit;

select userid, to_char(lastpwdchangedate, 'yyyy-mm-dd hh24:mi:ss') as lastpwdchangedate
from tbl_member
where userid = 'eomjh';

update tbl_member set lastpwdchangedate = add_months(lastpwdchangedate, -4)
where userid = 'eomjh';

commit;

SELECT userid, name, coin, point, pwdchangegap, registerday, idle, email, mobile, postcode, address, detailaddress, extraaddress,
       lastlogingap
FROM 
(
 select userid, name, coin, point, 
        trunc( months_between(sysdate, lastpwdchangedate) ) AS pwdchangegap,
        registerday, idle, email, mobile, postcode, address, detailaddress, extraaddress
 from tbl_member
 where status = 1 and userid = 'leess' and pwd = '9695b88a59a1610320897fa84cb7e144cc51f2984520efb77111d94b402a8382'
) M
CROSS JOIN 
(
 select trunc( months_between(sysdate, max(logindate)) ) AS lastlogingap
 from tbl_loginhistory
 where fk_userid = 'leess'
) H;



------------ **** spring 게시판(답변글쓰기가 없고, 파일첨부도 없는) 글쓰기 **** ------------
show user;
-- USER이(가) "MYMVC_USER"입니다.    
    
desc tbl_member;

create table tbl_board
(seq         number                not null    -- 글번호
,fk_userid   varchar2(20)          not null    -- 사용자ID
,name        varchar2(20)          not null    -- 글쓴이 
,subject     Nvarchar2(200)        not null    -- 글제목
,content     Nvarchar2(2000)       not null    -- 글내용   -- clob (최대 4GB까지 허용) 
,pw          varchar2(20)          not null    -- 글암호
,readCount   number default 0      not null    -- 글조회수
,regDate     date default sysdate  not null    -- 글쓴시간
,status      number(1) default 1   not null    -- 글삭제여부   1:사용가능한 글,  0:삭제된글
,constraint PK_tbl_board_seq primary key(seq)
,constraint FK_tbl_board_fk_userid foreign key(fk_userid) references tbl_member(userid)
,constraint CK_tbl_board_status check( status in(0,1) )
);
-- Table TBL_BOARD이(가) 생성되었습니다.

create sequence boardSeq
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;

select *
from tbl_board
order by seq desc;


select seq, fk_userid, name, 
       case when length(subject) < 30 then subject 
            else substr(subject, 1, 28) || '..'
            end AS subject, 
       readcount, to_char(regdate, 'yyyy-mm-dd hh24:mi:ss') as regdate
from tbl_board
where status = 1
order by seq desc;



    [맨처음] 1 2 3 4 .... 10 [다음][마지막] 
    [맨처음][이전] 11 12 13 14 .... 20 [다음][마지막] 
    [맨처음][이전] 21 22 [마지막]
    
    null  null                                                               안녕하세요? 엄정화의 첫번째 글쓰기입니다. 모두모두 행복하시고 건강하세요~~~ㅎㅎㅎ eomjh ....  3  세번째 글쓰기   
    4 안녕하세요? 엄정화의 첫번째 글쓰기입니다. 모두모두 행복하시고 건강하세요~~~ㅎㅎㅎ   세번째 글쓰기  3  seoyh  .....  2  두번째 글쓰기
    3 세번째 글쓰기  두번째 글쓰기  2  seoyh .....  1  첫번째 글쓰기
    2 두번째 글쓰기  첫번째 글쓰기  1 seoyh .... null null
    
    
    select    lag(seq) over(order by seq desc) AS previousseq
            , lag(subject) over(order by seq desc) AS previoussubject
            , seq, fk_userid, name, subject, content, readcount, regdate, pw
            , lead(seq) over(order by seq desc) AS nextseq
            , lead(subject) over(order by seq desc) AS nextsubject
    from tbl_board
    where status = 1;
    
    4
    3
    2 
    1
    
    
    select    lag(seq) over(order by seq desc) AS previousseq
            , lag(subject) over(order by seq desc) AS previoussubject
            , seq, fk_userid, name, subject, content, readcount, regdate, pw
            , lead(seq) over(order by seq desc) AS nextseq
            , lead(subject) over(order by seq desc) AS nextsubject
    from tbl_board
    where status = 1
    and seq = 3;


SELECT previousseq,

       case when previoussubject is null then null
       else 
           case when length(previoussubject) < 30 then previoussubject 
                else substr(previoussubject, 1, 28) || '..'
           end 
       end AS previoussubject,    
       
       seq, fk_userid, name, 
       case when length(subject) < 30 then subject 
            else substr(subject, 1, 28) || '..'
            end AS subject, 
       content, readcount, regdate, pw,

       nextseq, 
       
       case when nextsubject is null then null
       else
            case when length(nextsubject) < 30 then nextsubject 
                 else substr(nextsubject, 1, 28) || '..'
            end 
       end AS nextsubject
FROM 
(
    select    lag(seq) over(order by seq desc) AS previousseq
            , lag(subject) over(order by seq desc) AS previoussubject
            , seq, fk_userid, name, subject, content, readcount, regdate, pw
            , lead(seq) over(order by seq desc) AS nextseq
            , lead(subject) over(order by seq desc) AS nextsubject
    from tbl_board
    where status = 1
) V
WHERE V.seq = to_number('2');


select *
from tbl_board
order by seq desc;

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'seoyh', '서영학', 'java가 쉬운가요?', '<p>안녕하세요?</p><p>java가 쉬운가요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'seoyh', '서영학', '질문 드립니다. JaVa는 독학이 가능한가요?', '<p>안녕하세요?</p><p>JaVa는 독학이 가능한가요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'eomjh', '엄정화', 'JavaScript 는 재미있나요?', '<p>안녕하세요?</p><p>JavaScript 는 재미있나요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'eomjh', '엄정화', '혼자서 script 할수 있나요?', '<p>안녕하세요?</p><p>혼자서 script 할수 있나요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'seoyh', '서영학', '자바가 뭔가요?', '<p>안녕하세요?</p><p>자바가 뭔가요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'eomjh', '엄정화', '같이 자바공부 할래요?', '<p>안녕하세요?</p><p>같이 자바공부 할래요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'eomjh', '엄정화', '질문있어요 jQuery 와 javaScript 는 관련이 있나요?', '<p>안녕하세요?</p><p>질문있어요 jQuery 와 javaScript 는 관련이 있나요?</p><p>알려주세요~</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'iyou1', '아이유1', '자바가 좋아요 ㅎㅎㅎ', '<p>안녕하세요?</p><p>자바가 좋아요 ㅎㅎㅎ</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'iyou1', '아이유1', '오라클 좋아요 ㅎㅎㅎ', '<p>안녕하세요?</p><p>오라클 좋아요 ㅎㅎㅎ</p>', '1234', default, default, default);

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
values(boardSeq.nextval, 'iyou2', '아이유2', '스프링 좋아요 ㅎㅎㅎ', '<p>안녕하세요?</p><p>스프링 좋아요 ㅎㅎㅎ</p>', '1234', default, default, default);

commit;

select userid, name
from tbl_member
where userid like '%'||'iyou'||'%';

--- =============== 자동글 완성 ==================== ---
select subject
from tbl_board
where status = 1
and lower(subject) like '%'|| lower('jAVa') ||'%'
order by regdate desc;

select subject
from tbl_board
where status = 1
and upper(subject) like '%'|| upper('jAVa') ||'%'
order by regdate desc;

select subject
from tbl_board
where status = 1
and lower(subject) like '%'|| lower('자바') ||'%'
order by regdate desc;

select subject
from tbl_board
where status = 1
and lower(subject) like '%'|| lower('가요') ||'%'
order by regdate desc;


select distinct name 
from tbl_board
where status = 1
and lower(name) like '%'|| lower('이유') ||'%'
order by name asc;
/*
   select 문에서 distict 와 order by 절을 함께 사용할때는 조심해야 한다.
   order by 절에는 select 문에서 사용된 컬럼만 들어올 수 있다.
   또는 order by 절을 사용하지 않아야 한다.
*/


SELECT previousseq,

       case when previoussubject is null then null
       else 
           case when length(previoussubject) < 30 then previoussubject 
                else substr(previoussubject, 1, 28) || '..'
           end 
       end AS previoussubject,    
       
       seq, fk_userid, name, 
       case when length(subject) < 30 then subject 
            else substr(subject, 1, 28) || '..'
            end AS subject, 
       content, readcount, regdate, pw,

       nextseq, 
       
       case when nextsubject is null then null
       else
            case when length(nextsubject) < 30 then nextsubject 
                 else substr(nextsubject, 1, 28) || '..'
            end 
       end AS nextsubject
FROM 
(
    select    lag(seq) over(order by seq desc) AS previousseq
            , lag(subject) over(order by seq desc) AS previoussubject
            , seq, fk_userid, name, subject, content, readcount, regdate, pw
            , lead(seq) over(order by seq desc) AS nextseq
            , lead(subject) over(order by seq desc) AS nextsubject
    from tbl_board
    where status = 1
       and lower(subject) like '%'||lower('JavA')||'%'
    -- and lower(content) like '%'||lower('행복')||'%'
    -- and (lower(subject) like '%'||lower('입니다')||'%' or lower(content) like '%'||lower('입니다')||'%' )
    -- and lower(name) like '%'||lower('아이')||'%'
) V
WHERE V.seq = to_number('7');


------------------------------------------------------------------------------------------------

begin 
    for i in 1..100 loop
        insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
        values(boardSeq.nextval, 'seoyh', '서영학', '서영학 입니다'||i, '<p>안녕하세요?</p><p>서영학'||i||' 입니다.</p>', '1234', default, default, default);
    end loop;
end;

begin 
    for i in 1..100 loop
        insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status)
        values(boardSeq.nextval, 'eomjh', '엄정화', '엄정화 입니다'||i, '<p>안녕하세요?</p><p>엄정화'||i||' 입니다.</p>', '1234', default, default, default);
    end loop;
end;

commit;
-- 커밋 완료.

select * 
from tbl_board
order by seq desc;


select seq, fk_userid, name, 
       case when length(subject) < 30 then subject 
            else substr(subject, 1, 28) || '..'
       end AS subject, 
       readcount, to_char(regdate, 'yyyy-mm-dd hh24:mi:ss') as regdate
from tbl_board
where status = 1
    -- and lower(subject) like '%'||lower('엄정화')||'%'
    -- and lower(content) like '%'||lower('입니다')||'%'
    -- and (lower(subject) like '%'||lower('입니다')||'%' or lower(content) like '%'||lower('입니다')||'%' )
    -- and lower(name) like '%'||lower('아이')||'%'
ORDER BY seq DESC 
OFFSET (1-1)*10 ROW  -- 1페이지
-- OFFSET (2-1)*10 ROW  -- 2페이지
-- OFFSET (3-1)*10 ROW  -- 3페이지
FETCH NEXT 10 ROW ONLY;


--------------------------------------------------------------

delete from tbl_board
where seq = 151;

commit;

delete from tbl_board
where seq = 152;

commit;

---------------------------------------------------------------

----- >>>> 댓글 게시판 <<<< -----

----- **** 댓글 테이블 생성 **** -----
create table tbl_comment
(seq           number               not null   -- 댓글번호
,fk_userid     varchar2(20)         not null   -- 사용자ID
,name          varchar2(30)         not null   -- 성명
,content       Nvarchar2(1000)      not null  -- 댓글내용
,regDate       date default sysdate not null   -- 작성일자
,boardSeq      number               not null   -- 원게시글 글번호
,parentSeq     number                          -- 원댓글 글번호
,status        number(1) default 1  not null   -- 글삭제여부
                                               -- 1 : 사용가능한 글,  0 : 삭제된 글
                                               -- 댓글은 원글이 삭제되면 자동적으로 삭제되어야 한다.
,constraint PK_tbl_comment_seq primary key(seq)
,constraint FK_tbl_comment_userid foreign key(fk_userid) references tbl_member(userid)
,constraint FK_tbl_comment_boardSeq foreign key(boardSeq) references tbl_board(seq) on delete cascade
,constraint FK_tbl_comment_parentSeq foreign key(parentSeq) references tbl_comment(seq) on delete cascade
,constraint CK_tbl_comment_status check( status in(1,0) ) 
);
-- Table TBL_COMMENT이(가) 생성되었습니다.

create sequence commentSeq
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence COMMENTSEQ이(가) 생성되었습니다.

select *
from tbl_comment
order by seq desc;


select userid, point
from tbl_member
where userid = 'seoyh';


-- ==== Transaction 처리를 위한 시나리오 만들기 ==== --
---- 회원들이 게시판에 글쓰기를 하면 글작성 1건당 POINT 를 100점을 준다.
---- 회원들이 게시판에서 댓글쓰기를 하면 댓글작성 1건당 POINT 를 50점을 준다.
---- 그런데 데이터베이스 오류 발생시 스프링에서 롤백해주는 Transaction 처리를 알아보려고 일부러 POINT 는 300을 초과할 수 없다고 하겠다. 

update tbl_member set point = 0;
commit;

select *
from tbl_member;

--- tbl_member 테이블에 point 컬럼에 check 제약을 추가한다.
alter table tbl_member
add constraint CK_tbl_member_point check( point between 0 and 300 );
-- Table TBL_MEMBER이(가) 변경되었습니다.

update tbl_member set point = 301
where userid = 'seoyh';
/*
   오류 보고 -
   ORA-02290: 체크 제약조건(MYMVC_USER.CK_TBL_MEMBER_POINT)이 위배되었습니다
*/


--- tbl_member 테이블에 point 컬럼에 check 제약을 제거한다.
alter table tbl_member
drop constraint CK_tbl_member_point;
-- Table TBL_MEMBER이(가) 변경되었습니다.


select *
from tbl_comment
where boardseq = 214;


select *
from tbl_comment
where boardseq = 213;

select seq, fk_userid, name, content, to_char(regdate, 'yyyy-mm-dd hh24:mi:ss') AS regdate
from tbl_comment
where parentSeq is null 
and boardSeq = to_number('214')
order by seq desc;


-- *** 글제목 다음에 해당 글에 달린 댓글의 개수를 함께 보여주도록 만든다. *** --
WITH
B AS
(select seq, fk_userid, name, 
        case when length(subject) < 30 then subject 
             else substr(subject, 1, 28) || '..'
        end AS subject, 
        readcount, to_char(regdate, 'yyyy-mm-dd hh24:mi:ss') as regdate
 from tbl_board
 where status = 1)
,
C AS
(select boardseq, count(*) as commentCount
 from tbl_comment
 where parentseq is null
 group by boardseq)
SELECT seq, fk_userid, name, subject, readcount, regdate, nvl(commentCount, 0) AS commentCount 
FROM B LEFT JOIN C 
ON B.seq = C.boardseq
ORDER BY seq DESC
OFFSET (1-1)*10 ROW   -- 1페이지
FETCH NEXT 10 ROW ONLY;

-- 댓글번호 13번에 대한 대댓글 읽어오기
select content
from tbl_comment
where parentseq = 13;

-- 댓글번호 11번에 대한 대댓글 읽어오기
select content
from tbl_comment
where parentseq = 11;


-- 원게시물에 딸린 댓글들을 페이징 처리해서 조회해오기
WITH
D AS
(select seq, fk_userid, name, content, to_char(regdate, 'yyyy-mm-dd hh24:mi:ss') AS regdate
 from tbl_comment
 where parentSeq is null 
 and boardSeq = to_number('214')
 order by seq desc
)
,
DD AS
(select parentSeq, count(*) AS DDCNT 
 from tbl_comment
 where parentSeq is not null 
 and boardSeq = to_number('214')
 group by parentSeq
)
SELECT seq, fk_userid, name, content, regdate, nvl(DDCNT, 0) AS ddcnt 
FROM D LEFT JOIN DD
ON D.seq = DD.parentSeq
ORDER BY seq DESC
OFFSET (1-1)*3 ROW   -- 1 페이지
-- OFFSET (2-1)*3 ROW   -- 2 페이지
-- OFFSET (3-1)*3 ROW   -- 3 페이지
FETCH NEXT 3 ROW ONLY;



-----------------------------------------------------------------------------------

 ---- *** 댓글 및 답변글 및 파일첨부가 있는 게시판 *** ----
create table tbl_comment_copy
as
select *
from tbl_comment;

create table tbl_board_copy
as
select *
from tbl_board;
   

delete from tbl_comment;

delete from tbl_board;

select *
from tbl_board;
   
alter table tbl_board
add groupno number not null;

alter table tbl_board
add fk_seq number default 0 not null;

alter table tbl_board
add depthno number default 0 not null;

alter table tbl_board
add fileName varchar2(255);

alter table tbl_board
add orgFilename varchar2(255);

alter table tbl_board
add fileSize number;

select * 
from tbl_board_copy
order by seq asc; 

insert into tbl_board(seq, fk_userid, name, subject, content, pw, readcount, regdate, status, groupno)
select seq, fk_userid, name, subject, content, pw, readcount, regdate, status, seq AS groupno  
from tbl_board_copy
order by seq asc;

select *
from tbl_board
order by seq desc;

insert into tbl_comment(seq, fk_userid, name, content, regdate, boardseq, parentseq, status)
select seq, fk_userid, name, content, regdate, boardseq, parentseq, status
from tbl_comment_copy
order by seq asc;

commit;

----- **** 게시글 테이블 생성하기 **** -----   
create table tbl_board
(seq         number                not null    -- 글번호
,fk_userid   varchar2(20)          not null    -- 사용자ID
,name        varchar2(20)          not null    -- 글쓴이 
,subject     Nvarchar2(200)        not null    -- 글제목
,content     Nvarchar2(2000)       not null    -- 글내용   -- clob (최대 4GB까지 허용) 
,pw          varchar2(20)          not null    -- 글암호
,readCount   number default 0      not null    -- 글조회수
,regDate     date default sysdate  not null    -- 글쓴시간
,status      number(1) default 1   not null    -- 글삭제여부   1:사용가능한 글,  0:삭제된글

,groupno       number                not null    -- 답변글쓰기에 있어서 그룹번호 
                                                 -- 원글(부모글)과 답변글은 동일한 groupno 를 가진다.
                                                 -- 답변글이 아닌 원글(부모글)인 경우 groupno 의 값은 groupno 컬럼의 최대값(max)+1 로 한다.

,fk_seq         number default 0      not null   -- fk_seq 컬럼은 절대로 foreign key가 아니다.!!!!!!
                                                 -- fk_seq 컬럼은 자신의 글(답변글)에 있어서 
                                                 -- 원글(부모글)이 누구인지에 대한 정보값이다.
                                                 -- 답변글쓰기에 있어서 답변글이라면 fk_seq 컬럼의 값은 
                                                 -- 원글(부모글)의 seq 컬럼의 값을 가지게 되며,
                                                 -- 답변글이 아닌 원글일 경우 0 을 가지도록 한다.

,depthno        number default 0       not null  -- 답변글쓰기에 있어서 답변글 이라면
                                                 -- 원글(부모글)의 depthno + 1 을 가지게 되며,
                                                 -- 답변글이 아닌 원글일 경우 0 을 가지도록 한다.

,fileName       varchar2(255)                    -- WAS(톰캣)에 저장될 파일명(20250725123356_f47b5c587f1045af89d553dfa61d2ac8.png)                                       
,orgFilename    varchar2(255)                    -- 진짜 파일명(강아지.png)  // 사용자가 파일을 업로드 하거나 파일을 다운로드 할때 사용되어지는 파일명 
,fileSize       number                           -- 파일크기 

,constraint PK_tbl_board_seq primary key(seq)
,constraint FK_tbl_board_fk_userid foreign key(fk_userid) references tbl_member(userid)
,constraint CK_tbl_board_status check( status in(0,1) )
);
-- Table TBL_BOARD이(가) 생성되었습니다.

create sequence boardSeq
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;   
-- Sequence BOARDSEQ이(가) 생성되었습니다.


----- **** 댓글 테이블 생성 **** -----
create table tbl_comment
(seq           number               not null   -- 댓글번호
,fk_userid     varchar2(20)         not null   -- 사용자ID
,name          varchar2(30)         not null   -- 성명
,content       Nvarchar2(1000)      not null  -- 댓글내용
,regDate       date default sysdate not null   -- 작성일자
,boardSeq      number               not null   -- 원게시글 글번호
,parentSeq     number                          -- 원댓글 글번호
,status        number(1) default 1  not null   -- 글삭제여부
                                               -- 1 : 사용가능한 글,  0 : 삭제된 글
                                               -- 댓글은 원글이 삭제되면 자동적으로 삭제되어야 한다.
,constraint PK_tbl_comment_seq primary key(seq)
,constraint FK_tbl_comment_userid foreign key(fk_userid) references tbl_member(userid)
,constraint FK_tbl_comment_boardSeq foreign key(boardSeq) references tbl_board(seq) on delete cascade
,constraint FK_tbl_comment_parentSeq foreign key(parentSeq) references tbl_comment(seq) on delete cascade
,constraint CK_tbl_comment_status check( status in(1,0) ) 
);
-- Table TBL_COMMENT이(가) 생성되었습니다.

create sequence commentSeq
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence COMMENTSEQ이(가) 생성되었습니다.

-- 댓글쓰기에 파일첨부하기 --
alter table tbl_comment
add fileName varchar2(255);

alter table tbl_comment
add orgFilename varchar2(255);

alter table tbl_comment
add fileSize number;


 ---- *** 답변글쓰기는 일반회원은 불가하고 직원(관리파트)들만 답변글쓰기가 가능하도록 한다. *** ----
 select *
 from tbl_member;  
 
 --- tbl_member(회원) 테이블에 gradelevel 이라는 컬럼을 추가하겠다.
 -- *** 직원(관리자)들에게는 gradelevel 컬럼의 값을 10 으로 부여하겠다. 
 --     gradelevel 컬럼의 값이 10 인 직원들만 답변글쓰기가 가능하다 *** --
 alter table tbl_member
 add gradelevel number default 1;
 
 update tbl_member set gradelevel = 10
 where userid in('admin','seoyh');
 -- 2개 행 이(가) 업데이트되었습니다.
 
 commit;
 -- 커밋 완료.
 
 select *
 from tbl_member
 order by gradelevel desc;
 
 
 select *
 from tbl_board
 order by groupno desc;
 
 
 select *
 from tbl_board
 order by seq desc;
 
 
 update tbl_board set subject = '문의드립니다'
 where seq = 212;
 
 commit;
 
 
WITH
B AS
(select seq, fk_userid, name, 
        case when length(subject) < 30 then subject 
             else substr(subject, 1, 28) || '..'
        end AS subject, 
        readcount, to_char(regdate, 'yyyy-mm-dd hh24:mi:ss') as regdate
       ,fk_seq, groupno, depthno
 from tbl_board
 where status = 1
)
,
C AS
(select boardseq, count(*) as commentCount
 from tbl_comment
 where parentseq is null
 group by boardseq)
SELECT seq, fk_userid, name, subject, readcount, regdate, nvl(commentCount, 0) AS commentCount
      ,fk_seq, groupno, depthno
FROM B LEFT JOIN C 
ON B.seq = C.boardseq
START WITH fk_seq = 0
CONNECT BY PRIOR seq = fk_seq
ORDER SIBLINGS BY groupno DESC, seq ASC
OFFSET (to_number('1')-1)*10 ROW    
FETCH NEXT 10 ROW ONLY;
/*
  order by 로 정렬할 경우는 select 되어진 모든 데이터를 가지고 정렬을 하는 것이고,
  order siblings by 각 계층별로 정렬을 하는 것이다. 
  order by 로만 정렬을 하게 되면 계층구조가 깨질수 있기 때문에 계층구조는 그대로 유지하면서 동일 부모를 가진 자식행들 끼리의 정렬 기준을 주는 것이 order siblings by 이다.
*/
 

select * 
from tbl_comment 
order by seq desc; 
 
select nvl(fileName, ' ') AS fileName 
     , nvl(orgFilename, ' ') AS orgFilename
from tbl_comment 
where parentSeq is null 
and seq = to_number('41');

 
 
-- 게시글 내용물안에 사진이 여러개 들어가 있는 경우 사진첨부파일명을 아래와 같이 나오도록 함수를 만들겠다. 
-- 20250728092526_afbdbf5b8d5a478a86459da0ad30e3e1.jpg/20250728092526_af5181d351424c4ab7c1ae8fe36e1033.jpg/20250728092526_806b81930a9845d785bec4357e3bcf1b.jpg/20250728092526_09d311eda19b4515b5febe4b2b17df24.jpg 
 
select seq, content 
from tbl_board
where seq = 220;
/*
<p>아래의 사진은 제가 좋아하는 옷 입니다.</p><p>&nbsp;</p><p><img src="/myspring/resources/photo_upload/20250728092526_af5181d351424c4ab7c1ae8fe36e1033.jpg" title="20250728092526_af5181d351424c4ab7c1ae8fe36e1033.jpg"  align="" style="border-color: rgb(0, 0, 0); clear: both; width: 400px; height: 296.774px;" width="400" height="296" rwidth="400" rheight="296.77419354838713"></p><p>&nbsp;</p><p>어때요? 좋아보이죠!! ㅎㅎ</p><p><br style="clear:both;"><img src="/myspring/resources/photo_upload/20250728092526_afbdbf5b8d5a478a86459da0ad30e3e1.jpg" title="20250728092526_afbdbf5b8d5a478a86459da0ad30e3e1.jpg" sqeid="QE_175366237602149300" width="400" height="296" rwidth="400" rheight="296.77419354838713" style="border-color: rgb(0, 0, 0); width: 400px; height: 296.774px;"><br style="clear:both;"><img src="/myspring/resources/photo_upload/20250728092526_806b81930a9845d785bec4357e3bcf1b.jpg" title="20250728092526_806b81930a9845d785bec4357e3bcf1b.jpg" sqeid="QE_17536623817875734" width="400" height="178" rwidth="400" rheight="178.80184331797236" style="border-color: rgb(0, 0, 0); width: 400px; height: 178.802px;"><br style="clear:both;"><img src="/myspring/resources/photo_upload/20250728092526_09d311eda19b4515b5febe4b2b17df24.jpg" title="20250728092526_09d311eda19b4515b5febe4b2b17df24.jpg" sqeid="QE_175366238836627800" width="400" height="178" rwidth="400" rheight="178.80184331797236" style="border-color: rgb(0, 0, 0); width: 400px; height: 178.802px;"></p><p>&nbsp;</p><p>다음에 또 뵈어요~~~</p><p>&nbsp;</p><p><br style="clear:both;">&nbsp;</p> 
*/ 

-- 123456789abc.jpg가나다라마바사
--         10      17
-- substr('123456789abc.jpg가나다라마바사', 10, 17-10) ==> abc.jpg
 
select seq, content
     , instr(content, '<img src="/myspring/resources/photo_upload/', 1) AS loc_number  -- 46
     , substr(content,
              instr(content, '<img src="/myspring/resources/photo_upload/', 1) + length('<img src="/myspring/resources/photo_upload/') )
     , substr(content,
              instr(content, '<img src="/myspring/resources/photo_upload/', 1) + length('<img src="/myspring/resources/photo_upload/'),
              instr(content, '" title="', 1) - ( instr(content, '<img src="/myspring/resources/photo_upload/', 1) + length('<img src="/myspring/resources/photo_upload/') )
              )
from tbl_board
order by seq desc;


create or replace function func_photo_upload_delete
(p_seq in number)
return varchar2
is
   v_result varchar2(4000) := '';
   v_content tbl_board.content%type := '';
   v_length number := 0;
begin
   select content into v_content
   from tbl_board
   where seq = p_seq;
  
   v_length := length('<img src="/myspring/resources/photo_upload/');
  
   while not (instr(v_content, '<img src="/myspring/resources/photo_upload/', 1) = 0) loop
      v_content := substr(v_content, instr(v_content, '<img src="/myspring/resources/photo_upload/', 1) + v_length);
      v_result := v_result || '/' || substr(v_content, 1, instr(v_content, '" title="', 1) - 1);
   end loop;
  
   return v_result;
end func_photo_upload_delete;
-- Function FUNC_PHOTO_UPLOAD_DELETE이(가) 컴파일되었습니다.


select seq, content, substr(func_photo_upload_delete(seq), 2) AS "삭제해야할 photo_upload 파일"
from tbl_board
order by seq desc;


select substr(func_photo_upload_delete(seq), 2) AS "삭제해야할 photo_upload 파일"
from tbl_board
where seq = 220; 
   

select substr(func_photo_upload_delete(seq), 2) AS "삭제해야할 photo_upload 파일"
from tbl_board
where seq = 219;


select seq, filename, substr(func_photo_upload_delete(seq), 2) AS "삭제해야할 photo_upload 파일"
from tbl_board
where seq = 220;  -- 첨부파일명 및 사진이미지가 모두 있는 경우 

select seq, filename, substr(func_photo_upload_delete(seq), 2) AS "삭제해야할 photo_upload 파일"
from tbl_board
where seq = 219;  -- 첨부파일명만 있고 사진이미지가 모두 없는 경우 

select seq, filename, substr(func_photo_upload_delete(seq), 2) AS "삭제해야할 photo_upload 파일"
from tbl_board
where seq = 214;  -- 첨부파일명, 사진이미지가 모두 없는 경우

   
--------------------------------------------------------------------------------------------
------ ********* 사원관리 시작 ********* -------
show user;
-- USER이(가) "HR"입니다.

select distinct nvl(department_id, -9999) as department_id
from employees
order by department_id asc;


부서번호
부서명
사원번호
사원명
입사일자
월급
성별
나이

SELECT nvl(to_char(E.department_id), ' ') AS department_id,
       nvl(D.department_name, ' ') AS department_name,
       E.employee_id,
       E.first_name || ' ' || E.last_name AS ename,
       to_char(E.hire_date, 'yyyy-mm-dd') AS hire_date,
       nvl(E.salary + E.salary * E.commission_pct, E.salary) AS month_sal,
       case when substr(jubun, 7, 1) in('1','3') then '남' else '여' end AS gender,
       extract(year from sysdate) - ( to_number(substr(jubun, 1, 2)) + case when substr(jubun, 7, 1) in('1','2') then 1900 else 2000 end ) - ( case when to_date(to_char(sysdate,'yyyy')||substr(jubun,3,4), 'yyyymmdd') <= to_date(to_char(sysdate, 'yyyymmdd'), 'yyyymmdd') then 0 else 1 end ) AS age
FROM employees E LEFT JOIN departments D 
ON E.department_id = D.department_id;


CREATE OR REPLACE FUNCTION func_gender
(p_jubun IN VARCHAR2)   -- VARCHAR2(13) 와 같이 자리수를 쓰면 오류이다.
RETURN NVARCHAR2        -- NVARCHAR2(1) 와 같이 자리수를 쓰면 오류이다.   
IS
   v_result NVARCHAR2(1); 
BEGIN
    SELECT CASE WHEN SUBSTR(p_jubun, 7, 1) IN('1','3') THEN '남' ELSE '여' END
           INTO
           v_result
    FROM dual;

    RETURN v_result;
END func_gender;


CREATE OR REPLACE FUNCTION func_gender
(p_jubun IN VARCHAR2)   
RETURN NVARCHAR2          
IS
   v_result NVARCHAR2(1); 
BEGIN
    SELECT CASE WHEN SUBSTR(p_jubun, 7, 1) IN('1','3') THEN '남' ELSE '여' END
           INTO
           v_result
    FROM dual;

    RETURN v_result;
END func_gender;
-- Function FUNC_GENDER이(가) 컴파일되었습니다.


CREATE OR REPLACE FUNCTION func_age
(p_jubun IN VARCHAR2)
RETURN NUMBER
IS
   v_age NUMBER(3);
BEGIN
    SELECT extract(year from sysdate) - ( to_number(substr(p_jubun, 1, 2)) + case when substr(p_jubun, 7, 1) in('1','2') then 1900 else 2000 end ) - ( case when to_date(to_char(sysdate,'yyyy')||substr(p_jubun,3,4), 'yyyymmdd') <= to_date(to_char(sysdate, 'yyyymmdd'), 'yyyymmdd') then 0 else 1 end )
           INTO
           v_age
    FROM dual;

    RETURN v_age;
END func_age;
-- Function FUNC_AGE이(가) 컴파일되었습니다.



SELECT nvl(to_char(E.department_id), ' ') AS department_id,
       nvl(D.department_name, ' ') AS department_name,
       E.employee_id,
       E.first_name || ' ' || E.last_name AS ename,
       to_char(E.hire_date, 'yyyy-mm-dd') AS hire_date,
       nvl(E.salary + E.salary * E.commission_pct, E.salary) AS month_sal,
       func_gender(E.jubun) AS gender,
       func_age(E.jubun) AS age
FROM employees E LEFT JOIN departments D 
ON E.department_id = D.department_id
WHERE 1=1 
AND nvl(E.department_id, -9999) IN(10, 30, 50, -9999)
-- AND nvl(E.department_id, -9999) IN('10', '30', '50', '-9999')
AND func_gender(E.jubun) = '여'
AND trunc(func_age(E.jubun), -1) IN(20, 40); 



select *
from employees
order by department_id asc;


 --- employees 테이블에서 부서명별 인원수 및 퍼센티지 가져오기 ---
 
 -- 첫번째 subquery 를 사용한 방법 (비추)
 SELECT NVL(D.department_name, '부서없음') AS department_name
      , COUNT(*) AS cnt
      , ROUND(COUNT(*) / (SELECT COUNT(*) FROM employees) * 100, 2) AS percentage 
 FROM employees E LEFT JOIN departments D
 ON E.department_id = D.department_id
 GROUP BY D.department_name
 ORDER BY cnt DESC, D.department_name ASC;
 
 
 -- 두번째 join 를 사용한 방법 (권장) 
 WITH
 A AS
 (SELECT department_name
       , COUNT(*) AS cnt
  FROM employees E LEFT JOIN departments D
  ON E.department_id = D.department_id
  GROUP BY D.department_name)
 ,
 B AS
 (SELECT COUNT(*) AS totalcnt
  FROM employees)
 SELECT NVL(department_name, '부서없음') AS department_name, 
        cnt, 
        ROUND((cnt/totalcnt)*100, 2) AS percentage
 FROM A CROSS JOIN B 
 ORDER BY cnt DESC, A.department_name ASC;
 
 

 -- employees 테이블에서 성별 인원수 및 퍼센티지 가져오기 --
 WITH
 A AS
 (SELECT func_gender(jubun) AS gender
       , COUNT(*) AS cnt
  FROM employees
  GROUP BY func_gender(jubun)
 ) 
 ,
 B AS
 (SELECT COUNT(*) AS totalcnt
  FROM employees)
 SELECT gender
      , cnt
      , ROUND((cnt/totalcnt)*100, 2) AS percentage
 FROM A CROSS JOIN B
 ORDER BY cnt DESC;
 
 
 -- employees 테이블에서 성별 입사년도별 인원수 가져오기 --
 
 SELECT extract(year from hire_date)
      , DECODE( extract(year from hire_date), 2001, 1, 0) AS "Y2001"
      , DECODE( extract(year from hire_date), 2002, 1, 0) AS "Y2002"
      , DECODE( extract(year from hire_date), 2003, 1, 0) AS "Y2003"
      , DECODE( extract(year from hire_date), 2024, 1, 0) AS "Y2024"
 FROM employees;
 
 
 SELECT SUM( DECODE( extract(year from hire_date), 2001, 1, 0) ) AS "Y2001"
      , SUM( DECODE( extract(year from hire_date), 2002, 1, 0) ) AS "Y2002"
      , SUM( DECODE( extract(year from hire_date), 2003, 1, 0) ) AS "Y2003"
      , SUM( DECODE( extract(year from hire_date), 2024, 1, 0) ) AS "Y2024"
 FROM employees;
 
 
 SELECT SUM( DECODE( extract(year from hire_date), 2001, 1, 0) ) AS "Y2001"
      , SUM( DECODE( extract(year from hire_date), 2002, 1, 0) ) AS "Y2002"
      , SUM( DECODE( extract(year from hire_date), 2003, 1, 0) ) AS "Y2003"
      , SUM( DECODE( extract(year from hire_date), 2004, 1, 0) ) AS "Y2004"
      , SUM( DECODE( extract(year from hire_date), 2005, 1, 0) ) AS "Y2005"
      , SUM( DECODE( extract(year from hire_date), 2006, 1, 0) ) AS "Y2006"
      , SUM( DECODE( extract(year from hire_date), 2007, 1, 0) ) AS "Y2007"
      , SUM( DECODE( extract(year from hire_date), 2008, 1, 0) ) AS "Y2008"
      , SUM( DECODE( extract(year from hire_date), 2024, 1, 0) ) AS "Y2024"
 FROM employees;
 /*
    1	7	6	10	29	24	19	11	4
 */
 
 SELECT func_gender(jubun) AS gender
      , SUM( DECODE( extract(year from hire_date), 2001, 1, 0) ) AS "Y2001"
      , SUM( DECODE( extract(year from hire_date), 2002, 1, 0) ) AS "Y2002"
      , SUM( DECODE( extract(year from hire_date), 2003, 1, 0) ) AS "Y2003"
      , SUM( DECODE( extract(year from hire_date), 2004, 1, 0) ) AS "Y2004"
      , SUM( DECODE( extract(year from hire_date), 2005, 1, 0) ) AS "Y2005"
      , SUM( DECODE( extract(year from hire_date), 2006, 1, 0) ) AS "Y2006"
      , SUM( DECODE( extract(year from hire_date), 2007, 1, 0) ) AS "Y2007"
      , SUM( DECODE( extract(year from hire_date), 2008, 1, 0) ) AS "Y2008"
      , SUM( DECODE( extract(year from hire_date), 2024, 1, 0) ) AS "Y2024"
 FROM employees 
 GROUP BY func_gender(jubun)
 ORDER BY gender;
 
 
select func_gender(jubun) AS gender
     , count(*) AS cnt
     , round( count(*) / (select count(*) from employees) * 100, 1 ) AS percentage
from employees
where department_id = (select department_id 
                       from departments 
                       where department_name = 'Shipping')
-- where department_id is null 
group by func_gender(jubun);


 WITH
 A AS
 (SELECT func_gender(jubun) AS gender
       , COUNT(*) AS cnt
  FROM employees
  WHERE department_id = (SELECT department_id FROM departments WHERE department_name = 'Shipping')
--WHERE department_id IS null
  GROUP BY func_gender(jubun)
 ) 
 ,
 B AS
 (SELECT COUNT(*) AS totalcnt
  FROM employees)
 SELECT gender
      , cnt
      , ROUND((cnt/totalcnt)*100, 2) AS percentage
 FROM A CROSS JOIN B
 ORDER BY gender ASC;



 
-- 부서명  인원수  부서퍼센티지  성별  성별퍼센티지     
 
 
 

------ ********* 사원관리 끝 ********* -------   
   
   
select userid, point   
from tbl_member
where userid = 'seoyh';
   
   
---- **** Arround Advice 를 위해서 만든 테이블 **** ----
show user;
-- USER이(가) "MYMVC_USER"입니다.

create table tbl_empManger_accessTime
(seqAccessTime   number
,pageUrl         varchar2(150) not null
,fk_userid       varchar2(40) not null
,clientIP        varchar2(30) not null
,accessTime      varchar2(20) default sysdate not null
,constraint PK_tbl_empManger_accessTime primary key(seqAccessTime)
,constraint FK_tbl_empManger_accessTime foreign key(fk_userid) references tbl_member(userid)
);
-- Table TBL_EMPMANGER_ACCESSTIME이(가) 생성되었습니다.

create sequence seq_seqAccessTime
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence SEQ_SEQACCESSTIME이(가) 생성되었습니다.

select * 
from tbl_empManger_accessTime
order by seqAccessTime desc;   


/*  
    ------------------------------
     pagename    name      cnt
    ------------------------------
     직원목록     관리자      1
     직원목록     서영학      1
     통계차트     관리자      1
     통계차트     서영학      3 
    ------------------------------- 
*/
WITH
A AS
(SELECT pageurl, fk_userid, COUNT(*) AS cnt
 FROM tbl_empManger_accessTime
 GROUP BY pageurl, fk_userid)
SELECT case 
          when instr(pageurl, '/employeeList', -1, 1) > 0 then '직원목록'
          when instr(pageurl, '/chart', -1, 1) > 0 then '통계차트'
          else '기타'
       end AS pagename   
     , name, cnt
FROM A INNER JOIN tbl_member M
ON A.fk_userid = M.userid
ORDER BY pagename, name;



------- **** Spring 스케줄러 연습 **** ---------
show user;
-- USER이(가) "HR"입니다.

create table tbl_test_springscheduler
(no         number
,name       nvarchar2(20)
,writetime  date
,constraint PK_tbl_test_springscheduler primary key(no)
);
-- Table TBL_TEST_SPRINGSCHEDULER이(가) 생성되었습니다.

create sequence seq_tbl_test_springscheduler
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence SEQ_TBL_TEST_SPRINGSCHEDULER이(가) 생성되었습니다.

select no, name, to_char(writetime, 'yyyy-mm-dd hh24:mi:ss') AS writetime
from tbl_test_springscheduler
order by no;



------- ==== Spring Scheduler(스프링 스케줄러)를 사용한 email 자동 발송하기 ==== -------

desc tbl_member;

create table tbl_reservation
(reservationSeq    number        not null
,fk_userid         varchar2(40)  not null
,reservationDate   date          not null
,mailSendCheck     number default 0 not null  -- 메일발송 했으면 1, 메일발송을 안했으면 0 으로 한다.
,constraint PK_tbl_reservation primary key(reservationSeq)
,constraint FK_tbl_reservation foreign key(fk_userid) references tbl_member(userid)
,constraint CK_tbl_reservation check(mailSendCheck in(0,1))
);
-- Table TBL_RESERVATION이(가) 생성되었습니다.

create sequence seq_reservation
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence SEQ_RESERVATION이(가) 생성되었습니다.

select *
from tbl_member;

select userid, email
from tbl_member
where userid in('seoyh', 'eomjh');

update tbl_member set email = (select email from tbl_member where userid='seoyh')
where userid = 'eomjh';

commit;

select to_char(sysdate, 'yyyy-mm-dd') AS 오늘날짜
from dual;  -- 2025-08-04

insert into tbl_reservation(reservationSeq, fk_userid, reservationDate)
values(seq_reservation.nextval, 'seoyh', to_date('2025-08-06 13:00', 'yyyy-mm-dd hh24:mi') );
-- 1 행 이(가) 삽입되었습니다.

insert into tbl_reservation(reservationSeq, fk_userid, reservationDate)
values(seq_reservation.nextval, 'eomjh', to_date('2025-08-06 14:00', 'yyyy-mm-dd hh24:mi') );
-- 1 행 이(가) 삽입되었습니다.

insert into tbl_reservation(reservationSeq, fk_userid, reservationDate)
values(seq_reservation.nextval, 'seoyh', to_date('2025-08-07 11:00', 'yyyy-mm-dd hh24:mi') );
-- 1 행 이(가) 삽입되었습니다.

insert into tbl_reservation(reservationSeq, fk_userid, reservationDate)
values(seq_reservation.nextval, 'eomjh', to_date('2025-08-07 15:00', 'yyyy-mm-dd hh24:mi') );
-- 1 행 이(가) 삽입되었습니다.

commit;

select reservationSeq, fk_userid, 
       to_char(reservationDate, 'yyyy-mm-dd hh24:mi:ss') as reservationDate, mailSendCheck
from tbl_reservation
order by reservationSeq desc;


---- *** 오늘로 부터 2일(이틀) 뒤에 예약되어진 회원들을 조회하기 *** ----
---- 예약번호, 고객ID, 고객명, 이메일주소, 예약일자시간
WITH
R AS
( SELECT *
  FROM tbl_reservation
  WHERE mailSendCheck = 0 
  AND to_char(reservationDate, 'yyyymmdd') = to_char(sysdate+2, 'yyyymmdd')
)
SELECT reservationSeq, R.fk_userid, name, email, 
       to_char(reservationDate, 'yyyy-mm-dd hh24:mi') as reservationDate 
FROM tbl_member M JOIN R
ON M.userid = R.fk_userid
ORDER BY reservationSeq ASC;



------------- >>>>>>>> 일정관리(풀캘린더) 시작 <<<<<<<< -------------
show user;
-- USER이(가) "MYMVC_USER"입니다.


-- *** 캘린더 대분류(내캘린더, 사내캘린더  분류) ***
create table tbl_calendar_large_category 
(lgcatgono   number(3) not null      -- 캘린더 대분류 번호
,lgcatgoname varchar2(50) not null   -- 캘린더 대분류 명
,constraint PK_tbl_calendar_large_category primary key(lgcatgono)
);
-- Table TBL_CALENDAR_LARGE_CATEGORY이(가) 생성되었습니다.

insert into tbl_calendar_large_category(lgcatgono, lgcatgoname)
values(1, '내캘린더');

insert into tbl_calendar_large_category(lgcatgono, lgcatgoname)
values(2, '사내캘린더');

commit;
-- 커밋 완료.

select * 
from tbl_calendar_large_category;


-- *** 캘린더 소분류 *** 
-- (예: 내캘린더중 점심약속, 내캘린더중 저녁약속, 내캘린더중 운동, 내캘린더중 휴가, 내캘린더중 여행, 내캘린더중 출장 등등) 
-- (예: 사내캘린더중 플젝주제선정, 사내캘린더중 플젝요구사항, 사내캘린더중 DB모델링, 사내캘린더중 플젝코딩, 사내캘린더중 PPT작성, 사내캘린더중 플젝발표 등등) 
create table tbl_calendar_small_category 
(smcatgono    number(8) not null      -- 캘린더 소분류 번호
,fk_lgcatgono number(3) not null      -- 캘린더 대분류 번호
,smcatgoname  varchar2(400) not null  -- 캘린더 소분류 명
,fk_userid    varchar2(40) not null   -- 캘린더 소분류 작성자 유저아이디
,constraint PK_tbl_calendar_small_category primary key(smcatgono)
,constraint FK_small_category_fk_lgcatgono foreign key(fk_lgcatgono) 
            references tbl_calendar_large_category(lgcatgono) on delete cascade
,constraint FK_small_category_fk_userid foreign key(fk_userid) references tbl_member(userid)            
);
-- Table TBL_CALENDAR_SMALL_CATEGORY이(가) 생성되었습니다.


create sequence seq_smcatgono
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence SEQ_SMCATGONO이(가) 생성되었습니다.


select *
from tbl_calendar_small_category
order by smcatgono desc;


-- *** 캘린더 일정 *** 
create table tbl_calendar_schedule 
(scheduleno    number                 -- 일정관리 번호
,startdate     date                   -- 시작일자
,enddate       date                   -- 종료일자
,subject       varchar2(400)          -- 제목
,color         varchar2(50)           -- 색상
,place         varchar2(200)          -- 장소
,joinuser      varchar2(4000)         -- 공유자	
,content       varchar2(4000)         -- 내용	
,fk_smcatgono  number(8)              -- 캘린더 소분류 번호
,fk_lgcatgono  number(3)              -- 캘린더 대분류 번호
,fk_userid     varchar2(40) not null  -- 캘린더 일정 작성자 유저아이디
,constraint PK_schedule_scheduleno primary key(scheduleno)
,constraint FK_schedule_fk_smcatgono foreign key(fk_smcatgono) 
            references tbl_calendar_small_category(smcatgono) on delete cascade
,constraint FK_schedule_fk_lgcatgono foreign key(fk_lgcatgono) 
            references tbl_calendar_large_category(lgcatgono) on delete cascade	
,constraint FK_schedule_fk_userid foreign key(fk_userid) references tbl_member(userid) 
);
-- Table TBL_CALENDAR_SCHEDULE이(가) 생성되었습니다.

create sequence seq_scheduleno
start with 1
increment by 1
nomaxvalue
nominvalue
nocycle
nocache;
-- Sequence SEQ_SCHEDULENO이(가) 생성되었습니다.

select *
from tbl_calendar_schedule 
order by scheduleno desc;


-- 일정 상세 보기
select SD.scheduleno
     , to_char(SD.startdate,'yyyy-mm-dd hh24:mi') as startdate
     , to_char(SD.enddate,'yyyy-mm-dd hh24:mi') as enddate  
     , SD.subject
     , SD.color
     , nvl(SD.place,'-') as place
     , nvl(SD.joinuser,'공유자가 없습니다.') as joinuser
     , nvl(SD.content,'') as content
     , SD.fk_smcatgono
     , SD.fk_lgcatgono
     , SD.fk_userid
     , M.name
     , SC.smcatgoname
from tbl_calendar_schedule SD 
JOIN tbl_member M
ON SD.fk_userid = M.userid
JOIN tbl_calendar_small_category SC
ON SD.fk_smcatgono = SC.smcatgono
where SD.scheduleno = 21;



------------------- **** >>> Spring Boot Security <<< **** -------------------

---- >>> 회원 테이블(인증 테이블) 생성하기 <<< ------

CREATE TABLE tbl_member_security(
   memberid        VARCHAR2(50)   NOT NULL              -- memberid 가 회원ID 임.
 , passwd          VARCHAR2(200)  NOT NULL              -- passwd 가 암호 임.  단방향 암호화 대상 이므로 컬럼의 길이가 커야함. 
 , enabled         CHAR(1)        DEFAULT '1' NOT NULL  -- enabled 컬럼의 값이 '1' 이면 접근가능
 , name            NVARCHAR2(30)  NOT NULL
 , birthday        VARCHAR2(20)   NOT NULL
 , email           VARCHAR2(200)  NOT NULL              -- 양방향 암호화 대상 이므로 컬럼의 길이가 커야함.
 , mobile          VARCHAR2(200)                        -- 양방향 암호화 대상 이므로 컬럼의 길이가 커야함.
 , postcode        VARCHAR2(10)
 , address         VARCHAR2(200)
 , detail_address  VARCHAR2(200)
 , extra_address   VARCHAR2(200)
 , registerday     DATE DEFAULT SYSDATE
 , modify_date     DATE DEFAULT SYSDATE
 , last_login_date DATE DEFAULT SYSDATE
 , CONSTRAINT PK_tbl_member_security_memberid  PRIMARY KEY(memberid) 
 , CONSTRAINT UQ_tbl_member_security_email   UNIQUE(email) 
);
-- Table TBL_MEMBER_SECURITY이(가) 생성되었습니다.


-- >>> 어쏘러티(권한, 역할) 테이블 생성하기 <<< --
CREATE TABLE tbl_authorities (
   num        NUMBER NOT NULL
 , memberid   VARCHAR2(50) NOT NULL 
 , authority  VARCHAR2(50) NOT NULL  -- authority 컬럼에 입력되는 값은 'ROLE_' 로 시작해야 한다. Spring Boot 프로그램에서는 자동적으로 'ROLE_' 를 붙여준다.  
 ,CONSTRAINT PK_tbl_authorities_num  PRIMARY KEY(num)
 ,CONSTRAINT UQ_tbl_authorities      UNIQUE(memberid, authority)
 ,CONSTRAINT FK_tbl_authorities_memberid  FOREIGN KEY(memberid) REFERENCES tbl_member_security(memberid) ON DELETE CASCADE
);
-- Table TBL_AUTHORITIES이(가) 생성되었습니다.


CREATE SEQUENCE seq_tbl_authorities
START WITH 1
INCREMENT BY 1
NOMAXVALUE
NOMINVALUE
NOCYCLE
NOCACHE;
-- Sequence SEQ_TBL_AUTHORITIES이(가) 생성되었습니다.

SELECT *
FROM tbl_member_security
ORDER BY registerday DESC;


SELECT memberid, name, 
       to_char(last_login_date, 'yyyy-mm-dd hh24:mi:ss') as last_login_date
FROM tbl_member_security;


SELECT * 
FROM tbl_authorities
ORDER BY num ASC;

INSERT INTO tbl_authorities (num, memberid, authority) 
VALUES (seq_tbl_authorities.nextval, 'specialuser1', 'ROLE_USER_SPECIAL');

INSERT INTO tbl_authorities (num, memberid, authority) 
VALUES (seq_tbl_authorities.nextval, 'specialuser2', 'ROLE_USER_SPECIAL');

INSERT INTO tbl_authorities (num, memberid, authority) 
VALUES (seq_tbl_authorities.nextval, 'admin', 'ROLE_USER_SPECIAL');

INSERT INTO tbl_authorities (num, memberid, authority) 
VALUES (seq_tbl_authorities.nextval, 'admin', 'ROLE_ADMIN');

commit;
-- 커밋 완료.

SELECT memberid, authority 
FROM tbl_authorities
ORDER BY memberid ASC, authority ASC;
/*
    admin	        ROLE_ADMIN
    admin	        ROLE_USER
    admin	        ROLE_USER_SPECIAL
    normaluser1	    ROLE_USER
    normaluser2	    ROLE_USER
    specialuser1	ROLE_USER
    specialuser1	ROLE_USER_SPECIAL
    specialuser2	ROLE_USER
    specialuser2	ROLE_USER_SPECIAL
*/


-----------------------------------------------------------------------

--->>> 서울시 따릉이대여소 마스터 정보 <<<---
create table seoul_bicycle_rental
(rntls_id  varchar2(20)   -- 대여소_ID
,addr1   Nvarchar2(100)   -- 주소1
,addr2   Nvarchar2(100)   -- 주소2
,lat     number           -- 위도
,lot     number           -- 경도
);
-- Table SEOUL_BICYCLE_RENTAL이(가) 생성되었습니다.

select *
from seoul_bicycle_rental;

select count(*)    -- 3344
from seoul_bicycle_rental;


select addr1
     , instr(addr1, ' ', 1)+1
     , substr(addr1, instr(addr1, ' ', 1)+1)
     
     , instr(substr(addr1, instr(addr1, ' ', 1)+1), ' ', 1)
     , substr(substr(addr1, instr(addr1, ' ', 1)+1), 1, instr(substr(addr1, instr(addr1, ' ', 1)+1), ' ', 1)-1)
     
     , rntls_id, addr1, addr2, lat, lot
from seoul_bicycle_rental;

select substr(substr(addr1, instr(addr1, ' ', 1)+1), 1, instr(substr(addr1, instr(addr1, ' ', 1)+1), ' ', 1)-1)
     , rntls_id, addr1, addr2, lat, lot
from seoul_bicycle_rental;


SELECT *
FROM 
(
  select substr(substr(addr1, instr(addr1, ' ', 1)+1), 1, instr(substr(addr1, instr(addr1, ' ', 1)+1), ' ', 1)-1) AS GU 
       , rntls_id, addr1, addr2, lat, lot
  from seoul_bicycle_rental
) V
WHERE NOT V.GU LIKE '%구'; 


SELECT GU, COUNT(*) AS CNT
FROM 
(
  select substr(substr(addr1, instr(addr1, ' ', 1)+1), 1, instr(substr(addr1, instr(addr1, ' ', 1)+1), ' ', 1)-1) AS GU 
       , rntls_id, addr1, addr2, lat, lot
  from seoul_bicycle_rental
) V
WHERE V.GU LIKE '%구'
GROUP BY GU
ORDER BY CNT DESC;


WITH A
AS (
    SELECT GU, COUNT(*) AS CNT
    FROM 
    (
      select substr(substr(addr1, instr(addr1, ' ', 1)+1), 1, instr(substr(addr1, instr(addr1, ' ', 1)+1), ' ', 1)-1) AS GU 
           , rntls_id, addr1, addr2, lat, lot
      from seoul_bicycle_rental
    ) V
    WHERE V.GU LIKE '%구'
    GROUP BY GU
    ORDER BY CNT DESC
)
SELECT A.GU, A.CNT, TO_CHAR( ROUND((A.CNT/B.SUMCNT)*100, 1), '990.0') AS PERCENTAGE
FROM A CROSS JOIN (SELECT SUM(A.CNT) AS SUMCNT FROM A) B;






