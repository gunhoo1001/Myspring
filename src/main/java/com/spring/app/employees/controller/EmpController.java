package com.spring.app.employees.controller;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.poi.openxml4j.opc.OPCPackage;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;

import com.spring.app.employees.service.EmpService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor  // @RequiredArgsConstructor는 Lombok 라이브러리에서 제공하는 애너테이션으로, final 필드 또는 @NonNull이 붙은 필드에 대해 생성자를 자동으로 생성해준다.
@RequestMapping(value="/emp/")
public class EmpController {

	// 의존객체를 생성자 주입(DI : Dependency Injection)
	private final EmpService service;
	
	@GetMapping("employeeList")
	public String empManager_employeeList(HttpServletRequest request, Model md) {
		
		// employees 테이블에서 근무중인 사원들의 부서번호 가져오기
		List<String> deptIdList = service.deptIdList();
		
	//	System.out.println("~~~ 확인용 시작 ~~~");
		
	//	for(String deptId : deptIdList) {
	//		System.out.println(deptId);
	//	}
		/*
			-9999
			10
			20
			30
			40
			50
			60
			70
			80
			90
			100
			110
		*/
	//	System.out.println("~~~ 확인용 끝 ~~~");
		
		List<Map<String, String>> employeeList = service.employeeList(); 
		
		md.addAttribute("deptIdList", deptIdList);
	 // request.setAttribute("deptIdList", deptIdList); 와 같은 뜻이다.
		
		md.addAttribute("employeeList", employeeList);
	 // request.setAttribute("employeeList", employeeList); 와 같은 뜻이다.	
		
		return "mycontent2/emp/employeeList";
		//     /WEB-INF/views/mycontent2/emp/employeeList.jsp 파일을 만들어야 한다.
	}
	
	
	@GetMapping("employeeListJSON")
	@ResponseBody
	public List<Map<String, String>> employeeListJSON(@RequestParam(name="str_deptId", defaultValue = "") String str_deptId,
			                                          @RequestParam(name="gender", defaultValue = "") String gender) {
	
		Map<String, Object> paraMap = new HashMap<>();
		
		if(!"".equals(str_deptId)) {
			String[] arr_deptId = str_deptId.split("\\,");
			paraMap.put("arr_deptId", arr_deptId);
		}
		
		if(!"".equals(gender)) {
			paraMap.put("gender", gender);
		}
		
		List<Map<String, String>> employeeList = service.employeeList(paraMap);
		
		return employeeList;
	}
	
	
	// === 웹페이지에서 보여지는 결과물을 Excel 파일로 다운받기 === //
	@PostMapping("downloadExcelFile")
	public String downloadExcelFile(@RequestParam(name="str_deptId", defaultValue = "") String str_deptId,
			                        @RequestParam(name="gender", defaultValue = "") String gender,
			                        Model model) {
		
		Map<String, Object> paraMap = new HashMap<>();
		
		if(!"".equals(str_deptId)) {
			String[] arr_deptId = str_deptId.split("\\,");
			paraMap.put("arr_deptId", arr_deptId);
		}
		
		if(!"".equals(gender)) {
			paraMap.put("gender", gender);
		}
		
		service.employeeList_to_Excel(paraMap, model);
		
		return "excelDownloadView";
		// !!!! "excelDownloadView" 은 com.spring.app.config.ViewConfiguration 파일의 17 라인에서 기술된 bean 의 이름이다. !!!!  
	}
	
	
	
	// === Excel 파일을 업로드 하면 엑셀데이터를 데이터베이스 테이블에 insert 하기 === //
	@PostMapping("uploadExcelFile")
	@ResponseBody
	public Map<String, Integer> uploadExcelFile(MultipartHttpServletRequest mtp_request) {
		
		Map<String, Integer> resultMap = new HashMap<>();
		
		MultipartFile mtp_excel_file = mtp_request.getFile("excel_file");
		
		if(mtp_excel_file != null) {
		
			try {
				// ==== MultipartFile 을 File 로 변환하기 시작 ==== 
				// WAS 의 webapp 의 절대경로를 알아와야 한다.
				HttpSession session = mtp_request.getSession();
				String root = session.getServletContext().getRealPath("/");
				String path = root + "resources"+File.separator+"files";
				
				File excel_file = new File(path+File.separator+mtp_excel_file.getOriginalFilename());
				mtp_excel_file.transferTo(excel_file);
				// ==== MultipartFile 을 File 로 변환하기 끝 ====
								
				OPCPackage opcPackage = OPCPackage.open(excel_file);
				/* 아파치 POI(Apache POI)는 아파치 소프트웨어 재단에서 만든 라이브러리로서 마이크로소프트 오피스파일 포맷을 순수 자바 언어로서 읽고 쓰는 기능을 제공한다. 
				   주로 워드, 엑셀, 파워포인트와 파일을 지원하며 최근의 오피스 포맷인 Office Open XML File Formats(OOXML, 즉 xml 기반의 *.docx, *.xlsx, *.pptx 등) 이나 아웃룩, 비지오, 퍼블리셔 등으로 지원 파일 포맷을 늘려가고 있다. 
				*/
				
				XSSFWorkbook workbook = new XSSFWorkbook(opcPackage);
				
				// 첫번째 시트 불러오기
				XSSFSheet sheet = workbook.getSheetAt(0); 
				
				List<Map<String, String>> paraMapList = new ArrayList<>();
				
				for(int i=1; i<sheet.getLastRowNum()+1; i++) {
					
					Map<String, String> paraMap = new HashMap<>();
					
					XSSFRow row = sheet.getRow(i);
					
					// 행이 존재하지 않으면 건너뛴다.
					if(row == null) {
						continue;
					}
					
					// 행의 1번째 열(사원번호)
					XSSFCell cell = row.getCell(0);
					
					if(cell != null) {
						paraMap.put("employee_id", cellReader(cell));
					}
					
					// 행의 2번째 열(이름)
                    cell = row.getCell(1);
					
					if(cell != null) {
						paraMap.put("first_name", cellReader(cell));
					}
					
					// 행의 3번째 열(성)
					cell = row.getCell(2);
					
					if(cell != null) {
						paraMap.put("last_name", cellReader(cell));
					}
					
					// 행의 4번째 열(이메일)
                    cell = row.getCell(3);
					
					if(cell != null) {
						paraMap.put("email", cellReader(cell));
					}
					
					// 행의 5번째 열(연락처)
                    cell = row.getCell(4);
					
					if(cell != null) {
						paraMap.put("phone_number", cellReader(cell));
					}
					
					// 행의 6번째 열(입사일자)
					cell = row.getCell(5);
					
					if(cell != null) {
						paraMap.put("hire_date", cellReader(cell));
					}
					
					// 행의 7번째 열(직종ID)
					cell = row.getCell(6);
					
					if(cell != null) {
						paraMap.put("job_id", cellReader(cell));
					}
					
					// 행의 8번째 열(기본급여)
                    cell = row.getCell(7);
					
					if(cell != null) {
						paraMap.put("salary", cellReader(cell));
					}
					
					// 행의 9번째 열(커미션퍼센티지)
                    cell = row.getCell(8);
					
					if(cell != null) {
						paraMap.put("commission_pct", cellReader(cell));
					}
					
					// 행의 10번째 열(직속상관사원번호)
                    cell = row.getCell(9);
					
					if(cell != null) {
						paraMap.put("manager_id", cellReader(cell));
					}
					
					// 행의 11번째 열(부서번호)
                    cell = row.getCell(10);
					
					if(cell != null) {
						paraMap.put("department_id", cellReader(cell));
					}
					
					// 행의 12번째 열(주민번호)
                    cell = row.getCell(11);
					
					if(cell != null) {
						paraMap.put("jubun", cellReader(cell));
					}
					
					paraMapList.add(paraMap);
					
				}// end of for----------------------------------------
				
				workbook.close();
				
				int insert_count = service.add_employeeList(paraMapList);
				
				if(insert_count == paraMapList.size()) {
					resultMap.put("result", 1);
				}
				else {
					resultMap.put("result", 0);
				}
				
				excel_file.delete(); // 업로드된 파일 삭제하기 
				
			} catch(Exception e) {
				e.printStackTrace();
				resultMap.put("result", 0);
			}
			
		}
		
		else {
			resultMap.put("result", 0);
		}
		
		return resultMap;
	}
	
	
	@SuppressWarnings("incomplete-switch")
	private static String cellReader(XSSFCell cell) {
		String value = "";
		CellType ct = cell.getCellType();
		if(ct != null) {
			switch(cell.getCellType()) {
				case FORMULA:
					value = cell.getCellFormula()+"";
					break;
				case NUMERIC:
				    value = cell.getNumericCellValue()+"";
				    break;
				case STRING:
				    value = cell.getStringCellValue()+"";
				    break;
				case BOOLEAN:
				    value = cell.getBooleanCellValue()+"";
				    break;
				case ERROR:
				    value = cell.getErrorCellValue()+"";
				    break;
			}
		}
		return value; 
	}
	
	
	
	// ==== 차트 ==== //
	@GetMapping("chart")
	public String empManager_chart(HttpServletRequest request) {
		
		
		return "mycontent2/emp/chart";
		//   /WEB-INF/views/mycontent2/emp/chart.jsp 파일을 만들어야 한다.
	}
	
	
	// 부서별 인원통계
	@GetMapping("chart/employeeCntByDeptname")
	@ResponseBody
	public List<Map<String, String>> employeeCntByDeptname() {
		
		List<Map<String, String>> deptnamePercentageList = service.employeeCntByDeptname();
		
		return deptnamePercentageList;
	}
	
	
	// 성별 인원통계
	@GetMapping("chart/employeeCntByGender")
	@ResponseBody
	public List<Map<String, String>> employeeCntByGender() {
		
		List<Map<String, String>> genderPercentageList = service.employeeCntByGender();
		
		return genderPercentageList;
	}
	
	
	// 성별 입사년도별 통계
	@GetMapping("chart/employeeCntByGenderHireYear")
	@ResponseBody
	public List<Map<String, String>> employeeCntByGenderHireYear() {
		
		List<Map<String, String>> genderHireYearList = service.employeeCntByGenderHireYear();
		
		return genderHireYearList;
	}
	
	
	// 특정부서명에 근무하는 직원들의 성별 인원수 퍼센티지 알아오기
	@GetMapping("chart/genderCntSpecialDeptname")
	@ResponseBody
	public List<Map<String, String>> genderCntSpecialDeptname(@RequestParam(name="deptname") String deptname) {   
		
		List<Map<String, String>> genderPercentageList = service.genderCntSpecialDeptname(deptname);
	
		return genderPercentageList;
	}
	
	
	// 인사관리 페이지별 사용자별 접속통계 가져오기 
	@GetMapping("chart/pageurlUsername")
	@ResponseBody 
	public String pageurlUsername() {
		
		List<Map<String, String>> pageurlUsernameList = service.pageurlUsername();
		/*
		   "pagename":"직원목록"   "name":"관리자"  "cnt":"2"
	   	   "pagename":"직원목록"   "name":"서영학"  "cnt":"1"
	   	   "pagename":"통계차트"   "name":"관리자"  "cnt":"1"
	   	   "pagename":"통계차트"   "name":"서영학"  "cnt":"4"
		*/
		
		JSONObject jsonObj = new JSONObject();  // {}
		
		JSONArray categories = new JSONArray(); // []
		JSONArray series     = new JSONArray(); // []
		
		for(int i=0; i<pageurlUsernameList.size(); i++) {
			
			if(i==0) {
				categories.put(pageurlUsernameList.get(i).get("pagename"));	   
			}
			
			if(i>0 && !pageurlUsernameList.get(i-1).get("pagename").equals(pageurlUsernameList.get(i).get("pagename")) ) { 
				categories.put(pageurlUsernameList.get(i).get("pagename"));
			}
			
			// =============================================================== //
			
			JSONObject sub_jsonObj = new JSONObject(); // {}
			sub_jsonObj.put("name", pageurlUsernameList.get(i).get("name"));
			
			JSONArray data_jsonArr = new JSONArray(); // []
			data_jsonArr.put(Integer.parseInt(pageurlUsernameList.get(i).get("cnt")));
			
			sub_jsonObj.put("data", data_jsonArr);
			
			series.put(sub_jsonObj);
		}// end of for------------------------------------
		
		jsonObj.put("categories", categories);
		jsonObj.put("series", series);
		
        /*
            {
              "categories" : "["직원목록", "통계차트"]"
            , "series"     : "[{"name":"관리자","data":[2]}
                              ,{"name":"서영학","data":[1]}
                              ,{"name":"관리자","data":[1]}
                              ,{"name":"서영학","data":[3]}]"
            }		
        */
		
		return jsonObj.toString();
		/*
          {"series":[{"data":[2],"name":"관리자"}
                    ,{"data":[1],"name":"서영학"}
                    ,{"data":[1],"name":"관리자"}
                    ,{"data":[4],"name":"서영학"}]
          ,"categories":["직원목록","통계차트"]}
		*/
		
	}
	
	
	
}








