package com.comunus.hungryForJobCore.service;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.DropDown;
import com.comunus.hungryForJobCore.model.EducationDetails;
import com.comunus.hungryForJobCore.model.EmploymentDetailsModel;
import com.comunus.hungryForJobCore.model.OnlineJobApplied;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.model.Skills;
import com.comunus.hungryForJobCore.util.EmailUtil;

/*import com.comunus.hungryForJobsCore.model.APIErrorModel;
import com.comunus.hungryForJobsCore.model.CareerDetails;
import com.comunus.hungryForJobsCore.model.Dashboard;
import com.comunus.hungryForJobsCore.model.DropDown;
import com.comunus.hungryForJobsCore.model.EducationDetails;
import com.comunus.hungryForJobsCore.model.EmploymentDetailsModel;
import com.comunus.hungryForJobsCore.model.OnlineJobApplied;
import com.comunus.hungryForJobsCore.model.ResponseModel;
import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.model.Skills;
import com.comunus.hungryForJobsCore.util.EmailUtil;*/

import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
@Transactional
public class CandidateServieImpl implements CandidateService {

	@Autowired
	JdbcTemplate jdbcTemplate;
	
	@Autowired
	SignUpServiceImpl signupserviceimpl;
	
	@Autowired
	EmailUtil emailutil;
	
	public static String formatToIndianUnits(double amount) {
//        if (amount >= 1000000000000.0) {
//            return String.format("%.2f lakh crore", amount / 1000000000000.0);
//        } 
		if (amount >= 10000000.0) {
			return String.format("%.0f Cr", amount / 10000000);
		} else if (amount >= 100000.0) {
			return String.format("%.0f LPA", amount / 100000);

		} else if (amount >= 10000.0) {
			return String.format("%.0f K", amount / 100000); // Converts ten thousand to fraction of LPA
		} else if (amount >= 1000.0) {
			return String.format("%.0f  K", amount / 1000);
		} else {
			return String.format("%.0f", amount);
		}
	}

	// ************************ start candidate skills name fetching
	// ************************
	public  List<String> getSkillsOfEmployee(int candidateId) {
		List<String> skillsOfEmployee = new ArrayList<>();
		try {
			String sql = "select skill.candidate_id,skill.tech_id,tech.tech_name from  hfj_candidate_skills  skill left outer join  master_technology tech on skill.tech_id=tech.tech_id where candidate_id=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, candidateId);
			for (Map<String, Object> map : rows) {
				skillsOfEmployee.add(map.get("tech_id").toString());
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.info("========= error in getskillsfetchingemployee " + "candidate id " + candidateId + "  "
					+ e.getMessage());
			log.info("Error in fetching in getSkillsOfEmployee");
			// TODO: handle exception
		}
		return skillsOfEmployee;
	}
	// ************************ end candidate skills fetching
	// ************************

	// ************ common insertion of master insitiute mahendra start
	// ***********************
	public String insertInstitute(Map<String, String> educDetails) throws Exception {
		String university = null;
		String sql = "INSERT INTO master_institutes(inst_name, created_by) VALUES (?, ?)";

		// Perform the insert operation
		int rows = jdbcTemplate.update(sql, educDetails.get("newUniversity"), educDetails.get("candidateId"));

		// Check if insert was successful
		if (rows == 1) {
			// Fetch the inserted institute ID
			String sql_1 = "SELECT inst_id FROM master_institutes WHERE inst_name = ?";
			List<Map<String, Object>> result = jdbcTemplate.queryForList(sql_1, educDetails.get("newUniversity"));

			if (!result.isEmpty()) {
				Map<String, Object> map = result.get(0);
				university = map.get("inst_id") != null ? map.get("inst_id").toString() : null;
			}
		} else {
			throw new Exception("Insert failed, please try again");
		}

		return university;
	}
	// ************ common insertion of master insitiute mahendra
	// end***********************

	// ********** start ******** candidate skills according jobposting details

	private List<Dashboard> fetchJobPostingDetailsForSkill(String skill,CareerDetails carrer) {
		List<Dashboard> jobPostingDetails = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

			JSONObject obj = new JSONObject();
			obj.put("skillsCandidate", skill);
			obj.put("candidateId", carrer.getCandidateId());

			String xml = obj.toString();

			MapSqlParameterSource in = new MapSqlParameterSource().addValue("signupXml", xml).addValue("Type",
					"candiateDashboard");

			Map<String, Object> res = simpleJdbcCall.execute(in);
			String errorCode = res.get("errorcode").toString();
			if ("0000".equals(errorCode)) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					Dashboard dash = new Dashboard();
					dash.setId(map.get("ID") != null ? map.get("ID").toString() : null);
					dash.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
					dash.setJobHeading(map.get("job_title") != null ? map.get("job_title").toString() : null);
					dash.setJobDescription(
							map.get("job_description") != null ? map.get("job_description").toString() : null);
					dash.setFromYearExp(map.get("min_exp") != null ? map.get("min_exp").toString() : null);
					dash.setToYearExp(map.get("max_exp") != null ? map.get("max_exp").toString() : null);
					String createdDate = map.get("created_date") != null ? map.get("created_date").toString() : null;
					if (createdDate != null) {
						String[] splitdate = createdDate.split("T");
						dash.setCreatedDate(splitdate[0]);
					} else {
						dash.setCreatedDate("");
					}
					log.info("created date" + dash.getCreatedDate());
					String ctsStart = map.get("min_salary") != null ? map.get("min_salary").toString() : null;
					String ctcEnd = map.get("max_salary") != null ? map.get("max_salary").toString() : null;
					if (ctsStart != null) {
						String convertfromctc = formatToIndianUnits(Double.parseDouble(ctsStart));
						dash.setFromCtc(convertfromctc);
					}
					if (ctcEnd != null) {
						dash.setToCtc(formatToIndianUnits(Double.parseDouble(ctcEnd)));
					}
					dash.setLocation(map.get("location_name") != null ? map.get("location_name").toString() : null);
//					dash.setAreaName(map.get("area_name") != null ? map.get("area_name").toString() : null);
					dash.setIsJobApplied(Optional.ofNullable(map.get("candidate_status")).map(Object::toString)
							.map(value -> "applied").orElse("notApplied"));
					jobPostingDetails.add(dash);
				}
			} else {
				log.info("Error in fetching in fetchJobPostingDetailsForSkill");
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error fetching job details for fetchJobPostingDetailsForSkill: " + skill, e);
		}
		return jobPostingDetails;
	}
	// fetching this skills job are there or not *************

//	@Override
//	public ServiceResponseWrapperModel<CareerDetails> candiateDashboard(CareerDetails user) {
//		// TODO Auto-generated method stub
//		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
//		CareerDetails career = new CareerDetails();
//		List<Dashboard> ALLjobPostingDetails = new ArrayList<>();
//		List<Dashboard> jobPostingDetails = new ArrayList<>();
//		List<Dashboard> searchjobpostdetails = new ArrayList<>();
//		List<String> skillsOfEmployee = new ArrayList<>();
//		try {
//			skillsOfEmployee = getSkillsOfEmployee(Integer.parseInt(user.getCandidateId()));
//			for (String skills : skillsOfEmployee) {
//				jobPostingDetails = fetchJobPostingDetailsForSkill(skills,user);
//				ALLjobPostingDetails.addAll(jobPostingDetails);
//				ALLjobPostingDetails.sort(Comparator.comparing(Dashboard::getCreatedDate).reversed());
//				response.setErrors(new APIErrorModel("0000", "Sucessfully "));
//			}
//			
//			if (user.getJobTitleSearch() != null && !user.getJobTitleSearch().isEmpty()) {
//			    
//				if(user.getPaginationOffSet().equals("0"))
//				{
//						user.setPaginationOffSet("0");
//				}else
//				{
//					user.setPaginationOffSet(String.valueOf((Integer.parseInt(user.getPaginationOffSet()) - 1)*20));
//				}
//				
//				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
//				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(user)).addValue("flag", "postingsearch"); // save internship posting job
//				
//				Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_CANDIDATE_JOBSEARCH").execute(in);
//				log.info(out);
//				log.info(out.get("sp_status"));
//				log.info(out.get("message"));
//
//				List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
//			    if ((Integer) out.get("sp_status") == 0) {
//			        for (Map<String, Object> map : d) {
//			        	Dashboard dash = new Dashboard();
//						dash.setId(map.get("ID") != null ? map.get("ID").toString() : null);
//						dash.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
//						dash.setJobHeading(map.get("job_title") != null ? map.get("job_title").toString() : null);
//						dash.setJobDescription(
//								map.get("job_description") != null ? map.get("job_description").toString() : null);
//						dash.setFromYearExp(
//								map.get("min_exp") != null ? map.get("min_exp").toString() : null);
//						dash.setToYearExp(map.get("max_exp") != null ? map.get("max_exp").toString() : null);
//						String createdDate = map.get("created_date") != null ? map.get("created_date").toString() : null;
//						if (createdDate != null) {
//							String[] splitdate = createdDate.split("T");
//							dash.setCreatedDate(splitdate[0]);
//						} else {
//							dash.setCreatedDate("");
//						}
//						log.info("created date" + dash.getCreatedDate());
//						String ctsStart = map.get("min_salary") != null ? map.get("min_salary").toString() : null;
//						String ctcEnd = map.get("max_salary") != null ? map.get("max_salary").toString() : null;
//						if(ctsStart != null)
//						{
//							String convertfromctc=formatToIndianUnits(Double.parseDouble(ctsStart));
//							dash.setFromCtc(convertfromctc);
//						}
//						if(ctcEnd != null)
//						{
//							dash.setToCtc(formatToIndianUnits(Double.parseDouble(ctcEnd)));
//						}
//						dash.setLocation(map.get("location_name") != null ? map.get("location_name").toString() : null);
//						searchjobpostdetails.add(dash);
//			        }
//			    } else {
//			        log.info("No records found.");
//			    }
//			    
//			    SimpleJdbcCall simpleJdbcCall_1 = new SimpleJdbcCall(jdbcTemplate);
//				SqlParameterSource in_1 = new MapSqlParameterSource().addValue("Json_data", new JSONObject(user)).addValue("flag", "totalpostingcount");
//				
//				Map<String, Object> out_1 = simpleJdbcCall_1.withProcedureName("HFJ_CANDIDATE_JOBSEARCH").execute(in_1);
//				List<Map<String, Object>> d_1 = (List<Map<String, Object>>) out_1.get("#result-set-1");
//				log.info(out_1);
//				log.info(out_1.get("sp_status"));
//				log.info(out_1.get("message"));
//				
//				for (Map<String, Object> map : d_1) {
//					career.setPaginationTotalPages(map.get("total_pages")!=null?map.get("total_pages").toString():"0");
//				}
//			}
//			
//			
//			String sql = "SELECT usermaster.candidate_email,pDetails.candidate_name,pDetails.profile_image FROM HFJ_CANDIDATE_USER_MASTER usermaster left outer join hfj_candidate_personal_details pDetails on pDetails.candidate_id=usermaster.candidate_id WHERE  pDetails.candidate_id=? and usermaster.candidate_id=?";
//			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, user.getCandidateId(),user.getCandidateId());
//			for (Map<String, Object> map : rows) {
//				career.setUserName(map.get("candidate_name")!=null?map.get("candidate_name").toString():null);
//				career.setCandidateEmail(map.get("candidate_email")!=null?map.get("candidate_email").toString():null);
//				if(map.get("profile_image") != null)
//				{
//					byte[] image=(byte[]) map.get("profile_image");
//					byte[] base64Img=Base64.encodeBase64(image);
//					String base64String = new String(base64Img,"UTF-8");
//					career.setBase64ProfileImage(base64String);
//				}
//			
//			}
//			
//			String sql5 = "SELECT SUM(employment + resume  + education + skills + personal + carrer) AS total_all_points FROM  hfj_candidate_profile_points where candidate_id=?";
//			List<Map<String, Object>> rows5 = jdbcTemplate.queryForList(sql5, user.getCandidateId());
//			for (Map<String, Object> map : rows5) {
//				career.setTotalpoints(map.get("total_all_points")!=null?map.get("total_all_points").toString():null);
//			}
//
//			if (user.getJobTitleSearch() != null && !user.getJobTitleSearch().isEmpty()) {  
//				career.setJobPostingDetails(searchjobpostdetails);   //changed
//			}else  
//			{
//				Set<Dashboard> uniqueJobPostingDetails = new LinkedHashSet<>(ALLjobPostingDetails);
//		        List<Dashboard> uniqueJobPostingList = new ArrayList<>(uniqueJobPostingDetails);
//				career.setJobPostingDetails(uniqueJobPostingList);  //changed
//			}
//			career.setAllCities(signupserviceimpl.fetchDropDownData("getAllCitiesDetails"));
//			response.setErrors(new APIErrorModel("0000", "Sucessfully in FETCHING candiateDashboard"));
//			response.setData(career);
//		} catch (Exception e) {
//			response.setErrors(new APIErrorModel("1111", "Failed in FETCHING candiateDashboard"));
//			e.printStackTrace();
//			log.info(" ====== error in candiateDashboard ====" + e.getMessage());
//		}
//		return response;
//	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> candiateDashboard(CareerDetails user) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		CareerDetails career = new CareerDetails();
		List<Dashboard> jobPostingDetails = new ArrayList<>();
		List<String> isJobAppliedList = new ArrayList<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(user))
					.addValue("Type", "getjobpostdetails");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_CANDIDATE_JOBSEARCH").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			List<Map<String, Object>> d1 = (List<Map<String, Object>>) out.get("#result-set-2");
			List<Map<String, Object>> d2 = (List<Map<String, Object>>) out.get("#result-set-3");
			List<Map<String, Object>> d3 = (List<Map<String, Object>>) out.get("#result-set-4");
			List<Map<String, Object>> d4 = (List<Map<String, Object>>) out.get("#result-set-5");

			if ((Integer) out.get("sp_status") == 0) {

				for (Map<String, Object> map : d) {
					career.setTotalpoints(
							map.get("total_all_points") != null ? map.get("total_all_points").toString() : "0");
				}
				for (Map<String, Object> map : d4) {
					isJobAppliedList.add(map.get("job_id") != null ? map.get("job_id").toString() : "0");
				}
				for (Map<String, Object> map : d1) {
					Dashboard dash = new Dashboard();
					dash.setId(Optional.ofNullable(map.get("ID")).map(Object::toString).orElse(""));
					dash.setJobType(Optional.ofNullable(map.get("job_type")).map(Object::toString).orElse(""));
					dash.setCompanyName(Optional.ofNullable(map.get("company_name")).map(Object::toString).orElse(""));
					dash.setJobHeading(Optional.ofNullable(map.get("job_title")).map(Object::toString).orElse(""));
					dash.setFromYearExp(Optional.ofNullable(map.get("min_exp")).map(Object::toString).orElse(""));
					dash.setToYearExp(Optional.ofNullable(map.get("max_exp")).map(Object::toString).orElse(""));
					dash.setSalaryType(Optional.ofNullable(map.get("salary_type")).map(Object::toString).orElse(""));
					dash.setFromCtc(Optional.ofNullable(map.get("min_salary")).map(Object::toString).orElse("0"));
					dash.setToCtc(Optional.ofNullable(map.get("max_salary")).map(Object::toString).orElse("0"));
					dash.setHideSalary(
							Optional.ofNullable(map.get("hide_salary_details")).map(Object::toString).orElse("0"));
					dash.setJobDescription(
							Optional.ofNullable(map.get("job_description")).map(Object::toString).orElse(""));
					dash.setDuration(Optional.ofNullable(map.get("Duration")).map(Object::toString).orElse(""));
					dash.setLocation(Optional.ofNullable(map.get("location_names")).map(Object::toString).orElse(""));
					dash.setNoOfDays(
							Optional.ofNullable(map.get("noOfDays") + " Days Ago").map(Object::toString).orElse(""));
					dash.setInternFromSalary(Optional.ofNullable(map.get("stipend")).map(Object::toString).orElse(""));
					dash.setIsJobApplied(Optional.ofNullable(dash.getId()).filter(isJobAppliedList::contains)
							.map(i -> "applied").orElse(""));
					jobPostingDetails.add(dash);

				}
				for (Map<String, Object> map : d3) {
					career.setUserName(Optional.ofNullable(map.get("candidateName")).map(Object::toString).orElse(""));
					career.setCandidateEmail(
							Optional.ofNullable(map.get("candidate_email")).map(Object::toString).orElse(""));
					if (map.get("profile_image") != null) {
						byte[] image = (byte[]) map.get("profile_image");
						byte[] base64Img = Base64.encodeBase64(image);
						String base64String = new String(base64Img, "UTF-8");
						career.setBase64ProfileImage(base64String);
					}
				}
				for (Map<String, Object> map : d2) {
					career.setPaginationTotalPages(
							Optional.ofNullable(map.get("total")).map(Object::toString).map(Integer::parseInt)
									.map(total -> (int) Math.ceil(total / 10.0)).map(String::valueOf).orElse("1"));
				}

				career.setAllCities(signupserviceimpl.fetchDropDownData("getAllCitiesDetails"));
				career.setJobPostingDetails(jobPostingDetails);

			} else {
				log.info("No records found.");
			}
			response.setErrors(new APIErrorModel("0000", "Sucessfully in FETCHING candiateDashboard"));
			response.setData(career);
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("1111", "Failed in FETCHING candiateDashboard"));
			e.printStackTrace();
			log.info(" ====== error in candiateDashboard ====" + e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> candiateDashboardViewDetails(CareerDetails career) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		Dashboard dash = new Dashboard();
		List<Dashboard> jobPostingdetails = new ArrayList<>();
		List<String> skillsOfEmployee = new ArrayList<>();
		try {

			String sql = "SELECT * FROM ONLINE_JOB_MAPPING_CANDIDATES WHERE job_id=? and candidate_id=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, career.getId(), career.getCandidateId());
			int value = rows.size();
			if (value == 0) {
				career.setFlag(0);
			} else {
				career.setFlag(1);
			}

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("id", career.getId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "candidateViewDetails");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorCode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if ("0000".equals(errorCode)) {
				if (resultSet.size() > 0) {
					for (Map<String, Object> map : resultSet) {
						dash.setId(map.get("ID") != null ? map.get("ID").toString() : null);
						dash.setJobHeading(map.get("job_title") != null ? map.get("job_title").toString() : null);
						dash.setJobDescription(
								map.get("job_description") != null ? map.get("job_description").toString() : null);
						dash.setFromYearExp(map.get("min_exp") != null ? map.get("min_exp").toString() : null);
						dash.setToYearExp(map.get("max_exp") != null ? map.get("max_exp").toString() : null);
//						dash.setFromMonthExp(
//								map.get("exp_from_months") != null ? map.get("exp_from_months").toString() : null);
//						dash.setToMonthExp(
//								map.get("exp_to_months") != null ? map.get("exp_to_months").toString() : null);
						String createdDate = map.get("created_date") != null ? map.get("created_date").toString()
								: null;
						if (createdDate != null) {
							String[] splitdate = createdDate.split("T");
							dash.setCreatedDate(splitdate[0]);
						} else {
							dash.setCreatedDate("");
						}
//						String ctc = map.get("max_ctc") != null ? map.get("max_ctc").toString() : null;
//						String ctsStart = "0";
//						String ctcEnd = "0";
//						if (ctc != null) {
//							if (ctc.contains(".")) {
//								String[] parts = ctc.split("\\.");
//								ctsStart = parts[0];
//								ctcEnd = parts[1];
//							}
//						}
						String ctsStart = map.get("min_salary") != null ? map.get("min_salary").toString() : null;
						String ctcEnd = map.get("max_salary") != null ? map.get("max_salary").toString() : null;
						if (ctsStart != null) {
							String convertfromctc = formatToIndianUnits(Double.parseDouble(ctsStart));
							dash.setFromCtc(convertfromctc);
						}
						if (ctcEnd != null) {
							dash.setToCtc(formatToIndianUnits(Double.parseDouble(ctcEnd)));
						}
//						dash.setFromCtc(ctsStart);
//						dash.setToCtc(ctcEnd);
						dash.setLocation(map.get("location") != null ? map.get("location").toString() : null);
						dash.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
						dash.setAboutCompany(
								map.get("about_company") != null ? map.get("about_company").toString() : null);
						dash.setCompanyAddress(
								map.get("company_address") != null ? map.get("company_address").toString() : null);
//						dash.setAreaName(map.get("area_name") != null ? map.get("area_name").toString() : null);
					}
				}
				skillsOfEmployee = getSkillsOfEmployee(Integer.parseInt(career.getCandidateId()));
				for (String skills : skillsOfEmployee) {
					jobPostingdetails = fetchJobPostingDetailsForSkill(skills,career);
					response.setErrors(new APIErrorModel("0000", "Sucessfully "));
				}
				response.setErrors(new APIErrorModel("0000", "Sucessfully fetched"));
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed in FETCHING in View Details"));
			}
			career.setAllCities(signupserviceimpl.fetchDropDownData("getAllCitiesDetails"));
			career.setSinglejobPostViewDetails(dash);
			career.setJobPostingDetails(jobPostingdetails.stream().limit(5).collect(Collectors.toList()));
			response.setData(career);
		} catch (Exception e) {
			e.printStackTrace();
			log.info(" ====== error in candiateDashboard ====" + e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails>  appliedJob(CareerDetails career) {
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("id", career.getId());
			obj.put("candidateId", career.getCandidateId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "appliedJobByCandidate");
			in.addValue("attachmentdata", "");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			String errorCode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if ("0000".equals(errorCode)) {
				
				String employermailId=null;
				String employerName=null;
				String jobTittle=null;
				String subject=null;
				String body=null;
				String cityNames=null;
				String techNames=null;
				String totalExpMonths=null;
				String totalExpYears=null;
				String candidateName=null;
				String courseName=null;
				String specialization=null;
				String createdDate=null;
				response.setErrors(new APIErrorModel("0000", "Sucessfully Saved the Data"));
				
				String sql = "SELECT company.fullName, company.companyEmailId, jobpost.job_title AS jobname,jobpost.created_date  " +
			             "FROM hfj_candidate_company_master company " +
			             "INNER JOIN hfj_jobs_posting jobpost " +
//			             "ON company.company_id = jobpost.user_id " +
			             "ON company.company_id = jobpost.company_id " +
			             "WHERE jobpost.ID = ?";

			// Execute the query using `career.getId()` as a parameter
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, career.getId());

			// Optional: Print the results for debugging
			if (rows != null && !rows.isEmpty()) {
			    for (Map<String, Object> row : rows) {
			    	employermailId=row.get("companyEmailId")!=null?row.get("companyEmailId").toString():null;
			    	employerName=row.get("fullName")!=null?row.get("fullName").toString():null;
			    	jobTittle=row.get("jobname")!=null?row.get("jobname").toString():null;
			    	createdDate=row.get("created_date")!=null?row.get("created_date").toString():null;
			    }
			} else {
			    log.info("No records found.");
			}
			
			
			String sql1 = "SELECT VALUE FROM hfj_master_email where KEY_NAME='jobpost.mail.subject'";
			List<Map<String, Object>> rows1 = jdbcTemplate.queryForList(sql1);
			if (rows1 != null && !rows1.isEmpty()) {
			    for (Map<String, Object> row : rows1) {
			    	subject=row.get("VALUE")!=null?row.get("VALUE").toString():null;
			    }
			} else {
			    log.info("No records found.");
			}
			subject=subject.replaceAll("<jobpostname>", jobTittle);
			
			
			String sql2 = "SELECT VALUE FROM hfj_master_email where KEY_NAME='jobpost.mail.body'";
			List<Map<String, Object>> rows2 = jdbcTemplate.queryForList(sql2);
			if (rows2 != null && !rows2.isEmpty()) {
			    for (Map<String, Object> row : rows2) {
			    	body=row.get("VALUE")!=null?row.get("VALUE").toString():null;
			    }
			} else {
			    log.info("No records found.");
			}
			
			String sql3 = " SELECT \r\n"
					+ "		                personal.candidate_name,\r\n"
					+ "		                career.total_exp_years,\r\n"
					+ "		                career.total_exp_months,\r\n"
					+ "		                GROUP_CONCAT(DISTINCT tech.tech_name ORDER BY tech.tech_id ASC) AS tech_names,\r\n"
					+ "		                GROUP_CONCAT(DISTINCT city.city_name ORDER BY city.city_id ASC) AS city_names,\r\n"
					+ "		                course.course_name,\r\n"
					+ "		                special.sp_name\r\n"
					+ "		            FROM \r\n"
					+ "		                hfj_candidate_personal_details personal\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                hfj_candidate_career_details career \r\n"
					+ "		                ON personal.candidate_id = career.candidate_id\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                hfj_candidate_skills skills \r\n"
					+ "		                ON personal.candidate_id = skills.candidate_id\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                master_technology tech \r\n"
					+ "		                ON tech.tech_id = skills.tech_id\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                hfj_candidate_preferred_location pref \r\n"
					+ "		                ON personal.candidate_id = pref.candidate_id\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                master_cities city \r\n"
					+ "		                ON city.city_id = pref.location_id\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                hfj_candidate_education_details education \r\n"
					+ "		                ON education.candidate_id = personal.candidate_id\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                master_course course \r\n"
					+ "		                ON course.course_id = education.course\r\n"
					+ "		            LEFT OUTER JOIN \r\n"
					+ "		                master_specialization special \r\n"
					+ "		                ON special.sp_id = education.specialization\r\n"
					+ "		            WHERE \r\n"
					+ "		                personal.candidate_id = ?\r\n"
					+ "		            GROUP BY \r\n"
					+ "		                personal.candidate_name, \r\n"
					+ "		                career.total_exp_years, \r\n"
					+ "		                career.total_exp_months, \r\n"
					+ "		                course.course_name,\r\n"
					+ "		                special.sp_name";

					List<Map<String, Object>> rows3 = jdbcTemplate.queryForList(sql3,career.getCandidateId());

					if (rows3 != null && !rows3.isEmpty()) {
					    for (Map<String, Object> row : rows3) {
					         candidateName = row.get("candidate_name") != null ? row.get("candidate_name").toString() : null;
					        totalExpYears = row.get("total_exp_years") != null ? row.get("total_exp_years").toString() : null;
					         totalExpMonths = row.get("total_exp_months") != null ? row.get("total_exp_months").toString() : null;
					         techNames = row.get("tech_names") != null ? row.get("tech_names").toString() : null;
					         cityNames = row.get("city_names") != null ? row.get("city_names").toString() : null;
					         courseName = row.get("course_name") != null ? row.get("course_name").toString() : null;
					         specialization = row.get("sp_name") != null ? row.get("sp_name").toString() : null;
					    }
					} else {
					    log.info("No records found.");
					}

			String formattedDate=null;
			if(createdDate!=null)
			{
				LocalDate date = LocalDate.parse(createdDate.substring(0, 10)); // Extract only the date part
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yy");
		        formattedDate = date.format(formatter);
			}
			body=body.replaceAll("<Employer Name>", employerName!=null?employerName:"").replaceAll("<name>", candidateName!=null?candidateName:"").replaceAll("<experience>", totalExpYears!=null?totalExpYears:""+"."+totalExpMonths!=null?totalExpMonths:"")
			.replaceAll("<skills>", techNames!=null?techNames:"").replaceAll("<location>", cityNames!=null?cityNames:"").replaceAll("<education>", courseName!=null?courseName:""+" "+ specialization!=null?specialization:"")
			.replaceAll("<jobposttittle>", jobTittle).replaceAll("<date>", formattedDate);
				
			
				emailutil.mailsendJobApplied(employermailId, subject, body);
			
			

				response.setErrors(new APIErrorModel("0000", "Sucessfully Saved the Data"));
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed in FETCHING in View Details"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.info(" ====== error in candiateDashboard ====" + e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> myProfile(CareerDetails carrer) {

		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		EducationDetails education = new EducationDetails();
		List<EmploymentDetailsModel> employeeWorkedCompany= new ArrayList<>();
		List<Skills> skills = new ArrayList<>();
		SignUp signup = new SignUp();
		CareerDetails career = new CareerDetails();
		List<DropDown> preferedLocation = new ArrayList<>();
		List<DropDown> tech = new ArrayList<DropDown>();
		List<DropDown> qualification = new ArrayList<DropDown>();
		List<DropDown> jobs = new ArrayList<DropDown>();
		List<DropDown> candidateStatus = new ArrayList<DropDown>();
		List<DropDown> currentStatus = new ArrayList<DropDown>();
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("candidateId",carrer.getCandidateId());
			obj.put("companyId",carrer.getCompanyId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "getAllCandidateDetails");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> resultSet1 = (List<Map<String, Object>>) res.get("#result-set-1");
			List<Map<String, Object>> resultSet2 = (List<Map<String, Object>>) res.get("#result-set-2");
			List<Map<String, Object>> resultSet3 = (List<Map<String, Object>>) res.get("#result-set-3");
			List<Map<String, Object>> resultSet4 = (List<Map<String, Object>>) res.get("#result-set-4");
			List<Map<String, Object>> resultSet5 = (List<Map<String, Object>>) res.get("#result-set-5");
			List<Map<String, Object>> resultSet6 = (List<Map<String, Object>>) res.get("#result-set-6");
			List<Map<String, Object>> resultSet7 = (List<Map<String, Object>>) res.get("#result-set-7");
			List<Map<String, Object>> resultSet8 = (List<Map<String, Object>>) res.get("#result-set-8");
			List<Map<String, Object>> resultSet9 = (List<Map<String, Object>>) res.get("#result-set-9");
			List<Map<String, Object>> resultSet10 = (List<Map<String, Object>>) res.get("#result-set-10");
			List<Map<String, Object>> resultSet11 = (List<Map<String, Object>>) res.get("#result-set-11");
			List<Map<String, Object>> resultSet12 = (List<Map<String, Object>>) res.get("#result-set-12");
			
			String errorCode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if ("0000".equals(errorCode)) {
				if (resultSet1.size() > 0) {
					for (Map<String, Object> map : resultSet1) {
						education.setId(map.get("id")!=null?map.get("id").toString():null);
						education.setQualificationtype(map.get("name")!=null?map.get("name").toString():null);
						education.setCourseName(map.get("course_name")!=null?map.get("course_name").toString():null);
						education.setSpecialization(map.get("sp_name")!=null?map.get("sp_name").toString():null);
						education.setStartYear(map.get("course_start_year")!=null?map.get("course_start_year").toString():null);
						education.setEndYear(map.get("course_end_year")!=null?map.get("course_end_year").toString():null);
						education.setInstitute(map.get("inst_name")!=null?map.get("inst_name").toString():null);
						education.setMarks(map.get("score")!=null?map.get("score").toString():null);
					}
				}
				if (resultSet2.size() > 0) {
					for (Map<String, Object> map : resultSet2) {
						EmploymentDetailsModel employee = new EmploymentDetailsModel();
						employee.setId(map.get("id")!=null?map.get("id").toString():null);
						employee.setCompanyName(map.get("company_name")!=null?map.get("company_name").toString():null);
						employee.setJobTittle(map.get("designation")!=null?map.get("designation").toString():null);
						employee.setStartYear(map.get("start_year")!=null?map.get("start_year").toString():null);
						employee.setStartMonth(map.get("start_month")!=null?map.get("start_month").toString():null);
						employee.setEndYear(map.get("end_year")!=null?map.get("end_year").toString():null);
						employee.setEndMonth(map.get("end_month")!=null?map.get("end_month").toString():null);
						employee.setWorkingStatus(map.get("workingstatus")!=null?map.get("workingstatus").toString():null);
						employeeWorkedCompany.add(employee);
						employeeWorkedCompany.sort((a,b)->{
							if(a.getWorkingStatus().equals("Active") && !b.getWorkingStatus().equals("Active"))
							{
								return -1;
							}else if(!a.getWorkingStatus().equals("Active") && b.getWorkingStatus().equals("Active"))
							{
								return 1;
							}
							return 0;
						});
					}
				}
				if (resultSet3.size() > 0) {
					for (Map<String, Object> map : resultSet3) {
						Skills skill = new Skills();
						skill.setId(map.get("id")!=null?map.get("id").toString():null);
						skill.setTechName(map.get("tech_name")!=null?map.get("tech_name").toString():null);
						skill.setYears(map.get("exp_in_years")!=null?map.get("exp_in_years").toString():null);
						skill.setMonths(map.get("exp_in_months")!=null?map.get("exp_in_months").toString():null);
						skills.add(skill);
					}
				}
				if (resultSet4.size() > 0) {
					for (Map<String, Object> map : resultSet4) {
						signup.setFullName(map.get("candidate_name")!=null?map.get("candidate_name").toString():null);
						signup.setMobileNumber(map.get("alternate_mobile")!=null?map.get("alternate_mobile").toString():null);
						signup.setEmailInput(map.get("candidate_email")!=null?map.get("candidate_email").toString():null);
						signup.setGender(map.get("gender")!=null?map.get("gender").toString():null);
						signup.setWork_status(map.get("work_status")!=null?map.get("work_status").toString():null);
						signup.setDateofBirth(map.get("dob")!=null?map.get("dob").toString():null);
					}
					
				}
				if (resultSet5.size() > 0) {
					for (Map<String, Object> map : resultSet5) {
						String createdDate=map.get("created_date")!=null?map.get("created_date").toString():null;
						String modifiedDate=map.get("modified_date")!=null?map.get("modified_date").toString():null;
					}	
				}
				if (resultSet6.size() > 0) {
					for (Map<String, Object> map : resultSet6) {
						String currentCtc=map.get("current_ctc")!=null?map.get("current_ctc").toString():"";
						long currentCtcvalue=0;
						if(!currentCtc.equals(""))
						{
							double ctc=Double.valueOf(currentCtc);
							 currentCtcvalue= (int) ctc;
						}
						career.setCurrentCtc(String.valueOf(currentCtcvalue));
						String expCtc=map.get("expected_ctc")!=null?map.get("expected_ctc").toString():"";
						long expectCtc=0;
						if(!expCtc.equals(""))
						{
							double ctc=Double.valueOf(expCtc);
							expectCtc=(long) ctc;
						}
						career.setExpectedCtc(String.valueOf(expectCtc));
						career.setTotalExperience(map.get("totalExperience")!=null?map.get("totalExperience").toString():"");;
						career.setServiceNoticePeriod(map.get("serving_notice_period")!=null?map.get("serving_notice_period").toString():"no");
						career.setNoticePeriod(map.get("notice_period")!=null?map.get("notice_period").toString():"0");
						career.setReadyToRelocate(map.get("ready_to_relocate")!=null?map.get("ready_to_relocate").toString():"NO");
						career.setOfferInHand(map.get("offer_in_hand")!=null?map.get("offer_in_hand").toString():null);
						String offerCtc=map.get("offered_ctc")!=null?map.get("offered_ctc").toString():"NO";
						long offerInHandCtcs=0;
						if(!offerCtc.equals(""))
						{
							if(offerCtc.equals("NO"))
							{
								career.setOfferedCtc("NO");
							}else
							{
								double ctc=Double.valueOf(offerCtc);
								offerInHandCtcs=(long) ctc;
								career.setOfferedCtc(String.valueOf(offerInHandCtcs));
							}
							
						}
						
						career.setWorkFromHome(map.get("wfh")!=null?map.get("wfh").toString():null);
						career.setState(map.get("state")!=null?map.get("state").toString():null);
						career.setCity(map.get("current_location")!=null?map.get("current_location").toString():null);
						career.setResumeheadline(map.get("resume_headline")!=null?map.get("resume_headline").toString():null);
						career.setPincode(map.get("pincode")!=null?map.get("pincode").toString():null);
						career.setLastWorkingDate(map.get("last_working_date")!=null?map.get("last_working_date").toString():null);
//						String checkjoiningDate=map.get("joining_date")!=null?map.get("joining_date").toString():null;
//						String[] joiningDate=null;
//						if(checkjoiningDate!=null)
//						{
//							joiningDate=checkjoiningDate.split("-");
//						}
						career.setJoiningDate(map.get("joining_date")!=null?map.get("joining_date").toString():null);
					}
					
				}
				if (resultSet7.size() > 0) {
					for (Map<String, Object> map : resultSet7) {
						DropDown loc = new DropDown();
						loc.setId(map.get("location_id")!=null?Integer.parseInt(map.get("location_id").toString()):0);
						loc.setName(map.get("city_name")!=null?map.get("city_name").toString():null);
						preferedLocation.add(loc);
					}
					
				}
				if (resultSet8.size() > 0) {
					for (Map<String, Object> map : resultSet8) {
						DropDown technology = new DropDown();
						technology.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
						technology.setName(map.get("name")!=null?map.get("name").toString():null);
						tech.add(technology);
					}
				}
				if (resultSet9.size() > 0) {
					for (Map<String, Object> map : resultSet9) {
						DropDown highQuali = new DropDown();
						highQuali.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
						highQuali.setName(map.get("name")!=null?map.get("name").toString():null);
						qualification.add(highQuali);
					}
				}
				if (resultSet10.size() > 0) {
					for (Map<String, Object> map : resultSet10) {
						DropDown job = new DropDown();
						job.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
						job.setName(map.get("name")!=null?map.get("name").toString():null);
						jobs.add(job);
					}
				}
				if (resultSet11.size() > 0) {
					for (Map<String, Object> map : resultSet11) {
						DropDown canStatus = new DropDown();
						canStatus.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
						canStatus.setName(map.get("name")!=null?map.get("name").toString():null);
						candidateStatus.add(canStatus);
					}
				}
				if (resultSet12.size() > 0) {
					for (Map<String, Object> map : resultSet12) {
						DropDown currStatus = new DropDown();
						currStatus.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
						currStatus.setName(map.get("name")!=null?map.get("name").toString():null);
						currentStatus.add(currStatus);
					}
				}
				
				String sql8 = "SELECT usermaster.candidate_email,pDetails.candidate_name,pDetails.profile_image,cvdetail.cv,usermaster.created_date,usermaster.last_login,cvdetail.created_date as cv_created_date,cvdetail.modified_date as cv_modified_date\r\n"
						+ "FROM HFJ_CANDIDATE_USER_MASTER usermaster \r\n"
						+ "left outer join hfj_candidate_personal_details pDetails\r\n"
						+ " on pDetails.candidate_id=usermaster.candidate_id \r\n"
						+ "left outer join hfj_candidate_cv_details  cvdetail on cvdetail.candidate_id=usermaster.candidate_id\r\n"
						+ " WHERE  pDetails.candidate_id=? and usermaster.candidate_id=? or cvdetail.candidate_id=?";
				List<Map<String, Object>> rows8 = jdbcTemplate.queryForList(sql8, carrer.getCandidateId(), carrer.getCandidateId(), carrer.getCandidateId());
				for (Map<String, Object> map : rows8) {
					career.setUserName(map.get("candidate_name")!=null?map.get("candidate_name").toString():null);
					career.setCandidateEmail(map.get("candidate_email")!=null?map.get("candidate_email").toString():null);
					if(map.get("profile_image") != null)
					{
						byte[] image=(byte[]) map.get("profile_image");
						byte[] base64Img=Base64.encodeBase64(image);
						String base64String = new String(base64Img,"UTF-8");
						career.setBase64ProfileImage(base64String);
					}
					if(map.get("cv")!=null)
					{
						byte[] cv = (byte[]) map.get("cv");
						byte[] base64Img = Base64.encodeBase64(cv);
						String base64String = new String(base64Img,"UTF-8");
						career.setCvDetails(base64String);
					}
					if(map.get("last_login")!=null)
					{
						String inputDate = map.get("last_login").toString().split("T")[0];
						DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
					    
					    LocalDate date = LocalDate.parse(inputDate, inputFormatter);
				        String formattedDate = date.format(outputFormatter);
				        career.setLastActive(formattedDate);
					}else
					{
						String inputDate = map.get("created_date").toString().split("T")[0];
						DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
					    DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
					    
					    LocalDate date = LocalDate.parse(inputDate, inputFormatter);
				        String formattedDate = date.format(outputFormatter);
				        career.setLastActive(formattedDate);
					}
					String cvCreatedDate=Optional.ofNullable(map.get("cv_created_date")).map(Object::toString).map(datetime -> datetime.split("T")[0]).orElse(null);
					String cvmodifiedDate=Optional.ofNullable(map.get("cv_modified_date")).map(Object::toString).map(datetime -> datetime.split("T")[0]).orElse(null);
					if(cvmodifiedDate!=null)
					{
						 LocalDate fixedDate = LocalDate.parse(cvmodifiedDate);
					     String formattedDate = fixedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
						career.setCvUploadedDate("Uploaded on "+formattedDate);
					}else
					{
						if(cvCreatedDate != null)
						{
							LocalDate fixedDate = LocalDate.parse(cvCreatedDate);
						     String formattedDate = fixedDate.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
							career.setCvUploadedDate("Uploaded on "+formattedDate);
						}else
						{
							career.setCvUploadedDate("");
						}
						
					}
					
					career.setCandidateId(carrer.getCandidateId());
				}
				
				String SQL_VIEW_COUNT = "select count(candidateId) from hfj_job_planDeductionHistory where type='phoneNumber' and candidateId=?";
				@SuppressWarnings("deprecation")
				Integer viewsCount = jdbcTemplate.queryForObject(SQL_VIEW_COUNT, new Object[]{carrer.getCandidateId()}, Integer.class);			
				String SQL_DOWNLOAD_COUNT = "select count(candidateId) from hfj_job_planDeductionHistory where type='resumeDownload' and candidateId=?";
				@SuppressWarnings("deprecation")
				Integer downloadCount = jdbcTemplate.queryForObject(SQL_DOWNLOAD_COUNT, new Object[]{carrer.getCandidateId()}, Integer.class);			
				career.setCandidateViews(String.valueOf(viewsCount));
				career.setCandidateDownload(String.valueOf(downloadCount));
				career.setAllCities(signupserviceimpl.fetchDropDownData("getAllCitiesDetails"));
				career.setMasterCompany(signupserviceimpl.fetchDropDownData("masterCompany"));
				resp.setEducationDetails(education);
				resp.setEmployeelastWorkedCompany(employeeWorkedCompany);
				resp.setSignup(signup);
				resp.setSkills(skills);
				resp.setCareerDetails(career);
				resp.setViewPreferredLocation(preferedLocation);
				resp.setJobPostingSkills(tech);
				resp.setJobPostingEducationQualification(qualification);
				resp.setJobPostingRole(jobs);
				resp.setCandidateStatus(candidateStatus);
				resp.setCurrentStatus(currentStatus);
				response.setData(resp);
				response.setErrors(new APIErrorModel("0000", "Sucessfully fetched the Data"));
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed in FETCHING in View Details"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.info(" ====== error in candiateDashboard ====" + e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> getCity(CareerDetails career) {

		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		CareerDetails careers = new CareerDetails();
		List<DropDown> getcities = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");
			MapSqlParameterSource in = new MapSqlParameterSource();
			in.addValue("Type", "getCitiesDetails");
			JSONObject json = new JSONObject();
			json.put("id", career.getId());
			String xml=json.toString();
			in.addValue("signupXml", xml);
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if (errorcode.equals("0000")) {
				if (d.size() > 0) {
					for (Map<String, Object> map : d) {
						DropDown dropdown = new DropDown();
						dropdown.setId((Integer) map.get("CITY_ID"));
						dropdown.setName((String) map.get("CITY_NAME"));
						getcities.add(dropdown);
					}
				}
				careers.setFetchCities(getcities);
			}
			response.setErrors(new APIErrorModel("0000", "Sucessfully fetched in Education Details"));
			response.setData(careers);

		}catch (Exception e) {
			response.setErrors(new APIErrorModel("9999", "Unexpected error occurred"));
			log.error("Unexpected error occurred", e);
		}
		// TODO Auto-generated method stub
		return response;
	}

	@Override
	public Object getEducationByCandidateId(EducationDetails education) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<DropDown> HighestQualification = new ArrayList<>();
		List<DropDown> Course = new  ArrayList<>();
		List<DropDown> specialization = new ArrayList<>();
		List<DropDown> courseType = new ArrayList<>();
		List<DropDown> institute = new ArrayList<>();
		List<DropDown> gradingSystem = new ArrayList<>();
		try {
			String sql = "SELECT qualification_type,course,specialization,course_type,university,grading_system FROM hfj_candidate_education_details WHERE candidate_id=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, education.getCandidateId());
			for (Map<String, Object> map : rows) {
				resp.setQualificationId(Optional.ofNullable(map.get("qualification_type")).map(Object::toString).orElse(""));
				resp.setCourseId(Optional.ofNullable(map.get("course")).map(Object::toString).orElse(""));
				resp.setSpecializationId(Optional.ofNullable(map.get("specialization")).map(Object::toString).orElse(""));
				resp.setCourseTypeId(Optional.ofNullable(map.get("course_type")).map(Object::toString).orElse(""));
				resp.setInstituteId(Optional.ofNullable(map.get("university")).map(Object::toString).orElse(""));
				resp.setGradingSystemId(Optional.ofNullable(map.get("grading_system")).map(Object::toString).orElse(""));
			}
			HighestQualification=signupserviceimpl.fetchDropDownData("getHighestQualification");
			Course=signupserviceimpl.fetchDropDownDataById("getCourseById","",education.getCandidateId());
			specialization=signupserviceimpl.fetchDropDownDataById("getSpecializationById","",education.getCandidateId());
			courseType=signupserviceimpl.fetchDropDownData("getCourseType");
			institute=signupserviceimpl.fetchDropDownData("getInstitute");
			gradingSystem=signupserviceimpl.fetchDropDownData("getGradingSystem");
			resp.setHighestQualification(HighestQualification);
			resp.setCourse(Course);
			resp.setSpecialization(specialization);
			resp.setCourseType(courseType);
			resp.setInstitute(institute);
			resp.setGradingSystem(gradingSystem);
			response.setErrors(new APIErrorModel("0000", "Sucessfully fetched in getEducationByCandidateId "));
			response.setData(resp);
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("1111", "Failed in getEducationByCandidateId"));
			e.printStackTrace();
			log.info(" getEducationByCandidateId "+e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel>  updateEducationDetails(CareerDetails career) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		Map<String, String> educDetails = career.getEducationDetails();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			educDetails.put("candidateId", career.getCandidateId());
			JSONObject obj = new JSONObject();
			obj.put("candidateId",career.getCandidateId());
			obj.put("qualificationType", educDetails.get("highestQualification"));
			if(Optional.ofNullable(educDetails).map(map -> map.get("institute")).filter("others"::equals).isPresent())
			{
				try {
					 String university=insertInstitute(educDetails);
					 obj.put("university", university);
				} catch (Exception e) {
					e.printStackTrace();
					response.setErrors(new APIErrorModel("1111", "failed to insert and update "));
					return response;
					// TODO: handle exception
				}
			}else
			{
				obj.put("university", educDetails.get("institute"));
			}
			obj.put("course", educDetails.get("course"));
			obj.put("specialization", educDetails.get("specialization"));
			obj.put("courseType", educDetails.get("courseType"));
			obj.put("courseStartYear", educDetails.get("courseStartYear"));
			obj.put("courseEndYear", educDetails.get("courseEndYear"));
			obj.put("gradingSystem", educDetails.get("gradingSystem"));
			obj.put("score", educDetails.get("score"));
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("AttachmentData", "");
			in.addValue("Type", "updateEducationDetails");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured in updateEducationDetails"+e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> updatePersonalDetails(CareerDetails career) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		Map<String, String> educDetails = career.getEducationDetails();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("candidateId",career.getCandidateId());
			obj.put("alternativeNumber", educDetails.get("mobileno"));
			obj.put("candidateName", educDetails.get("name"));
			obj.put("workStatus", educDetails.get("workStatus"));
			obj.put("pincode",educDetails.get("pincode"));
			obj.put("state",educDetails.get("state"));
			obj.put("currentlocation",educDetails.get("currentlocation"));
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("AttachmentData", "");
			in.addValue("Type", "updatePersonalDetails");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
			log.info("====updatePersonalDetails ===="+e.getMessage());
		}
		return response;
	
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> addSkills(CareerDetails career) {
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {
			Map<String, Map<String, String>> map = career.getKeySkills();
			JSONArray employeeDetails = new JSONArray();
			if (map != null && map.size() > 0) {
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
				MapSqlParameterSource in = new MapSqlParameterSource();
				for (Map.Entry<String, Map<String, String>> outerEntry : map.entrySet()) {
					String outerKey = outerEntry.getKey();
					Map<String, String> innerMap = outerEntry.getValue();
					log.info("Outer Key: " + outerKey);
					log.info("innerMap value: " + innerMap);
					// Iterate over the entries of the inner map
					JSONObject json = new JSONObject();
					json.put("techId", innerMap.get("techid"));
					json.put("expYears", innerMap.get("years"));
					json.put("expMonths", innerMap.get("months"));
					employeeDetails.put(json);
				}
				JSONObject root = new JSONObject();
				root.put("skills", employeeDetails);
				root.put("candidateId", career.getCandidateId());
				String xml = root.toString();
				log.info("==== xml data ===" + root);
				in.addValue("signupXml", xml);
				in.addValue("Type", "insertSkill");
				in.addValue("attachmentdata", "");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				String errorcode = res.get("errorcode").toString();
				String message = res.get("message").toString();
				if (errorcode.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Sucessfully Saved in addSkills"));
					log.info("addSkills Sucessfully ");
					log.info("inserted Sucessfully in Employeement Details");
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To addSkills"));
					throw new SQLException("Carrer failed: " + message + " (Error code: " + errorcode + ")");
				}
			}

		} catch (DataAccessException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To DataAccessException"));
			log.info("error =====  DataAccessException ======" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle database-specific exceptions
		} catch (SQLException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To SQLException"));
			log.info("error ===  SQLException ========" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle SQL-specific exceptions
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To Exception"));
			log.info("error =====  Exception  ======" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle other exceptions
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> updateSkills(CareerDetails career) {
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {
			
			if ("UpdateSkills".equals(career.getType())) {
				Map<String, Map<String, String>> map = career.getKeySkills();
				if (map != null && map.size() > 0) {
					JSONObject json = new JSONObject();
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
					MapSqlParameterSource in = new MapSqlParameterSource();
					for (Map.Entry<String, Map<String, String>> outerEntry : map.entrySet()) {
						Map<String, String> innerMap = outerEntry.getValue();
						// Iterate over the entries of the inner map
						json.put("id", innerMap.get("id"));
						json.put("techId", innerMap.get("techId"));
						json.put("years", innerMap.get("years"));
						json.put("months", innerMap.get("months"));
						json.put("candidateId", career.getCandidateId());
					}
					String jsonString = json.toString();
					log.info("==== xml data ===" + jsonString);
					in.addValue("signupXml", jsonString);
					in.addValue("Type", "updateSkills");
					in.addValue("attachmentdata", "");
					Map<String, Object> res = simpleJdbcCall.execute(in);
					String errorcode = res.get("errorcode").toString();
					String message = res.get("message").toString();
					if (errorcode.equals("0000")) {
						response.setErrors(new APIErrorModel("0000", "Sucessfully  updateSkills"));
						log.info("updateSkills Sucessfully ");
						log.info("updateSkills Sucessfully in skills Details");
					} else {
						response.setErrors(new APIErrorModel("1111", "Failed To updateSkills"));
						throw new SQLException("Carrer failed: " + message + " (Error code: " + errorcode + ")");
					}
				}
			} else if ("deleteSkill".equals(career.getType())) {
				log.info("delete skill =====  type ======" + career.getType());
				
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
				MapSqlParameterSource in = new MapSqlParameterSource();
				JSONObject obj = new JSONObject();
				obj.put("id",career.getId());
				String xml = obj.toString();
				in.addValue("signupXml", xml);
				in.addValue("Type", "deleteSkill");
				in.addValue("attachmentdata", "");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				
				String errorcode = res.get("errorcode").toString();
				String message = res.get("message").toString();
				
				if (errorcode.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Skill Deleted Successfully"));
					log.info("deleted skills successfully");
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To delete skill"));
					throw new SQLException("Carrer failed: " + message + " (Error code: " + errorcode + ")");
				}
			} else if ("deleteEmployement".equals(career.getType())) {
				
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
				MapSqlParameterSource in = new MapSqlParameterSource();
				JSONObject obj = new JSONObject();
				obj.put("id",career.getId());
				String xml = obj.toString();
				in.addValue("signupXml", xml);
				in.addValue("Type", "deleteEmployement");
				in.addValue("attachmentdata", "");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				
				String errorcode = res.get("errorcode").toString();
				String message = res.get("message").toString();
				
				if (errorcode.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Employment Deleted Successfully"));
					log.info("deleted employement successfully");
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To delete employement"));
					throw new SQLException("Carrer failed: " + message + " (Error code: " + errorcode + ")");
				}
			}

		} catch (DataAccessException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To DataAccessException"));
			log.info("error =====  DataAccessException ======" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle database-specific exceptions
		} catch (SQLException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To SQLException"));
			log.info("error ===  SQLException ========" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle SQL-specific exceptions
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To Exception"));
			log.info("error =====  Exception  ======" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle other exceptions
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails>  updateEmploymentDetails(CareerDetails career) {
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {
			Map<String, Map<String, String>> map = career.getJobExperience();
			if (map != null && map.size() > 0) {
				JSONObject json = new JSONObject();
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
				MapSqlParameterSource in = new MapSqlParameterSource();
				for (Map.Entry<String, Map<String, String>> outerEntry : map.entrySet()) {
					Map<String, String> innerMap = outerEntry.getValue();
					// Iterate over the entries of the inner map
					json.put("id", innerMap.get("id"));
					json.put("companyName", innerMap.get("companyName"));
					json.put("startYear", innerMap.get("startYear"));
					json.put("startMonth", innerMap.get("startMonth"));
					json.put("endYear", innerMap.get("endYear"));
					json.put("endMonth", innerMap.get("endMonth"));
					json.put("jobTitle", innerMap.get("jobTitle"));
					json.put("candidateId", career.getCandidateId());
					if(innerMap.get("workingstatus").equals("true"))
					{
						json.put("workstatus","Active");
					}else
					{
						json.put("workstatus","inActive");
					}
					json.put("candidateId", career.getCandidateId());
				}
				String jsonString = json.toString();
				log.info("==== xml data ===" + jsonString);
				in.addValue("signupXml", jsonString);
				in.addValue("Type", "updateEmploymentDetails");
				in.addValue("attachmentdata", "");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				String errorcode = res.get("errorcode").toString();
				String message = res.get("message").toString();
				if (errorcode.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Sucessfully  updateSkills"));
					log.info("updateSkills Sucessfully ");
					log.info("updateSkills Sucessfully in skills Details");
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To updateSkills"));
					throw new SQLException("Carrer failed: " + message + " (Error code: " + errorcode + ")");
				}
			}

		} catch (DataAccessException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To DataAccessException"));
			log.info("error =====  DataAccessException ======" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle database-specific exceptions
		} catch (SQLException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To SQLException"));
			log.info("error ===  SQLException ========" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle SQL-specific exceptions
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To Exception"));
			log.info("error =====  Exception  ======" + e.getMessage());
			throw new RuntimeException("Transaction failed, rolling back", e);
			// Handle other exceptions
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> getAppliedJob(CareerDetails career) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		List<OnlineJobApplied> onlinejobapplied = new  ArrayList<>();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject(career);
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "getAppliedjob");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d1 = (List<Map<String, Object>>) res.get("#result-set-1");
			List<Map<String, Object>> d2 = (List<Map<String, Object>>) res.get("#result-set-2");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			log.info("Error Code == " + errorcode);
			log.info("message == " + message);
			if (errorcode.equals("0000")) {
				for (Map<String, Object> map : d1) {
					OnlineJobApplied job = new OnlineJobApplied();
					job.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					job.setJobId(Optional.ofNullable(map.get("job_id")).map(Object::toString).orElse(""));
					job.setJobType(Optional.ofNullable(map.get("jobType")).map(Object::toString).orElse(""));
					job.setJobHeading(Optional.ofNullable(map.get("job_title")).map(Object::toString).orElse(""));
//					job.setJobDescription(
//							Optional.ofNullable(map.get("job_description")).map(Object::toString).orElse(""));
					job.setJobDescription(
						    Optional.ofNullable(map.get("job_description"))
						            .map(Object::toString)
						            .map(desc -> {
						                // Remove HTML tags
						                String plainText = desc.replaceAll("<[^>]*>", "").trim();
						                String[] words = plainText.split("\\s+");
						                return words.length <= 7 
						                    ? plainText 
						                    : String.join(" ", Arrays.copyOfRange(words, 0, 7)) + "...";
						            })
						            .orElse("")
						);

					job.setFromYears(Optional.ofNullable(map.get("min_exp")).map(Object::toString).orElse("0"));
//					job.setFromMonths(map.get("exp_from_months")!=null?map.get("exp_from_months").toString():"0");
					job.setToYears(Optional.ofNullable(map.get("max_exp")).map(Object::toString).orElse("0"));
//					job.setToMonths(map.get("exp_to_months")!=null?map.get("exp_to_months").toString():"0");
					String ctsStart = map.get("min_salary") != null ? map.get("min_salary").toString() : null;
					String ctcEnd = map.get("max_salary") != null ? map.get("max_salary").toString() : null;

					if (ctsStart != null) {
						String convertfromctc = formatToIndianUnits(Double.parseDouble(ctsStart));
						job.setMinCtc(convertfromctc);
					}
					if (ctcEnd != null) {
						job.setMaxCtc(formatToIndianUnits(Double.parseDouble(ctcEnd)));
					}

//					job.setMinCtc(map.get("min_exp")!=null?map.get("min_exp").toString():"0");
					job.setLocation(map.get("location") != null ? map.get("location").toString() : null);
//					job.setAreaName(map.get("area_name")!=null?map.get("area_name").toString():null);
					job.setNoOfDays(
							Optional.ofNullable(map.get("noOfDays") + " days").map(Object::toString).orElse(""));
					job.setCompanyName(Optional.ofNullable(map.get("company_name")).map(Object::toString).orElse(""));
					job.setHideSalaryDetails(
							Optional.ofNullable(map.get("hideSalaryDetails")).map(Object::toString).orElse("0"));
					job.setInternStartDate(
							Optional.ofNullable(map.get("internStartDate")).map(Object::toString).orElse(""));
					job.setInternEndDate(
							Optional.ofNullable(map.get("internEndDate")).map(Object::toString).orElse(""));
					job.setDuration(Optional.ofNullable(map.get("duration")+" months").map(Object::toString).orElse(""));
					job.setStipend(Optional.ofNullable(map.get("stipend")).map(Object::toString).orElse(""));
					job.setStipendSal(Optional.ofNullable(map.get("stipend_salary")).map(Object::toString).orElse(""));
					onlinejobapplied.add(job);
				}
				for (Map<String, Object> map : d2) {
					career.setPaginationTotalPages(
							Optional.ofNullable(map.get("total")).map(Object::toString).map(Integer::parseInt)
									.map(total -> (int) Math.ceil(total / 10.0)).map(String::valueOf).orElse("1"));
				}
				String sql8 = "SELECT usermaster.candidate_email,pDetails.candidate_name,pDetails.profile_image FROM HFJ_CANDIDATE_USER_MASTER usermaster left outer join hfj_candidate_personal_details pDetails on pDetails.candidate_id=usermaster.candidate_id WHERE  pDetails.candidate_id=? and usermaster.candidate_id=?";
				List<Map<String, Object>> rows8 = jdbcTemplate.queryForList(sql8, career.getCandidateId(),
						career.getCandidateId());
				for (Map<String, Object> map : rows8) {
					career.setUserName(map.get("candidate_name") != null ? map.get("candidate_name").toString() : null);
					career.setCandidateEmail(
							map.get("candidate_email") != null ? map.get("candidate_email").toString() : null);
					if (map.get("profile_image") != null) {
						byte[] image = (byte[]) map.get("profile_image");
						byte[] base64Img = Base64.encodeBase64(image);
						String base64String = new String(base64Img, "UTF-8");
						career.setBase64ProfileImage(base64String);
					}

				}
				career.setAllCities(signupserviceimpl.fetchDropDownData("getAllCitiesDetails"));
				resp.setCareerDetails(career);
				resp.setJobApplied(onlinejobapplied);
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			} else {
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
			response.setData(resp);
		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
			log.info("====getAppliedJob ===="+e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> downloadResume(CareerDetails career) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		SignUp sign = new SignUp();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("candidateId",career.getCandidateId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "downloadResume");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if(errorcode.equals("0000"))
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

	public ServiceResponseWrapperModel<ResponseModel> updateCv(SignUp sign) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			byte [] file=Base64.decodeBase64(sign.getResumefileCV());
			JSONObject obj = new JSONObject();
			obj.put("candidateId",sign.getCandidateId());
			obj.put("fileName", sign.getResumeName());
			obj.put("fileType", sign.getFiletype());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("AttachmentData",file);
			in.addValue("Type", "updateCv");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
			response.setData(resp);
		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
			log.info("====updateCv===="+e.getMessage());
		}
		return response;
	}

	public ServiceResponseWrapperModel<ResponseModel>  imageUpload(SignUp sign) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			byte [] file=Base64.decodeBase64(sign.getResumefileCV());
			JSONObject obj = new JSONObject();
			obj.put("candidateId",sign.getCandidateId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("AttachmentData",file);
			in.addValue("Type", "profileImageUpload");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
			response.setData(resp);
		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
			log.info("====imageUpload ===="+e.getMessage());
		}
		return response;
	}

	public ServiceResponseWrapperModel<ResponseModel> updateCarrerDetails(CareerDetails career) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		JSONArray locationArray = new JSONArray();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("candidateId",career.getCandidateId());
			obj.put("currentCtc",career.getCurrentCtc());
			obj.put("expectedCtc", career.getExpectedCtc());
			obj.put("servingNoticePeriod", career.getServiceNoticePeriod());
			obj.put("noticePeriod", career.getNoticePeriod());
			obj.put("lastWorkingDate", career.getLastWorkingDate());
			obj.put("offerInHand", career.getOfferInHand());
			obj.put("offerCtc",career.getOfferedCtc());
			obj.put("joiningDate",career.getJoiningDate());
			obj.put("readyToLocate",career.getReadyToRelocate());
			obj.put("resumeHeadline",career.getResumeheadline());
			String exp[]=career.getTotalExperience().split("_");
			String years=exp[0];
			String months=exp[1];
			obj.put("years", years);
			obj.put("months", months);
			obj.put("workFromHome", career.getWorkFromHome());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "updateCareerDetails");
			in.addValue("AttachmentData", "");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
				List<String> location = career.getPreferredLocation();
				log.info("location =========" + location);
				if (location != null && !location.isEmpty()) {
					SimpleJdbcCall simpleJdbcCall_1 = new SimpleJdbcCall(jdbcTemplate)
							.withProcedureName("HFG_SIGNUP_INUP");
					MapSqlParameterSource in_1 = new MapSqlParameterSource();
					for (String loc : location) {
						JSONObject rootloc = new JSONObject();
						rootloc.put("cities", loc);
						locationArray.put(rootloc);
					}
					JSONObject root_1 = new JSONObject();
					root_1.put("name", locationArray);
					root_1.put("candidateId", career.getCandidateId());
					String xml_1 = root_1.toString();
					in_1.addValue("signupXml", xml_1);
					in_1.addValue("AttachmentData", "");
					in_1.addValue("Type", "insertMulitpleLocation");
					Map<String, Object> res_1 = simpleJdbcCall_1.execute(in_1);
					String errorcode_1 = res_1.get("errorcode").toString();
					String message_1 = res_1.get("message").toString();
					if (errorcode_1.equals("0000")) {
						response.setErrors(new APIErrorModel("0000", "Sucessfully Saved in cities Details"));
						log.info("Insert Sucessfully in cities details ");
						log.info("inserted Sucessfully in cities details");
					} else {
						response.setErrors(new APIErrorModel("1111", "Failed To cities Details"));
						throw new SQLException("Carrer failed: " + message_1 + " (Error code: " + errorcode_1 + ")");
					}
				}
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
			response.setData(resp);
		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
			log.info("====updateCarrerDetails ===="+e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> fetchFieldDetails(ResponseModel responseModel) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

			JSONObject obj = new JSONObject();
			MapSqlParameterSource in = new MapSqlParameterSource();
			obj.put("companyId",responseModel.getCompanyId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "fetchFieldDetails");
			in.addValue("AttachmentData", "");
			List<DropDown> tech = new ArrayList<DropDown>();
			List<DropDown> cities = new ArrayList<DropDown>();
			List<DropDown> qualification = new ArrayList<DropDown>();
			List<DropDown> companies = new ArrayList<DropDown>();
			List<DropDown> courseType = new ArrayList<DropDown>();
			List<DropDown> uni = new ArrayList<DropDown>();
			List<DropDown> gradeType = new ArrayList<DropDown>();
			List<DropDown> course = new ArrayList<DropDown>();
			List<DropDown> specialization = new ArrayList<DropDown>();
			List<DropDown> jobPosting = new ArrayList<DropDown>();
			
			Map<String, Object> res = simpleJdbcCall.execute(in);
			String errorCode = res.get("errorcode").toString();
			if ("0000".equals(errorCode)) {
				List<Map<String, Object>> resultSet1 = (List<Map<String, Object>>) res.get("#result-set-1");
				List<Map<String, Object>> resultSet2 = (List<Map<String, Object>>) res.get("#result-set-2");
				List<Map<String, Object>> resultSet3 = (List<Map<String, Object>>) res.get("#result-set-3");
				List<Map<String, Object>> resultSet4 = (List<Map<String, Object>>) res.get("#result-set-4");
				List<Map<String, Object>> resultSet5 = (List<Map<String, Object>>) res.get("#result-set-5");
				List<Map<String, Object>> resultSet6 = (List<Map<String, Object>>) res.get("#result-set-6");
				List<Map<String, Object>> resultSet7 = (List<Map<String, Object>>) res.get("#result-set-7");
				List<Map<String, Object>> resultSet8 = (List<Map<String, Object>>) res.get("#result-set-8");
				List<Map<String, Object>> resultSet9 = (List<Map<String, Object>>) res.get("#result-set-9");
				List<Map<String, Object>> resultSet10 = (List<Map<String, Object>>) res.get("#result-set-10");
				
				for (Map<String, Object> map : resultSet1) {
					DropDown technology = new DropDown();
					technology.setId(map.get("tech_id")!=null?Integer.parseInt(map.get("tech_id").toString()):0);
					technology.setName(map.get("tech_name")!=null?map.get("tech_name").toString():null);
					tech.add(technology);
				}
				for (Map<String, Object> map : resultSet2) {
					DropDown location = new DropDown();
					location.setId(map.get("city_id")!=null?Integer.parseInt(map.get("city_id").toString()):0);
					location.setName(map.get("city_name")!=null?map.get("city_name").toString():null);
					cities.add(location);
				}
				for (Map<String, Object> map : resultSet3) {
					DropDown education = new DropDown();
					education.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					education.setName(map.get("name")!=null?map.get("name").toString():null);
					qualification.add(education);
				}
				for (Map<String, Object> map : resultSet4) {
					DropDown comp = new DropDown();
					comp.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					comp.setName(map.get("companyName")!=null?map.get("companyName").toString():null);
					companies.add(comp);
				}
				for (Map<String, Object> map : resultSet5) {
					DropDown courseT = new DropDown();
					courseT.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					courseT.setName(map.get("name")!=null?map.get("name").toString():null);
					courseType.add(courseT);
				}
				for (Map<String, Object> map : resultSet6) {
					DropDown university = new DropDown();
					university.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					university.setName(map.get("name")!=null?map.get("name").toString():null);
					uni.add(university);
				}
				for (Map<String, Object> map : resultSet7) {
					DropDown grade = new DropDown();
					grade.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					grade.setName(map.get("name")!=null?map.get("name").toString():null);
					gradeType.add(grade);
				}
				for (Map<String, Object> map : resultSet8) {
					DropDown masterCourse = new DropDown();
					masterCourse.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					masterCourse.setName(map.get("name")!=null?map.get("name").toString():null);
					course.add(masterCourse);
				}
				for (Map<String, Object> map : resultSet9) {
					DropDown speciali = new DropDown();
					speciali.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					speciali.setName(map.get("name")!=null?map.get("name").toString():null);
					specialization.add(speciali);
				}
				for (Map<String, Object> map : resultSet10) {
					DropDown jobs = new DropDown();
					jobs.setId(map.get("id")!=null?Integer.parseInt(map.get("id").toString()):0);
					jobs.setName(map.get("name")!=null?map.get("name").toString():null);
					jobPosting.add(jobs);
				}
			}
			resp.setJobPostingLocation(cities);
			resp.setJobPostingSkills(tech);
			resp.setJobPostingEducationQualification(qualification);
			resp.setFetchCompany(companies);
			resp.setInstitute(uni);
			resp.setGradingSystem(gradeType);
			resp.setCourseType(courseType);
			resp.setCourse(course);
			resp.setSpecialization(specialization);
			resp.setJobPostingRole(jobPosting);
			
			response.setErrors(new APIErrorModel("0000", "Sucessfully in FETCHING candiateDashboard"));
			response.setData(resp);
			
		} catch (Exception e) {
			e.printStackTrace();
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> recruiterUpdatesCandidate(CareerDetails career) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			JSONObject obj = new JSONObject();
			MapSqlParameterSource in = new MapSqlParameterSource();
			obj.put("candidateId",career.getCandidateId());
			obj.put("contactNumber", career.getContactNumber());
			obj.put("fullName", career.getFullName());
			obj.put("gender", career.getGender());
			obj.put("currentCtc",career.getCurrentCtc());
			obj.put("expectedCtc", career.getExpectedCtc());
			obj.put("servingNoticePeriod", career.getServiceNoticePeriod());
			obj.put("noticePeriod", career.getNoticePeriod());
			obj.put("offerInHand", career.getOfferInHand());
			String exp[]=career.getTotalExperience().split("_");
			String years=exp[0];
			String months=exp[1];
			obj.put("years", years);
			obj.put("months", months);
			obj.put("skills", career.getCandidateSkills());
			obj.put("location", career.getPreferredLocation());
			obj.put("qualification", career.getQualification());
			obj.put("endYear", career.getPassingYear());
			obj.put("jobId", career.getId());
			
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "recruiterUpdatesCandidate");
			in.addValue("AttachmentData", "");
			
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Sucessfully Updated "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			}
			response.setData(resp);
			
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("1111", "failed to Updated "));
			e.printStackTrace();
		}
		
		return response;
	}
	
	@Override
	public ServiceResponseWrapperModel<ResponseModel> recruiterAddsCandidate(CareerDetails career) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			JSONObject obj = new JSONObject();
			MapSqlParameterSource in = new MapSqlParameterSource();
			obj.put("candidateId",career.getCandidateId());
			obj.put("contactNumber", career.getContactNumber());
			obj.put("fullName", career.getFullName());
			obj.put("gender", career.getGender());
			obj.put("currentCtc",career.getCurrentCtc());
			obj.put("expectedCtc", career.getExpectedCtc());
			obj.put("servingNoticePeriod", career.getServiceNoticePeriod());
			obj.put("noticePeriod", career.getNoticePeriod());
			obj.put("offerInHand", career.getOfferInHand());
			String exp[]=career.getTotalExperience().split("_");
			String years=exp[0];
			String months=exp[1];
			obj.put("years", years);
			obj.put("months", months);
			obj.put("skills", career.getCandidateSkills());
			obj.put("location", career.getPreferredLocation());
			obj.put("qualification", career.getQualification());
			obj.put("endYear", career.getPassingYear());
			obj.put("email", career.getCandidateEmail());
			obj.put("jobId", career.getId());
			obj.put("currentLocation", career.getCurrentLocation());
			
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "recruiterAddsCandidate");
			in.addValue("AttachmentData", "");
			
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			
			if(errorcode.equals("0000"))
			{
				response.setErrors(new APIErrorModel("0000", "Inserted Updated"));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "failed to Inserted"));
			}
			response.setData(resp);
			
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("1111", "failed to Inserted"));
			e.printStackTrace();
		}
		
		return response;
	}
}