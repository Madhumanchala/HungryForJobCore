package com.comunus.hungryForJobCore.service.employeerService;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//import com.comunus.hungryForJobsCore.employeer.Model.JobPosting;
//import com.comunus.hungryForJobsCore.employeer.Model.SearchReq;
//import com.comunus.hungryForJobsCore.exception.CustomException;
//import com.comunus.hungryForJobsCore.model.APIErrorModel;
//import com.comunus.hungryForJobsCore.model.DropDown;
//import com.comunus.hungryForJobsCore.model.JobPlan;
//import com.comunus.hungryForJobsCore.model.ResponseModel;
//import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
//import com.comunus.hungryForJobsCore.service.SignUpServiceImpl;

import com.comunus.hungryForJobCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.DropDown;
import com.comunus.hungryForJobCore.model.JobPlan;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.service.SignUpServiceImpl;
import com.comunus.hungryForJobCore.util.EmailUtil;
import com.mysql.cj.x.protobuf.MysqlxCrud.Collection;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
@Transactional
public class JobPostingEmployerServiceImpl implements JobPostingEmployerService{

	@Autowired
	JdbcTemplate jdbcTemplate;
	
	@Autowired
	SignUpServiceImpl signupService;
	
	@Autowired
	EmailUtil emailUtil;
	
	// reused mathod by mahendra ****************** start ***************
	public List<DropDown> fetchDetailsjob(String procName,String type)
	{
		List<DropDown> fetchData = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag", type);
			
			Map<String, Object> out = simpleJdbcCall.withProcedureName(procName).execute(in);
			if((Integer) out.get("sp_status") == 0)
			{
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					DropDown dropdown = new DropDown();
					dropdown.setId((Integer) map.get("id"));
					dropdown.setName(map.get("name").toString());
					fetchData.add(dropdown);
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception =====in===proc name="+procName +"== type="+type+"  "+e.getMessage());
			// TODO: handle exception
		}
		return fetchData;
	}
//	************************* End ****************************
	
	public ServiceResponseWrapperModel<ResponseModel> saveJobPost(JobPosting jobPost) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		log.info("service called of saveJobPost"+jobPost);
		String userId=jobPost.getUserId();
		String CompanyId=jobPost.getCompanyId();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jobPost)).addValue("flag", "I");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_JOB_POSTING_DETAILS").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
								
				response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			
			if(response.getErrors().getErrorCode().equals("0000"))
			{
				SimpleJdbcCall simpleJdbcCall_1 = new SimpleJdbcCall(jdbcTemplate);
				MapSqlParameterSource in_1 = new MapSqlParameterSource();
				JSONObject json = new JSONObject();
				json.put("companyId", CompanyId);
				json.put("userId", userId);
				String jsonString = json.toString();
				in_1.addValue("Json_data",jsonString);
				in_1.addValue("flag","employerposting");
				Map<String, Object> out_1 = simpleJdbcCall_1.withProcedureName("HFJ_SEARCH_INUP").execute(in_1);
				log.info(out_1);
				log.info(out_1.get("sp_status"));
				log.info(out_1.get("message"));

				if ((Integer) out_1.get("sp_status") == 0) {
									
					response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
				} else {
					log.info(out_1.get("sp_status"));
					log.info(out_1.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111","Error occured in service in saveJobPost"));
			log.info("Error is occured"+e.getMessage());
			
			// TODO: handle exception
		}
		return response;
	}

	
	public ServiceResponseWrapperModel<ResponseModel> jobPost() {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		log.info("service called of jobPost");
		try {
			
			resp.setJobPostingSkills(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAS")); // fAS fetch all skills
			resp.setJobPostingIndustry(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAJC")); // fAS fetch all job categories
			resp.setJobPostingDepartment(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAD")); // fAD fetch all Departments
			resp.setJobPostingLocation(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAL"));  // fAD fetch all Locations
//			resp.setJobPostingRole(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAR"));  // fAD fetch all role
			resp.setJobPostingEducationQualification(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAE")); // fAD fetch all Education
			resp.setInternPerksAndBenefits(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAPB")); // fAD fetch all Perks Benefits
			response.setErrors(new APIErrorModel("0000","Successfully Fetched Data"));
			response.setData(resp);
			
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111","Error occured in service in saveJobPost"));
			log.info("Error is occured"+e.getMessage());
			
			// TODO: handle exception
		}
		return response;
	}
	
	
	public ServiceResponseWrapperModel<ResponseModel> fetchSkillFramework(JobPosting jobPost) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		List<DropDown> fetchData = new ArrayList<>();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in=null;
			
			if(jobPost.getType().equals("role"))
			{
				 in = new MapSqlParameterSource().addValue("Json_data",new JSONObject(jobPost)).addValue("flag", "FAR");  // fetch all role   

			}else
			{
				 in = new MapSqlParameterSource().addValue("Json_data",new JSONObject(jobPost)).addValue("flag", "FASF");  // fetch all skills framework  
			}
			
			
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_JOB_POSTING_DETAILS").execute(in);
			if((Integer) out.get("sp_status") == 0)
			{
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					DropDown dropdown = new DropDown();
					dropdown.setId((Integer) map.get("id"));
					dropdown.setName(map.get("name").toString());
					fetchData.add(dropdown);
				}
			}
			
			resp.setJobPostingSkillsFramework(fetchData);
			response.setErrors(new APIErrorModel("0000", "Fetched Sucessfully"));
			response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111","Error occured in service in saveJobPost"));
			log.info("Exception occured"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}
	
	public ServiceResponseWrapperModel<ResponseModel> saveJobPostInternship(JobPosting jobPost) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		log.info("service called of saveJobPost"+jobPost);
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jobPost)).addValue("flag", "Insert_JI"); // save internship posting job

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_JOB_POSTING_DETAILS").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
								
				response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111","Error occured in service in saveJobPost"));
			log.info("Error is occured"+e.getMessage());
			
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> searchCandidates(String userid) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		Dashboard dash = new Dashboard();
		log.info("service called of search candidates");
		try {
			
			resp.setJobPostingSkills(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAS")); // fAS fetch all skills
			resp.setJobPostingLocation(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAL"));  // fAD fetch all Locations
			resp.setInstitute(signupService.fetchDropDownData("getInstitute"));
			resp.setDegreeCourse(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FADC"));  // fetch all degree courses
			resp.setMasterCourse(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAM"));  // fetch all master courses
			resp.setPhdCourse(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAPHD"));   // fetch all the phd courses
			resp.setFetchCompany(fetchDetailsjob("HFJ_JOB_POSTING_DETAILS","FAC"));  // fetch all companys
			response.setErrors(new APIErrorModel("0000","Successfully Fetched Data"));
			String sql="select usermaster.id,usermaster.company_id,usermaster.user_name,usermaster.user_email,usermaster.company_Name,jobplan.clicks,jobplan.searches,jobplan.job_posting from hfj_company_user_master  usermaster\r\n"
					+ "left outer join hfj_job_plan jobplan on jobplan.companyId=usermaster.company_id\r\n"
					+ "where usermaster.id=? and jobplan.status=1";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,userid);
			for (Map<String, Object> map : rows) {
				
				dash.setUserId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
				dash.setCompanyId(Optional.ofNullable(map.get("company_id")).map(Object::toString).orElse(""));
				dash.setUserName(Optional.ofNullable(map.get("user_name")).map(Object::toString).orElse(""));
				dash.setEmailId(Optional.ofNullable(map.get("user_email")).map(Object::toString).orElse(""));
				dash.setCompanyName(Optional.ofNullable(map.get("company_Name")).map(Object::toString).orElse(""));
				dash.setCredits(Optional.ofNullable(map.get("clicks")).map(Object::toString).orElse("0"));
				dash.setPost(Optional.ofNullable(map.get("job_posting")).map(Object::toString).orElse("0"));
				dash.setSearch(Optional.ofNullable(map.get("searches")).map(Object::toString).orElse("0"));
			}
			resp.setUserdetails(dash);
			response.setData(resp);
			
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111","Error occured in service in search candidates"));
			log.info("Error is occured"+e.getMessage());
			
			// TODO: handle exception
		}
		return response;
	}
	
	public List<Map<String, Object>> SearchSkill(SearchReq searchReq,String type) {
		try {
//			List<String> skillList = Arrays.asList(searchReq.getSkill());
			String[] skillList=null;
			StringBuilder sql=null;
			if(type.equals("skills"))
			{
				skillList=searchReq.getSkill().split(",");
				sql = new StringBuilder("SELECT tech_name FROM master_technology WHERE tech_id IN (");
				for (int i = 0; i < skillList.length; i++) {
					sql.append("?");
					if (i < skillList.length - 1) {
						sql.append(", ");
					}
				}
				sql.append(")");

			}else if(type.equals("location"))
			{
				skillList=searchReq.getLocation().split(",");
				sql= new StringBuilder("SELECT city_name FROM master_cities WHERE city_id IN (");
				for (int i = 0; i < skillList.length; i++) {
					sql.append("?");
					if (i < skillList.length - 1) {
						sql.append(", ");
					}
				}
				sql.append(")");
			}else if(type.equals("course"))
			{
				if(searchReq.getCourse() == null)
				{
					return null;
				}else
				{
					skillList=searchReq.getCourse().split(",");
					sql= new StringBuilder("SELECT course_name FROM master_course WHERE course_id IN (");
					for (int i = 0; i < skillList.length; i++) {
						sql.append("?");
						if (i < skillList.length - 1) {
							sql.append(", ");
						}
					}
					sql.append(")");
				}
				
			}else if(type.equals("university"))
			{
				if(searchReq.getInstitute()==null)
				{
					return null;
				}else
				{
					skillList=searchReq.getInstitute().split(",");
					sql= new StringBuilder("SELECT inst_name FROM master_institutes WHERE inst_id IN (");
					for (int i = 0; i < skillList.length; i++) {
						sql.append("?");
						if (i < skillList.length - 1) {
							sql.append(", ");
						}
					}
					sql.append(")");
				}
			}else if(type.equals("permanentskills"))
			{
				if(searchReq.getRequiredSkills()!=null)
				{
					skillList=searchReq.getRequiredSkills().split(",");
					sql = new StringBuilder("SELECT tech_name FROM master_technology WHERE tech_id IN (");
					for (int i = 0; i < skillList.length; i++) {
						sql.append("?");
						if (i < skillList.length - 1) {
							sql.append(", ");
						}
					}
					sql.append(")");
				}
			}
			else 
			{
				return null;
			}
			
			List<Object> params = new ArrayList<>();
			if(skillList!=null)
			{
				Collections.addAll(params, skillList);
				List<Map<String, Object>> queryForList = jdbcTemplate.queryForList(sql.toString(), params.toArray());
				log.info(queryForList);
				return queryForList;
			}else
			{
				return Collections.emptyList();
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured ==== "+e.getMessage());			
			return null;
		}

	}
	
//	public List<Map<String, Object>> SearchCandidate(SearchReq searchReq) {
//		try {
//			List<String> skillList = Arrays.asList(searchReq.getSkill());
//			List<String> locationList = Arrays.asList(searchReq.getLocation());
//			List<String> companyNames = Arrays.asList(searchReq.getCompany());
//			String noticePeriod = searchReq.getNoticePeriod();
//			String gender = searchReq.getGender();
//
//			StringBuilder sql = new StringBuilder("SELECT DISTINCT\n" + "    cs.tech_id,\n"
//					+ "    cpd.candidate_id,\n"+ "    cpd.candidate_name,\n" + "    cpd.profile_image,\n" + "    cpd.alternate_mobile,\n"
//					+ "    GROUP_CONCAT(DISTINCT city.city_name ORDER BY city.city_name) AS city_names,\n"
//					+ "    GROUP_CONCAT(DISTINCT cs.tech_id ORDER BY cs.tech_id) AS tech_id,\n"
//					+ "    ccd.current_location,\n" + "    ccd.total_exp_years,\n" + "    ccd.total_exp_months,\n"
//					+ "    ccd.expected_ctc,\n"
//					+ "    GROUP_CONCAT(DISTINCT mcour.course_name ORDER BY mcour.course_name) AS course_names,\n"
//					+ "    GROUP_CONCAT(DISTINCT minst.inst_name ORDER BY minst.inst_name) AS inst_names,\n"
//					+ "    GROUP_CONCAT(DISTINCT educ.course_end_year ORDER BY educ.course_end_year) AS course_end_years,\n"
//					+ "    GROUP_CONCAT(DISTINCT tech.tech_name ORDER BY tech.tech_name) AS tech_names\n" + "FROM \n"
//					+ "    hfj_candidate_personal_details cpd\n" + "JOIN \n"
//					+ "    hfj_candidate_career_details ccd ON cpd.candidate_id = ccd.candidate_id\n"
//					+ "JOIN \n"
//					+ "    hfj_candidate_preferred_location cpl ON cpd.candidate_id = cpl.candidate_id\n"
//					+ "JOIN \n"
//					+ "    hfj_candidate_employment_details ced ON cpd.candidate_id = ced.candidate_id\n"
//					+ "JOIN \n" + "    hfj_candidate_skills cs ON cpd.candidate_id = cs.candidate_id\n"
//					+ "LEFT OUTER JOIN \n"
//					+ "    hfj_candidate_education_details educ ON cpd.candidate_id = educ.candidate_id\n"
//					+ "LEFT OUTER JOIN \n" + "    master_course mcour ON mcour.course_id = educ.course\n"
//					+ "LEFT OUTER JOIN \n"
//					+ "    master_institutes minst ON minst.inst_id = educ.university\n"
//					+ "LEFT OUTER JOIN \n"
//					+ "    hfj_candidate_preferred_location loc ON loc.candidate_id = cpd.candidate_id\n"
//					+ "LEFT OUTER JOIN \n" + "    master_cities city ON city.city_id = loc.location_id\n"
//					+ "LEFT OUTER JOIN \n"
//					+ "    hfj_candidate_skills skills ON skills.candidate_id = cpd.candidate_id\n"
//					+ "LEFT OUTER JOIN \n"
//					+ "    master_technology tech ON tech.tech_id = skills.tech_id\n" + "WHERE\n"
//					+ "    (cs.tech_id IN (");
//
//			for (int i = 0; i < skillList.size(); i++) {
//				sql.append("?");
//				if (i < skillList.size() - 1) {
//					sql.append(", ");
//				}
//			}
//
//			sql.append(")) AND\n" + "    (ccd.total_exp_years BETWEEN ? AND ?) AND\n" + "    (cpl.location_id IN (");
//
//			for (int i = 0; i < locationList.size(); i++) {
//				sql.append("?");
//				if (i < locationList.size() - 1) {
//					sql.append(", ");
//				}
//			}
//
//			sql.append("))");
//
//			if (searchReq.getMinSal() != null && searchReq.getMaxSal() != null) {
//				sql.append(" AND\n" + "    (ccd.expected_ctc BETWEEN ? AND ?)");
//			}
//
//			if (companyNames != null && !companyNames.isEmpty()) {
//				companyNames = companyNames.stream().filter(company -> company != null).collect(Collectors.toList());
//				if (!companyNames.isEmpty()) {
//					sql.append(" AND\n" + "    (ced.company_name IN (");
//					for (int i = 0; i < companyNames.size(); i++) {
//						sql.append("?");
//						if (i < companyNames.size() - 1) {
//							sql.append(", ");
//						}
//					}
//					sql.append("))");
//				}
//			}
//
//			if (searchReq.getNoticePeriod() != null) {
//				sql.append(" AND\n" + "    ((ccd.serving_notice_period=?) OR (ccd.notice_period=?))");
//			}
//
//			if (searchReq.getGender() != null) {
//				sql.append(" AND\n" + "    (cpd.gender=?)");
//			}
//
//			if (sql.toString().endsWith("AND\n")) {
//				sql.setLength(sql.length() - 4);
//			}
//
//			sql.append("\nGROUP BY\n" + "    cpd.candidate_id,\n" + "    cpd.candidate_name,\n"
//					+ "    cpd.profile_image,\n" + "    cpd.alternate_mobile,\n" + "    ccd.current_location,\n"
//					+ "    ccd.total_exp_years,\n" + "    ccd.total_exp_months,\n" + "    cs.tech_id,\n"
//					+ "    ccd.expected_ctc");
//
//			List<Object> params = new ArrayList<>(skillList);
//			params.add(searchReq.getMinExp());
//			params.add(searchReq.getMaxExp());
//			params.addAll(locationList);
//
//			if (searchReq.getMinSal() != null && searchReq.getMaxSal() != null) {
//				params.add(searchReq.getMinSal());
//				params.add(searchReq.getMaxSal());
//			}
//
//			if (companyNames != null && !companyNames.isEmpty()) {
//				params.addAll(companyNames);
//			}
//
//			if (searchReq.getNoticePeriod() != null) {
//				params.add(searchReq.getNoticePeriod());
//				params.add(searchReq.getNoticePeriod());
//			}
//
//			if (searchReq.getGender() != null) {
//				params.add(searchReq.getGender());
//			}
//
//			List<Map<String, Object>> queryForList = jdbcTemplate.queryForList(sql.toString(), params.toArray());
//
////			log.info(queryForList);
////			log.info(queryForList);
//
//			return queryForList;
//
//		} catch (Exception e) {
//			e.printStackTrace();
//			log.error("Error executing search query: ", e);
//			return null;
//		}
//		
//	}
	
	public List<Map<String, Object>> SearchCandidatetest(SearchReq searchReq) {
		List<Map<String, Object>> queryForList=null;
		List<Object> params = new ArrayList<>();
		try {
			
			StringBuilder query = new StringBuilder();
			query.append("SELECT ")
			     .append("personalDetails.candidate_id, ")
			     .append("personalDetails.candidate_name, ")
			     .append("personalDetails.alternate_mobile, ")
			     .append("CONCAT(carrerDetails.total_exp_years, '.', carrerDetails.total_exp_months, ' Years') AS totalExperience, ")
			     .append("carrerDetails.current_location, ")
			     .append("carrerDetails.current_ctc, ")
			     .append("carrerDetails.expected_ctc, ")
			     .append("personalDetails.profile_image, ")
			     .append("GROUP_CONCAT(DISTINCT city.city_name ORDER BY city.city_name SEPARATOR ', ') AS city_names, ")
			     .append("GROUP_CONCAT(DISTINCT technology.tech_name ORDER BY technology.tech_name SEPARATOR ', ') AS skills_name, ")
			     .append("masterCourse.course_name, ")
			     .append("masterInstitute.inst_name, ")
			     .append("educationDetails.course_end_year, ")
			     .append("usermaster.last_login, ")
			     .append("usermaster.created_date ")
			     .append("FROM hfj_candidate_personal_details personalDetails ")
			     .append("LEFT OUTER JOIN hfj_candidate_career_details carrerDetails ")
			     .append("ON carrerDetails.candidate_id = personalDetails.candidate_id ")
			     .append("LEFT OUTER JOIN hfj_candidate_preferred_location prefLocation ")
			     .append("ON prefLocation.candidate_id = personalDetails.candidate_id ")
			     .append("LEFT OUTER JOIN master_cities city ")
			     .append("ON city.city_id = prefLocation.location_id ")
			     .append("LEFT OUTER JOIN hfj_candidate_skills skills ")
			     .append("ON skills.candidate_id = personalDetails.candidate_id ")
			     .append("LEFT OUTER JOIN master_technology technology ")
			     .append("ON technology.tech_id = skills.tech_id ")
			     .append("LEFT OUTER JOIN hfj_candidate_education_details educationDetails ")
			     .append("ON educationDetails.candidate_id = personalDetails.candidate_id ")
			     .append("LEFT OUTER JOIN master_course masterCourse ")
			     .append("ON masterCourse.course_id = educationDetails.course ")
			     .append("LEFT OUTER JOIN master_institutes masterInstitute ")
			     .append("ON masterInstitute.inst_id = educationDetails.university ")
			     .append("LEFT OUTER JOIN hfj_candidate_employment_details employmentDetails ")
			     .append("ON employmentDetails.candidate_id = personalDetails.candidate_id ")
			     .append("LEFT OUTER JOIN hfj_master_company masterCompany ")
			     .append("ON masterCompany.id = employmentDetails.company_name ")
			     .append("LEFT OUTER JOIN hfj_candidate_user_master usermaster ")
			     .append("ON personalDetails.candidate_id=usermaster.candidate_id");
				

			// Initialize condition check
			boolean hasCondition = false;

			if (Optional.ofNullable(searchReq.getSkill()).filter(skill -> !skill.isEmpty()).isPresent()) {
//				query.append(" WHERE FIND_IN_SET(skills.tech_id, ?) ");
			    query.append(" WHERE exists(")
		         .append("SELECT 1  FROM hfj_candidate_skills skills WHERE skills.candidate_id=personalDetails.candidate_id AND FIND_IN_SET(skills.tech_id, ?)) ");
				params.add(searchReq.getSkill());
			    hasCondition = true;	
			}
			
			if("YES".equals(searchReq.getReadyToLocate()))
			{
				if (Optional.ofNullable(searchReq.getLocation()).filter(location -> !location.isEmpty()).isPresent()) {
					query.append(hasCondition ? " AND " : " WHERE ");
					query.append(" exists( ")
			         .append("SELECT  1 FROM hfj_candidate_preferred_location prefLocation WHERE prefLocation.candidate_id=personalDetails.candidate_id AND FIND_IN_SET(prefLocation.location_id, ?)) ");
//					query.append(" FIND_IN_SET(prefLocation.location_id, ?) ");
					params.add(searchReq.getLocation());
				}
			}else
			{
				if (Optional.ofNullable(searchReq.getLocation()).filter(location -> !location.isEmpty()).isPresent()) {
					query.append(hasCondition ? " AND " : " WHERE ");
					String placeholders = searchReq.getLocationName().stream().map(loc -> "?").collect(Collectors.joining(", "));
					query.append(" carrerDetails.current_location IN (" + placeholders + ") ");
					params.addAll(searchReq.getLocationName());
				}
			}
			
			if (Optional.ofNullable(searchReq.getMinExp()).filter(minexp -> !minexp.isEmpty()).isPresent() && Optional.ofNullable(searchReq.getMaxExp()).filter(maxp -> !maxp.isEmpty()).isPresent()) {
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" CAST(CONCAT(carrerDetails.total_exp_years, '.',carrerDetails.total_exp_months) AS DECIMAL(5,2))  between ? and ? ");
				params.add(searchReq.getMinExp());
				params.add(searchReq.getMaxExp());
			}
			
			if(Optional.ofNullable(searchReq.getMinSal()).filter(minsal -> !minsal.isEmpty()).isPresent() && Optional.ofNullable(searchReq.getMaxSal()).filter(maxsal -> !maxsal.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append("carrerDetails.current_ctc between ? and ?");
				params.add(searchReq.getMinSal());
				params.add(searchReq.getMaxSal());
			}
			
			if(Optional.ofNullable(searchReq.getCompany()).filter(company -> !company.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" FIND_IN_SET(employmentDetails.company_name, ?) ");
				params.add(searchReq.getCompany());
			}
			
			if(Optional.ofNullable(searchReq.getNoticePeriod()).filter(noticePeriod -> !noticePeriod.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
////				query.append(" carrerDetails.notice_period between 1 and ?  ");
//				query.append(" ( (carrerDetails.last_working_date IS NULL AND carrerDetails.notice_period BETWEEN 1 AND ?) ")
////			     .append(" OR (carrerDetails.last_working_date IS NOT NULL AND carrerDetails.notice_period BETWEEN 1 AND ? ")
////			     .append(" AND carrerDetails.last_working_date <= CURRENT_DATE) ) ");
//			     .append(" OR (carrerDetails.last_working_date IS NOT NULL AND ")
//			     .append("DATEDIFF(CURRENT_DATE, carrerDetails.last_working_date) BETWEEN 1 AND ?");
//				if(maxNoticePeriod == 365)
//				{
//					query.append(" AND carrerDetails.serving_notice_period='YES' ");
//				}
////				AND carrerDetails.last_working_date <= curdate()
////				carrerDetails.serving_notice_period='YES' AND
				String[] noticeperiod= searchReq.getNoticePeriod().split(",");
				int maxNoticePeriod = Arrays.stream(noticeperiod)
		                .mapToInt(Integer::parseInt)
		                .max()
		                .orElse(0); // Default to 0 if array is empty
				query.append(" ( (carrerDetails.last_working_date IS NULL AND carrerDetails.notice_period BETWEEN 1 AND ?) ")
				     .append(" OR (carrerDetails.last_working_date IS NOT NULL AND ")
				     .append(" DATEDIFF(CURRENT_DATE, carrerDetails.last_working_date) BETWEEN 1 AND ?) ");

				if (maxNoticePeriod == 365) {
				    query.append(" AND carrerDetails.serving_notice_period='YES' ");
				}

				// Close the condition properly
				query.append(" ) "); 
				params.add(maxNoticePeriod);
				params.add(maxNoticePeriod);
			}
			
			if(Optional.ofNullable(searchReq.getHighestQualification()).filter(highestqualification -> !highestqualification.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" educationDetails.qualification_type=? ");
				params.add(searchReq.getHighestQualification());
			}
			
			if(Optional.ofNullable(searchReq.getCourse()).filter(course -> !course.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" educationDetails.course=? ");
				params.add(searchReq.getCourse());
			}
			
			if(Optional.ofNullable(searchReq.getSpecialization()).filter(specialization -> !specialization.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" educationDetails.specialization=? ");
				params.add(searchReq.getSpecialization());
			}
			
			if(Optional.ofNullable(searchReq.getCourseType()).filter(coursetype -> !coursetype.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" educationDetails.course_type=? ");
				params.add(searchReq.getCourseType());
			}
			
			if(Optional.ofNullable(searchReq.getInstitute()).filter(insitute -> !insitute.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" educationDetails.university=? ");
				params.add(searchReq.getInstitute());
			}
			
			if(Optional.ofNullable(searchReq.getGender()).filter(gender -> !gender.isEmpty()).isPresent())
			{
				query.append(hasCondition ? " AND " : " WHERE ");
				query.append(" personalDetails.gender=? ");
				params.add(searchReq.getGender());
			}
			
//			if(Optional.ofNullable(searchReq.getReadyToLocate()).filter(readytoLocate -> !readytoLocate.isEmpty()).isPresent())
//			{
//				query.append(hasCondition ? " AND " : " WHERE ");
//				query.append(" carrerDetails.ready_to_relocate=? ");
//				params.add(searchReq.getReadyToLocate());
//			}
			

			query.append(" GROUP BY \r\n"
			        + "    personalDetails.candidate_id, \r\n"
			        + "    personalDetails.candidate_name, \r\n"
			        + "    carrerDetails.total_exp_years, \r\n"
			        + "    carrerDetails.total_exp_months, \r\n"
			        + "    carrerDetails.current_location, \r\n"
			        + "    carrerDetails.current_ctc, \r\n"
			        + "    carrerDetails.expected_ctc,\r\n"
			        + "    personalDetails.profile_image,\r\n"
			        + "    masterCourse.course_name,\r\n"
			        + "    masterInstitute.inst_name,\r\n"
			        + "    educationDetails.course_end_year,\r\n"  
			        + "    personalDetails.alternate_mobile;");

			
			 queryForList = jdbcTemplate.queryForList(query.toString(),params.toArray());



		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error executing search query: ", e);
			return null;
		}
		
		return queryForList;
		
	}
	
//	public List<Map<String, Object>> SearchCandidatetest(SearchReq searchReq) {
//	    List<Map<String, Object>> queryForList = null;
//	    List<Object> params = new ArrayList<>();
//
//	    try {
//	        StringBuilder query = new StringBuilder();
//	        query.append("SELECT ")
//	             .append("personalDetails.candidate_id, ")
//	             .append("personalDetails.candidate_name, ")
//	             .append("personalDetails.alternate_mobile, ")
//	             .append("CONCAT(carrerDetails.total_exp_years, '.', carrerDetails.total_exp_months, ' Years') AS totalExperience, ")
//	             .append("carrerDetails.current_location, ")
//	             .append("carrerDetails.current_ctc, ")
//	             .append("carrerDetails.expected_ctc, ")
//	             .append("personalDetails.profile_image, ")
//	             .append("GROUP_CONCAT(DISTINCT city.city_name ORDER BY city.city_name SEPARATOR ', ') AS city_names, ")
//	             .append("GROUP_CONCAT(DISTINCT technology.tech_name ORDER BY technology.tech_name SEPARATOR ', ') AS skills_name, ")
//	             .append("masterCourse.course_name, ")
//	             .append("masterInstitute.inst_name, ")
//	             .append("educationDetails.course_end_year, ")
//	             .append("usermaster.last_login, ")
//	             .append("usermaster.created_date ")
//	             .append("FROM hfj_candidate_personal_details personalDetails ")
//	             .append("LEFT JOIN hfj_candidate_career_details carrerDetails ON carrerDetails.candidate_id = personalDetails.candidate_id ")
//	             .append("LEFT JOIN hfj_candidate_preferred_location prefLocation ON prefLocation.candidate_id = personalDetails.candidate_id ")
//	             .append("LEFT JOIN master_cities city ON city.city_id = prefLocation.location_id ")
//	             .append("LEFT JOIN hfj_candidate_skills skills ON skills.candidate_id = personalDetails.candidate_id ")
//	             .append("LEFT JOIN master_technology technology ON technology.tech_id = skills.tech_id ")
//	             .append("LEFT JOIN hfj_candidate_education_details educationDetails ON educationDetails.candidate_id = personalDetails.candidate_id ")
//	             .append("LEFT JOIN master_course masterCourse ON masterCourse.course_id = educationDetails.course ")
//	             .append("LEFT JOIN master_institutes masterInstitute ON masterInstitute.inst_id = educationDetails.university ")
//	             .append("LEFT JOIN hfj_candidate_employment_details employmentDetails ON employmentDetails.candidate_id = personalDetails.candidate_id ")
//	             .append("LEFT JOIN hfj_master_company masterCompany ON masterCompany.id = employmentDetails.company_name ")
//	             .append("LEFT JOIN hfj_candidate_user_master usermaster ON personalDetails.candidate_id = usermaster.candidate_id ");
//
//	        // Initialize condition tracking
//	        boolean hasCondition = false;
//
//	        // Filter by skills
//	        if (Optional.ofNullable(searchReq.getSkill()).filter(skill -> !skill.isEmpty()).isPresent()) {
//	            query.append(" WHERE EXISTS (SELECT 1 FROM hfj_candidate_skills skills WHERE skills.candidate_id = personalDetails.candidate_id AND FIND_IN_SET(skills.tech_id, ?)) ");
//	            params.add(searchReq.getSkill());
//	            hasCondition = true;
//	        }
//
//	        // Filter by location
//	        if (Optional.ofNullable(searchReq.getLocation()).filter(location -> !location.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//
//	            if ("YES".equals(searchReq.getReadyToLocate())) {
//	                query.append(" EXISTS (SELECT 1 FROM hfj_candidate_preferred_location prefLocation WHERE prefLocation.candidate_id = personalDetails.candidate_id AND FIND_IN_SET(prefLocation.location_id, ?)) ");
//	                params.add(searchReq.getLocation());
//	            } else {
////	            	List<String> namesOfskills=searchReq.getSkillsName();
////	                String placeholders = searchReq.getSkillsName().stream().map(loc -> "?").collect(Collectors.joining(", "));
//////	                String skillsName = searchReq.getSkillsName().stream().map(loc -> loc).collect(Collectors.joining(", "));
////	                query.append(" carrerDetails.current_location IN (" + placeholders + ") ");
////	                params.addAll(namesOfskills);
//	            	
//	            	List<String> namesOfSkills = searchReq.getSkillsName();
//
//	            	if (!namesOfSkills.isEmpty()) {  // 
//	            	    String placeholders = namesOfSkills.stream().map(s -> "?").collect(Collectors.joining(", "));
//
//	            	    query.append(" carrerDetails.current_location IN (" + placeholders + ") ");
//	            	    params.addAll(namesOfSkills);  //
//	            	}
//	            }
//	            hasCondition = true;
//	        }
//
//	        // Filter by experience range
//	        if (Optional.ofNullable(searchReq.getMinExp()).filter(minexp -> !minexp.isEmpty()).isPresent() &&
//	            Optional.ofNullable(searchReq.getMaxExp()).filter(maxexp -> !maxexp.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" CAST(CONCAT(carrerDetails.total_exp_years, '.', carrerDetails.total_exp_months) AS DECIMAL(5,2)) BETWEEN ? AND ? ");
//	            params.add(searchReq.getMinExp());
//	            params.add(searchReq.getMaxExp());
//	            hasCondition = true;
//	        }
//
//	        // Filter by salary range
//	        if (Optional.ofNullable(searchReq.getMinSal()).filter(minsal -> !minsal.isEmpty()).isPresent() &&
//	            Optional.ofNullable(searchReq.getMaxSal()).filter(maxsal -> !maxsal.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" carrerDetails.current_ctc BETWEEN ? AND ? ");
//	            params.add(searchReq.getMinSal());
//	            params.add(searchReq.getMaxSal());
//	            hasCondition = true;
//	        }
//
//	        // Filter by company
//	        if (Optional.ofNullable(searchReq.getCompany()).filter(company -> !company.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" FIND_IN_SET(employmentDetails.company_name, ?) ");
//	            params.add(searchReq.getCompany());
//	            hasCondition = true;
//	        }
//
//	        // Filter by notice period
//	        if (Optional.ofNullable(searchReq.getNoticePeriod()).filter(noticePeriod -> !noticePeriod.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" carrerDetails.notice_period BETWEEN 1 AND ? ");
//	            params.add(searchReq.getNoticePeriod());
//	            hasCondition = true;
//	        }
//
//	        // Filter by education details
//	        if (Optional.ofNullable(searchReq.getHighestQualification()).filter(qual -> !qual.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" educationDetails.qualification_type = ? ");
//	            params.add(searchReq.getHighestQualification());
//	            hasCondition = true;
//	        }
//
//	        if (Optional.ofNullable(searchReq.getCourse()).filter(course -> !course.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" educationDetails.course = ? ");
//	            params.add(searchReq.getCourse());
//	            hasCondition = true;
//	        }
//
//	        if (Optional.ofNullable(searchReq.getSpecialization()).filter(spec -> !spec.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" educationDetails.specialization = ? ");
//	            params.add(searchReq.getSpecialization());
//	            hasCondition = true;
//	        }
//
//	        if (Optional.ofNullable(searchReq.getCourseType()).filter(type -> !type.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" educationDetails.course_type = ? ");
//	            params.add(searchReq.getCourseType());
//	            hasCondition = true;
//	        }
//
//	        if (Optional.ofNullable(searchReq.getInstitute()).filter(inst -> !inst.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" educationDetails.university = ? ");
//	            params.add(searchReq.getInstitute());
//	            hasCondition = true;
//	        }
//
//	        if (Optional.ofNullable(searchReq.getGender()).filter(gender -> !gender.isEmpty()).isPresent()) {
//	            query.append(hasCondition ? " AND " : " WHERE ");
//	            query.append(" personalDetails.gender = ? ");
//	            params.add(searchReq.getGender());
//	            hasCondition = true;
//	        }
//
//	        // Grouping
//	        query.append(" GROUP BY personalDetails.candidate_id, personalDetails.candidate_name, ")
//	             .append(" carrerDetails.total_exp_years, carrerDetails.total_exp_months, carrerDetails.current_location, ")
//	             .append(" carrerDetails.current_ctc, carrerDetails.expected_ctc, personalDetails.profile_image, ")
//	             .append(" masterCourse.course_name, masterInstitute.inst_name, educationDetails.course_end_year, ")
//	             .append(" personalDetails.alternate_mobile;");
//
//	        queryForList = jdbcTemplate.queryForList(query.toString(), params.toArray());
//
//	    } catch (Exception e) {
//	        log.error("Error executing search query: ", e);
//	    }
//
//	    return queryForList;
//	}


	@Override
	public ServiceResponseWrapperModel<ResponseModel> saveJobPlan(JobPlan jobPlan) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		String status="1111";
		try {
			
			String sql = "Select VALUE from hfj_master_email where KEY_NAME='jobplan.mail.subject'";
			List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql);
			String subject = sqlquery.get(0).get("VALUE").toString();
			String utrdate=Arrays.stream(jobPlan.getUtrDate().split("-")).sorted((a,b) -> -1).collect(Collectors.joining("-"));
			String employername = jobPlan.getContactname();
			String formattedname = Arrays.stream(employername.trim().split(" ")).filter(word -> !word.isEmpty()).map(word -> Character.toUpperCase(word.charAt(0))+ word.substring(1)).collect(Collectors.joining(" "));
			String companyname = jobPlan.getCompanyname();
			String formattedcompanyname = Arrays.stream(companyname.trim().split(" ")).filter(word -> !word.isEmpty()).map(word -> Character.toUpperCase(word.charAt(0))+ word.substring(1)).collect(Collectors.joining(" "));
			String sql1 = "Select VALUE from hfj_master_email where KEY_NAME='jobplan.mail.body'";
			List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql1);
			String body = sqlquery1.get(0).get("VALUE").toString();
			body = body.replaceAll("<employer_name>", formattedname).replaceAll("<employer_utr>", jobPlan.getUtrNo())
					.replaceAll("<employer_companyname>", formattedcompanyname).replaceAll("<employer_mobileno>", jobPlan.getMobileno())
					.replaceAll("<employer_email>", jobPlan.getEmailId()).replaceAll("<employer_planname>", jobPlan.getPlanName())
					.replaceAll("<employer_planamount>", jobPlan.getPlanPrice()).replaceAll("<employer_useraccess>", jobPlan.getPlanUserAccess())
					.replaceAll("<employer_utrno>", jobPlan.getUtrNo()).replaceAll("<employer_utrdate>", utrdate)
					.replaceAll("<employer_gstno>", jobPlan.getGstNo()).replaceAll("<employer_totalamount>", jobPlan.getPlanTotalAmount())
					.replaceAll("<employer_jobpost>", jobPlan.getPlanJobPosting()).replaceAll("<employer_searches>", jobPlan.getPlanSearches())
					.replaceAll("<employer_cv_views>", jobPlan.getPlanCvViews()).replaceAll("<employer_validity>", jobPlan.getPlanValidity());
			
			status=emailUtil.mailSendHtml(jobPlan.getEmailId(), subject, body);
			if("0000".equals(status))
			{
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jobPlan)).addValue("flag", "saveCompanyPlan"); // save internship posting job

				Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_PRICE_MASTER").execute(in);
				log.info(out);
				log.info(out.get("sp_status"));
				log.info(out.get("message"));

				if ((Integer) out.get("sp_status") == 0) {
									
					response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
				} else {
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
			}
			
			
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111","Error occured in service in saveJobPost"));
			log.info("Error is occured"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> employerDownloadResume(JobPosting jobPlan) {

		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		SignUp sign = new SignUp();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(jobPlan)).addValue("flag", "employerDownloadresume"); // save internship posting job

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
			
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-2");
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			if((Integer) out.get("sp_status") == 0)
			{
				for (Map<String, Object> map : d) {
					sign.setFiletype(map.get("file_type")!=null?map.get("file_type").toString():null);
					sign.setResumeFiles(map.get("cv")!=null?(byte[]) map.get("cv"):null);
					sign.setResumeName(map.get("file_name")!=null?map.get("file_name").toString():null);
				}
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
			resp.setSignup(sign);
			response.setData(resp);
		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
			log.info("====download Resume===="+e.getMessage());
		}
		return response;
	}

	

}
