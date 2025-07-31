package com.comunus.hungryForJobCore.service.employeerService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpServletRequest;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Repository;

import com.comunus.hungryForJobCore.employeer.Model.DeductionPoints;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.SearchRequest;
import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.managesearchmodel;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.DropDown;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.service.SignUpServiceImpl;

/*import com.comunus.hungryForJobsCore.employeer.Model.DeductionPoints;
import com.comunus.hungryForJobsCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobsCore.employeer.Model.SearchRequest;
import com.comunus.hungryForJobsCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.APIErrorModel;
import com.comunus.hungryForJobsCore.model.ResponseModel;
import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;*/

//import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.log4j.Log4j2;

@Log4j2
@Repository
public class SearchServiceImpl implements SearchService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	HttpServletRequest request;

	@Autowired
	ApplicationContext context;

	@Autowired
	JobPostingEmployerServiceImpl jobPostingServiceImpl;

	@Autowired
	SignUpServiceImpl signupService;

	@Override
	public ServiceResponseWrapperModel<SearchResp> searchCandidate(SearchReq searchReq) {
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		SearchResp resp = new SearchResp();
		ResponseModel responseModel = new ResponseModel();
		String userId = searchReq.getUserId();
		String CompanyId = searchReq.getCompanyId();
//		List<String> candidateId = new ArrayList<>();
//		Map<String, Map<String,String>> searchfilter = new HashMap<>();
//		Map<String, Map<String, List<String>>> resultData = new HashMap<>();
//		List<SearchReq> searchData = new ArrayList<>();
//		List<String> skillsName = new ArrayList<>();
//		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
//		SqlParameterSource in = null;

		log.info(" data =====" + searchReq.toString());
		try {

			if (searchReq.getHighestQualification() != null) {
				if (searchReq.getHighestQualification().equals("phd")) {
					searchReq.setHighestQualification("69");
				} else if (searchReq.getHighestQualification().equals("master")) {
					searchReq.setHighestQualification("70");
				} else if (searchReq.getHighestQualification().equals("degree")) {
					searchReq.setHighestQualification("71");
				} else {
					log.info("=========== not availabale highest qualification =========");
				}
			}

			if (searchReq.getCourseType() != null) {
				if (searchReq.getCourseType().equals("fullTime")) {
					searchReq.setCourseType("75");
				} else if (searchReq.getCourseType().equals("partTime")) {
					searchReq.setCourseType("76");
				} else if (searchReq.getCourseType().equals("DistanceLearning")) {
					searchReq.setCourseType("77");
				} else {
					log.info("============ not available course Type ==================");
				}
			}

			List<Map<String, Object>> searchSkill = jobPostingServiceImpl.SearchSkill(searchReq, "skills");
			List<Map<String, Object>> requiredSearchSkill = jobPostingServiceImpl.SearchSkill(searchReq,
					"permanentskills");
			List<Map<String, Object>> searchlocation = jobPostingServiceImpl.SearchSkill(searchReq, "location");
			List<Map<String, Object>> searchcourse = jobPostingServiceImpl.SearchSkill(searchReq, "course");
			List<Map<String, Object>> searchuniversity = jobPostingServiceImpl.SearchSkill(searchReq, "university");

			log.info("Skills is ===== " + searchSkill);

			List<String> skillNames = searchSkill.stream().map(skill -> (String) skill.get("tech_name"))
					.collect(Collectors.toList());
			List<String> requiredskillsName = requiredSearchSkill.stream().map(skill -> (String) skill.get("tech_name"))
					.collect(Collectors.toList());
			List<String> locationName = searchlocation.stream().map(location -> (String) location.get("city_name"))
					.collect(Collectors.toList());
			List<String> courseName = Optional.ofNullable(searchcourse).orElse(Collections.emptyList()) // Handle null
																										// list
					.stream().map(course -> course != null ? (String) course.get("course_name") : null) // Handle null
																										// map entry
					.filter(Objects::nonNull) // Remove null values
					.collect(Collectors.toList());
			List<String> universityName = Optional.ofNullable(searchuniversity).orElse(Collections.emptyList()).stream()
					.map(university -> university != null ? (String) university.get("inst_name") : null)
					.filter(Objects::nonNull).collect(Collectors.toList());
			searchReq.setLocationName(locationName);
			searchReq.setListRequiredSkills(requiredskillsName);
			List<Map<String, Object>> searchCandidate = jobPostingServiceImpl.SearchCandidatetest(searchReq);
			log.info("Candidate id is ==================== " + searchCandidate);
			responseModel.setJobPostingSkills(jobPostingServiceImpl.fetchDetailsjob("HFJ_JOB_POSTING_DETAILS", "FAS"));
			responseModel
					.setJobPostingLocation(jobPostingServiceImpl.fetchDetailsjob("HFJ_JOB_POSTING_DETAILS", "FAL"));
			responseModel.setFetchCompany(jobPostingServiceImpl.fetchDetailsjob("HFJ_JOB_POSTING_DETAILS", "FAC"));
			responseModel.setInstitute(signupService.fetchDropDownData("getInstitute"));

			List<SearchReq> processCandidates = processCandidates1(searchCandidate, skillNames, searchReq, locationName,
					courseName, universityName);
			log.info("Processed Candidates like ::::: ================ " + processCandidates);

			response.setErrors(new APIErrorModel("0000", "Sucessfully fetched"));
			resp.setResultSearch(processCandidates);
			resp.setResponseModel(responseModel);
			response.setData(resp);

			if (response.getErrors().getErrorCode().equals("0000") && !searchReq.getIsVisible().equals("1")) {
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
				MapSqlParameterSource in = new MapSqlParameterSource();
				JSONObject json = new JSONObject();
				json.put("companyId", CompanyId);
				json.put("userId", userId);
				String jsonString = json.toString();
				in.addValue("Json_data", jsonString);
				in.addValue("flag", "employersearch");
				Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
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
			response.setErrors(new APIErrorModel("0000", "Sucessfully fetched"));

		} catch (Exception e) {
			// TODO: handle exception
			response.setErrors(new APIErrorModel("1111", "Exception Ocurred"));
			log.info("Exception is  result seearch candidates == " + e.getMessage());
			e.printStackTrace();
		}
		return response;

	}

	private static String formatSalary(double salary) {
		if (salary >= 100000) {
			return String.format("%.1f LPA", salary / 100000.0); // Format salary as LPA if it's over 1 lakh
		} else {
			return String.format("%.0f", salary); // Use the raw salary if it's less than 1 lakh
		}
	}

	private static String getFormattedTechSkills(String techNames, List<String> skillsName) {
		List<String> techSkillsList = Arrays.asList(techNames.split(","));
		return techSkillsList.stream().map(name -> {
			if (skillsName.contains(name.trim())) {
				return "<span class=\"highlight\">" + name.trim() + "</span>";
			} else {
				return "<span>" + name.trim() + "</span>";
			}
		}).collect(Collectors.joining(" | "));
	}

	private static String getFormattedInstitute(String techNames, List<String> skillsName) {
		List<String> techSkillsList = new ArrayList<>();
		techSkillsList.addAll(skillsName);

		if (techSkillsList.size() == 0) {
			return "<span>" + techNames + "</span>";
		}

		return techSkillsList.stream().map(name -> {
			if (skillsName.contains(name.trim())) {
				return "<span class=\"highlight\">" + name.trim() + "</span>";
			} else {
				return "<span>" + name.trim() + "</span>";
			}
		}).collect(Collectors.joining(" | "));
	}

//	public static List<SearchReq> processCandidates(List<Map<String, Object>> searchCandidates, List<String> skillsName)
//			throws Exception {
//		List<SearchReq> searchData = new ArrayList<>();
//
//		for (Map<String, Object> candidate : searchCandidates) {
//			// Extract candidate details from the map
//			String candidateId = candidate.get("candidate_id") != null ? candidate.get("candidate_id").toString() : "";
//			String TechId = candidate.get("tech_id") != null ? candidate.get("tech_id").toString() : "";
//			String candidateName = candidate.get("candidate_name") != null ? candidate.get("candidate_name").toString()
//					: "";
//			String mobileNumber = candidate.get("alternate_mobile") != null
//					? candidate.get("alternate_mobile").toString()
//					: "";
//			String currentLocation = candidate.get("current_location") != null
//					? candidate.get("current_location").toString()
//					: "";
//			String totalExpYears = candidate.get("total_exp_years") != null
//					? candidate.get("total_exp_years").toString()
//					: "0";
//			String totalExpMonths = candidate.get("total_exp_months") != null
//					? candidate.get("total_exp_months").toString()
//					: "0";
//			String expectedCtc = candidate.get("expected_ctc") != null ? candidate.get("expected_ctc").toString()
//					: "0.0";
//			String courseName = candidate.get("course_names") != null ? candidate.get("course_names").toString() : "";
//			String instituteName = candidate.get("inst_names") != null ? candidate.get("inst_names").toString() : "";
//			String courseEndYear = candidate.get("course_end_years") != null
//					? candidate.get("course_end_years").toString()
//					: "";
//
//			// Handle city names and tech names (these could be lists or strings)
//			String cityNames = candidate.get("city_names") != null ? candidate.get("city_names").toString() : "";
//			String techNames = candidate.get("tech_names") != null ? candidate.get("tech_names").toString() : "";
//
//			// Handle profile image
//			byte[] profileImage = candidate.get("profile_image") != null ? (byte[]) candidate.get("profile_image")
//					: new byte[0];
//			String base64ProfileImage = new String(Base64.encodeBase64(profileImage), "UTF-8");
//
//			// Parse experience (years and months) into a single string
//			double totalExperience = Double.parseDouble(totalExpYears) + (Double.parseDouble(totalExpMonths) / 12.0);
//
//			// Format expected salary
//			double expectedSalary = Double.parseDouble(expectedCtc);
//			String formattedSalary = formatSalary(expectedSalary);
//
//			// Create a new SearchReq object for each candidate
//			SearchReq search = new SearchReq();
//			search.setSearchId(candidateId);
//			search.setTechid(TechId);
//			search.setSearchName(candidateName);
//			search.setSearchMobileNumber(mobileNumber);
//			search.setSearchCurrentLocation(currentLocation);
//			search.setSearchMinExp("0"); // Assuming minimum experience is 0
//			search.setSearchMaxExp(String.format("%.1f", totalExperience)); // Set max experience as the total
//																			// experience
//			search.setSearchMinSal("0.0"); // Assuming minimum salary is 0
//			search.setSearchMaxSal(formattedSalary); // Set formatted salary
//			search.setSearchPreferedLocation(cityNames); // Cities as a comma-separated string
//			search.setSearchCourse(courseName);
//			search.setSearchUniversity(instituteName);
//			search.setSearchEndYearOfCourse(courseEndYear);
//			search.setSearchKeySkills(getFormattedTechSkills(techNames, skillsName)); // Highlight skills if they exist
//																						// in `skillsName`
//			search.setSearchImage(base64ProfileImage); // Base64 encoded image
//			searchData.add(search);
//		}
//
//		return searchData;
//	}

	@SuppressWarnings("deprecation")
	public List<SearchReq> processCandidates1(List<Map<String, Object>> searchCandidates, List<String> skillsName,
			SearchReq searchCand, List<String> location, List<String> courses, List<String> universityName)
			throws Exception {
		List<SearchReq> searchData = new ArrayList<>();

		if (searchCandidates.size() > 0) {
			for (Map<String, Object> map : searchCandidates) {

				// Create a new SearchReq object for each candidate
				SearchReq search = new SearchReq();
				String SQL_SEARCH_candidate = "select count(candidateId) from hfj_job_planDeductionHistory where type='phoneNumber' and companyId=? and candidateId=?";
				Integer count = jdbcTemplate.queryForObject(SQL_SEARCH_candidate,
						new Object[] { searchCand.getCompanyId(), map.get("candidate_id") }, Integer.class);
				if (count > 0) {
					search.setTickMark("1");
				} else {
					search.setTickMark("0");
				}

				String SQL_VIEW_COUNT = "select count(candidateId) from hfj_job_planDeductionHistory where type='phoneNumber' and candidateId=?";
				Integer viewsCount = jdbcTemplate.queryForObject(SQL_VIEW_COUNT,
						new Object[] { map.get("candidate_id") }, Integer.class);
				search.setViewCount(String.valueOf(viewsCount));
				String SQL_DOWNLOAD_COUNT = "select count(candidateId) from hfj_job_planDeductionHistory where type='resumeDownload' and candidateId=?";
				Integer downloadCount = jdbcTemplate.queryForObject(SQL_DOWNLOAD_COUNT,
						new Object[] { map.get("candidate_id") }, Integer.class);

				String SQL_VIEW_COMMENT = "SELECT comments,created_date FROM hfj_employer_comment where companyId=? and candidateId=?";
				List<Map<String, Object>> rows = jdbcTemplate.queryForList(SQL_VIEW_COMMENT, searchCand.getCompanyId(),
						map.get("candidate_id"));
				List<Map<String, String>> commentDetails = new ArrayList<>();
				for (Map<String, Object> data : rows) {
					String comment = data.get("comments").toString();
					String date = data.get("created_date").toString();

					date = date.replace("T", " ");
					DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
					LocalDateTime dateTime = LocalDateTime.parse(date, inputFormatter);

					DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd-MMM-yyyy hh:mma");
					String formattedDateTime = dateTime.format(outputFormatter);

					HashMap<String, String> commentMap = new HashMap<>();
					commentMap.put("comment", comment);
					commentMap.put("date", formattedDateTime.toLowerCase());
					commentDetails.add(commentMap);
				}
				search.setDetailsComment(commentDetails);
				search.setViewCount(String.valueOf(viewsCount));
				search.setDownloadCount(String.valueOf(downloadCount));
				search.setSearchId(Optional.ofNullable(map.get("candidate_id")).map(Object::toString).orElse(""));
				search.setSearchName(Optional.ofNullable(map.get("candidate_name")).map(Object::toString).orElse(""));
				search.setSearchMobileNumber(
						Optional.ofNullable(map.get("alternate_mobile")).map(Object::toString).orElse(""));
				search.setSearchCurrentLocation(
						Optional.ofNullable(map.get("current_location")).map(Object::toString).orElse(""));
				search.setSearchMinExp("0");
				search.setSearchMaxExp(
						Optional.ofNullable(map.get("totalExperience")).map(Object::toString).orElse("0 Years")); // experience
				search.setSearchMinSal("0.0");
				String maxCtc = (Optional.ofNullable(map.get("expected_ctc")).map(Object::toString)).orElse("0.0");
				double expectedSalary = Double.parseDouble(maxCtc);
				String formattedSalary = formatSalary(expectedSalary);
				search.setSearchMaxSal(formattedSalary);
				search.setSearchPreferedLocation(getFormattedTechSkills(
						Optional.ofNullable(map.get("city_names")).map(Object::toString).orElse("Not Available"),
						location));
				search.setSearchCourse(getFormattedTechSkills(
						Optional.ofNullable(map.get("course_name")).map(Object::toString).orElse("Not Available"),
						courses));
				search.setSearchUniversity(getFormattedInstitute(
						Optional.ofNullable(map.get("inst_name")).map(Object::toString).orElse(""), universityName));
				search.setSearchEndYearOfCourse(
						Optional.ofNullable(map.get("course_end_year")).map(Object::toString).orElse(null));
				search.setSearchKeySkills(getFormattedTechSkills(
						Optional.ofNullable(map.get("skills_name")).map(Object::toString).orElse(""), skillsName)); // Highlight
																													// skills
																													// if
																													// they
																													// exist
																													// in
																													// `skillsName`
				byte[] profileImage = Optional.ofNullable(map.get("profile_image")).map(obj -> (byte[]) obj)
						.orElse(new byte[0]);
				String base64ProfileImage = new String(Base64.encodeBase64(profileImage), "UTF-8");
				search.setSearchImage(base64ProfileImage); // Base64 encoded image
				search.setSearchSimilarProfiles(Optional.ofNullable(searchCandidates)
						.map(list -> list.size() + " similar profiles").orElse("0 similar profiles"));
				search.setLastlogin(Optional.ofNullable(map.get("last_login")).map(Object::toString).orElse(null));
				search.setCreatedDate(Optional.ofNullable(map.get("created_date")).map(Object::toString).orElse(null));
				boolean status = false;
				boolean requiredSkills = true;
				if (searchCand.getListRequiredSkills().size() > 0) {
					List<String> skillspresent = Arrays.stream(map.get("skills_name").toString().split(","))
							.map(String::trim) // Remove extra spaces
							.filter(s -> !s.isEmpty()) // Remove empty values
							.collect(Collectors.toList());
					if (!skillspresent.containsAll(searchCand.getListRequiredSkills())) {
						requiredSkills = false;
					}

				}
				if (requiredSkills) {
					if (searchCand.getActivein() != null) {
						if (search.getLastlogin() != null) {

							status = getlastgoin(search.getLastlogin(), searchCand.getActivein());
							if (status == true) {
								String inputDate = search.getLastlogin().split("T")[0];
								DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
								DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

								LocalDate date = LocalDate.parse(inputDate, inputFormatter);
								String formattedDate = date.format(outputFormatter);
								search.setLastActive(formattedDate);
								searchData.add(search);
							}

						} else {
							status = getlastgoin(search.getCreatedDate(), searchCand.getActivein());
							if (status == true) {
								String inputDate = search.getCreatedDate().split("T")[0];
								DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
								DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

								LocalDate date = LocalDate.parse(inputDate, inputFormatter);
								String formattedDate = date.format(outputFormatter);
								search.setLastActive(formattedDate);
								searchData.add(search);
							}
						}
					} else {
						if (search.getLastlogin() != null) {
							String inputDate = search.getLastlogin().split("T")[0];
							DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
							DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

							LocalDate date = LocalDate.parse(inputDate, inputFormatter);
							String formattedDate = date.format(outputFormatter);
							search.setLastActive(formattedDate);

						} else {
							if (search.getCreatedDate() != null) {
								String inputDate = search.getCreatedDate().split("T")[0];
								DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
								DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy");

								LocalDate date = LocalDate.parse(inputDate, inputFormatter);
								String formattedDate = date.format(outputFormatter);
								search.setLastActive(formattedDate);
							} else {
								search.setLastActive("");
							}

						}
						searchData.add(search);
					}
				}

			}
		}

		return searchData;
	}

	public boolean getlastgoin(String data, String days) {
		try {
			int howManyDays = Optional.ofNullable(days).map(Integer::parseInt).orElse(0);

			LocalDate today = LocalDate.now();
			LocalDate pastDate = today.minusDays(howManyDays);

			// Clean input date: Remove time component
			String cleanedDate = data.split("T")[0];

			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
			LocalDate inputDate = LocalDate.parse(cleanedDate, formatter);

			// Check if inputDate falls between pastDate and today (inclusive)
			return (inputDate.isEqual(pastDate) || inputDate.isAfter(pastDate))
					&& (inputDate.isEqual(today) || inputDate.isBefore(today));

		} catch (Exception e) {
			log.info("Exception in date format: " + e.getMessage());
			return false; // Return false if an error occurs
		}
	}

	@Override
	public ServiceResponseWrapperModel<SearchResp> saveSearch(SearchReq searchReq) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(searchReq))
					.addValue("flag", "saveSearch");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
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
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SearchResp> createFolder(SearchReq searchReq) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		try {
			String type = null;
			String procname = null;
			if (searchReq.getFolderId() != null && searchReq.getFolderName() != null) {
				type = "updateFolder";
				procname = "HFJ_FOLDER_GET_DETAILS";
			} else {
				type = "createFolder";
				procname = "HFJ_SEARCH_INUP";
			}
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(searchReq))
					.addValue("flag", type);

			Map<String, Object> out = simpleJdbcCall.withProcedureName(procname).execute(in);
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
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SearchResp> fetchFolderDetails(SearchReq searchReq) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		SearchResp resp = new SearchResp();
		List<SearchReq> folder = new ArrayList<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(searchReq))
					.addValue("flag", "fetchFolderDetails");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					SearchReq folderDetails = new SearchReq();
					folderDetails.setId(map.get("id") != null ? map.get("id").toString() : null);
					folderDetails
							.setFolderName(map.get("folder_name") != null ? map.get("folder_name").toString() : null);
					folder.add(folderDetails);
				}
				resp.setFolderDetails(folder);
				response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			response.setData(resp);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SearchResp> addExistingFolder(SearchReq searchReq) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);// add Existing folder to candidate Id
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(searchReq))
					.addValue("flag", "addCandidateToFolder");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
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
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SearchResp> clickDeduct(DeductionPoints deduct) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);// add Existing folder to candidate Id
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(deduct))
					.addValue("flag", deduct.getType());

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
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
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;
	}

//	public List<Map<String, Object>> FilterCondition(List<Map<String, Object>> candidates , SearchReq searchReq) {
//		List<Map<String, Object>> filteredCandidates = candidates.stream()
//	            .filter(candidate -> {
//	                // Get comma-separated tech_names and city_names and split them into lists
//	                String techNamesStr = (String) candidate.get("tech_names");
//	                String cityNamesStr = (String) candidate.get("city_names");
//
//	                // Split the strings into lists
//	                List<String> techNames = Arrays.asList(techNamesStr.split(","));
//	                List<String> cityNames = Arrays.asList(cityNamesStr.split(","));
//
//	                // Check if the candidate has any required tech_name and city_name
//	                return !Collections.disjoint(searchReq.getSkill(), techNames) &&
//	                       !Collections.disjoint(searchReq.get, cityNames);
//	            })
//	            .collect(Collectors.toList());
//
//	        // Output the filtered candidates
//	        filteredCandidates.forEach(System.out::println);
//
//		return filteredCandidates;
//	}

	// shahrukh

	@Override
	public ServiceResponseWrapperModel<SearchReq> searchByEmail(SearchRequest data) {
		// TODO Auto-generated method stub
//		boolean response = false;
		ServiceResponseWrapperModel<SearchReq> response = new ServiceResponseWrapperModel<>();
		try {

			final String SQL_SEARCH_USER = "SELECT * FROM HFJ_CANDIDATE_USER_MASTER WHERE CANDIDATE_EMAIL = ? OR CANDIDATE_MOBILE = ?";
			List<Map<String, Object>> queryForList = jdbcTemplate.queryForList(SQL_SEARCH_USER,
					new Object[] { data.getEmail(), data.getEmail() });

			log.info(queryForList);
			if (queryForList.size() > 0) {
				
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) queryForList;
				for (Map<String, Object> map : resultSet) {
					
					SearchReq req = new SearchReq();
					req.setId(Optional.ofNullable(map.get("candidate_id")).map(Object::toString).orElse(""));
					req.setLastlogin(Optional.ofNullable(map.get("last_login")).map(Object::toString).orElse(""));
					response.setData(req);
				}
				response.setErrors(new APIErrorModel("200", "true"));
			} else {
				response.setErrors(new APIErrorModel("200", "false"));
			}

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;
	}
	// shahrukh

	@Override
	public ServiceResponseWrapperModel<SearchResp> managesearchdetails(managesearchmodel managesearch) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		SearchResp resp = new SearchResp();
		List<managesearchmodel> savedDetails = new ArrayList<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(managesearch))
					.addValue("flag", "fetchsavesearchdetails");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					managesearchmodel searchmodel = new managesearchmodel();
					searchmodel.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					searchmodel.setFoldername(Optional.ofNullable(map.get("name")).map(Object::toString).orElse(""));
					searchmodel.setCreatedDate(Optional.ofNullable(map.get("formattedDate")).map(Object::toString)
							.map(date -> "Created on " + date).orElse(""));
					searchmodel.setSavedSkills(Optional.ofNullable(map.get("skills")).map(Object::toString).orElse(""));
					searchmodel.setSavedMinExp(
							Optional.ofNullable(map.get("minExperience")).map(Object::toString).orElse(""));
					searchmodel.setSavedMaxExp(
							Optional.ofNullable(map.get("maxExperience")).map(Object::toString).orElse(""));
					searchmodel.setSavedLocation(
							Optional.ofNullable(map.get("location")).map(Object::toString).orElse(""));
					searchmodel.setSavedMinSalary(
							Optional.ofNullable(map.get("minSalary")).map(Object::toString).orElse(""));
					searchmodel.setSavedMaxSalary(
							Optional.ofNullable(map.get("maxSalary")).map(Object::toString).orElse(""));
					searchmodel
							.setSavedCompany(Optional.ofNullable(map.get("company")).map(Object::toString).orElse(""));
					searchmodel.setSavedNoticePeriod(
							Optional.ofNullable(map.get("noticePeriod")).map(Object::toString).orElse(""));
					searchmodel.setSavedHighestQualification(
							Optional.ofNullable(map.get("higheshQualification")).map(Object::toString).orElse(""));
					searchmodel.setSavedCourse(
							Optional.ofNullable(map.get("specialization")).map(Object::toString).orElse(""));
					searchmodel.setSavedCourseType(
							Optional.ofNullable(map.get("courseType")).map(Object::toString).orElse(""));
					searchmodel.setSavedInstitute(
							Optional.ofNullable(map.get("institute")).map(Object::toString).orElse(""));
					searchmodel.setSavedGender(Optional.ofNullable(map.get("gender")).map(Object::toString).orElse(""));
					searchmodel.setSavedReadyToLocate(
							Optional.ofNullable(map.get("isReadyTolocate")).map(Object::toString).orElse(""));
					savedDetails.add(searchmodel);
				}
				resp.setManageSearchDetails(savedDetails);
				response.setData(resp);
				response.setErrors(new APIErrorModel("0000", "Saved Sucessfully"));
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured ========== " + e.getMessage());
			response.setErrors(new APIErrorModel("1111", "Saved Sucessfully"));
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> updatesavesearchdetails(managesearchmodel managesearchdetails) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);// add Existing folder to candidate Id
			SqlParameterSource in = new MapSqlParameterSource()
					.addValue("Json_data", new JSONObject(managesearchdetails))
					.addValue("flag", managesearchdetails.getType());

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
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
			// TODO: handle exception
			e.printStackTrace();
		}
		return response;

	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> addComments(SearchReq searchreq) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);// add Existing folder to candidate Id
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(searchreq))
					.addValue("flag", "addcomments");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_SEARCH_INUP").execute(in);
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
			// TODO: handle exception
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			log.info("Exception is occured === " + e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> checkPoints(SearchReq searchreq) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		Dashboard dash = new Dashboard();
		try {

			String sql1 = "select sum(points) from hfj_job_plandeductionhistory where Type='posting' and  status=0 and companyId=(select company_id from hfj_company_user_master where id=?)";
			List<Map<String, Object>> rows1 = jdbcTemplate.queryForList(sql1, searchreq.getUserId());
			for (Map<String, Object> map1 : rows1) {
				dash.setUsedPost(Optional.ofNullable(map1.get("sum(points)")).map(Object::toString).orElse("0"));
			}

			String sql2 = "select sum(points) from hfj_job_plandeductionhistory where (Type='phoneNumber' or Type='resumeDownload') and companyId=(select company_id from hfj_company_user_master where id=?)";
			List<Map<String, Object>> rows2 = jdbcTemplate.queryForList(sql2, searchreq.getUserId());
			for (Map<String, Object> map1 : rows2) {
				dash.setUsedViews(Optional.ofNullable(map1.get("sum(points)")).map(Object::toString).orElse("0"));
			}

			String sql3 = "select sum(points) from hfj_job_plandeductionhistory where Type='search' and  status=0 and companyId=(select company_id from hfj_company_user_master where id=?)";
			List<Map<String, Object>> rows3 = jdbcTemplate.queryForList(sql3, searchreq.getUserId());
			for (Map<String, Object> map1 : rows3) {
				dash.setUsedSearch(Optional.ofNullable(map1.get("sum(points)")).map(Object::toString).orElse("0"));
			}

			String sql4 = "select searches,clicks,job_posting from hfj_job_plan where status=1 and companyId=(select company_id from hfj_company_user_master where id=?)";
			List<Map<String, Object>> rows4 = jdbcTemplate.queryForList(sql4, searchreq.getUserId());
			for (Map<String, Object> map1 : rows4) {
				dash.setTotalPosting(Optional.ofNullable(map1.get("job_posting")).map(Object::toString).orElse("0"));
				dash.setTotalClicks(Optional.ofNullable(map1.get("clicks")).map(Object::toString).orElse("0"));
				dash.setTotalSearches(Optional.ofNullable(map1.get("searches")).map(Object::toString).orElse("0"));
			}

			response.setErrors(new APIErrorModel("0000", "Sucessfully fetched"));
			resp.setUserdetails(dash);
			response.setData(resp);

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Error occured in service in checkPoints "));
			log.info("Exception is occured === " + e.getMessage());
		}
		return response;
	}

}
