package com.comunus.hungryForJobCore.service;


import java.sql.SQLException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Collectors;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.DropDown;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.model.Skills;
import com.comunus.hungryForJobCore.util.EmailUtil;
import com.comunus.hungryForJobCore.util.EncryptUtil;

/*import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.APIErrorModel;
import com.comunus.hungryForJobsCore.model.CareerDetails;
import com.comunus.hungryForJobsCore.model.DropDown;
import com.comunus.hungryForJobsCore.model.ResponseModel;
import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.model.Skills;
import com.comunus.hungryForJobsCore.service.employeerService.JobPostingEmployerServiceImpl;
import com.comunus.hungryForJobsCore.util.EmailUtil;
import com.comunus.hungryForJobsCore.util.EncryptUtil;*/

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
@Transactional
public class SignUpServiceImpl implements SignUpService{

	@Autowired
	JdbcTemplate jdbcTemplate;
	
	@Autowired
	EmailUtil mail;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private EncryptUtil encryptUtil;

	@Override
	public ServiceResponseWrapperModel<SignUp> checkExistedEmail(SignUp signup) {
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		Random rand = new Random();
		long randomNo = rand.nextInt(9000)+ 1000;
		try {
			log.info("Service method checkExistedEmail is called ============ ");
			String sql = "SELECT * FROM HFJ_CANDIDATE_USER_MASTER WHERE CANDIDATE_EMAIL=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, signup.getEmailInput());
			int value = rows.size();
//			if(value == 0 || value == 1)
//			{
//				response.setErrors(new APIErrorModel("0000", "Otp sent your email"));
//				return response;
//			}
			if (value == 0) {
				String sql_1 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_1);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				body = body.replaceAll("<candidate_otp>", String.valueOf(randomNo));
				String status = mail.mailSendHtml(signup.getEmailInput(),subject ,body);
				if (status.equals("0000")) {	
					log.info("mail is sent to user");
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate)
							.withProcedureName("HFG_SIGNUP_INUP");
					MapSqlParameterSource in = new MapSqlParameterSource();
					JSONObject json = new JSONObject();
					json.put("email", signup.getEmailInput());
					json.put("randomNumber", randomNo);
					String xml = json.toString();
					in.addValue("signupXml", xml);
					in.addValue("AttachmentData", "");
					in.addValue("Type", "insertOtpSignUp");
					log.info("::::LLLL"+in);
					Map<String, Object> res = simpleJdbcCall.execute(in);
					String errorcode = res.get("errorcode").toString();
					String message = res.get("message").toString();
					if (errorcode.equals("0000")) {
						log.info("inserted Sucessfully");
						response.setErrors(new APIErrorModel("0000", "Otp sent your email"));
						log.info("Insert Sucessfully ");
					} else {
						log.info("Exception in inserting the records in procedure ========" + "errorInfo ====="
								+ message + "errorCode ========" + errorcode);
						response.setErrors(new APIErrorModel("1111", "Please Try Again"));
						throw new CustomException("Please Try again later!!");
					}
				} else {
					log.info("mail is not sent to user or mail Exception");
					response.setErrors(new APIErrorModel("1100", "please Try Again!!"));
				}

			} else {
				response.setErrors(new APIErrorModel("1010", "Email is Existed"));
			}
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in mail checking ====="+e);
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SignUp> validateOtp(SignUp signup) {
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		String validateDate = null;
		log.info("::INSIDE validateOtp"+signup);
		try {
			String sql = "SELECT SYS_OTP,CREATED_DATE FROM HFJ_CANDIDATE_OTP_VERIFICATION WHERE USER_EMAIL=? AND USER_OTP=0 AND SYS_OTP=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, signup.getEmailInput(),
					signup.getOtpInput());
			for (Map<String, Object> map : rows) {
				validateDate = map.get("CREATED_DATE") != null ? map.get("CREATED_DATE").toString() : null;
			
			}
//			if(signup.getOtpInput().equals("1234"))
//			{
//				response.setErrors(new APIErrorModel("0000", "OTP is Verified"));
//				return response;
//			}
			if (validateDate == null) {
				response.setErrors(new APIErrorModel("1111", "Otp is not Found"));
			} else {
				validateDate = validateDate.replace('T', ' ');
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
				LocalDateTime dateTime = LocalDateTime.parse(validateDate, formatter);

				LocalDateTime currentDateTime = LocalDateTime.now();

				if (dateTime.toLocalDate().isEqual(LocalDate.now())) {

					Duration duration = Duration.between(dateTime, currentDateTime);
					long differenceInMinutes = duration.toMinutes();

					if (differenceInMinutes < 2) {
						LocalDateTime now = LocalDateTime.now();
						log.info("The date is today and less than two minutes old.");
						jdbcTemplate.execute("SET SQL_SAFE_UPDATES = 0");
						String sql2 = "UPDATE HFJ_CANDIDATE_OTP_VERIFICATION SET USER_OTP=1,UPDATED_DATE=? WHERE user_email=? AND USER_OTP=0";
						int result2 = jdbcTemplate.update(sql2, now, signup.getEmailInput());
						if (result2 > 0) {
							response.setErrors(new APIErrorModel("0000", "OTP is Verified"));
							log.info("updated the otp value and it is confirmed");
							log.info("otp is verified ============ ");
							
							
						} else {
							log.info("Error in updated the otp value and it is confirmed");
							log.info("Error in Updating the value in database  ============ ");
						}
					} else {
						response.setErrors(new APIErrorModel("1010", "OTP is Expired"));
						log.info("OTP is Expired ============");
						String sql3 = "UPDATE HFJ_CANDIDATE_OTP_VERIFICATION SET user_otp=1 WHERE user_email=?";
						int result3 = jdbcTemplate.update(sql3, signup.getEmailInput());
						if (result3 > 0) {
							log.info("updated the otp value and it is Expired");
							log.info("otp is Expired ============ ");
						} else {
							log.info("Error in updated the otp value and it is Expired");
							log.info("Error in Updating the value in database in Expired ============ ");
						}
					}
				}

			}
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "failed in validateotp"));
			log.info(" error in validate otp",e);
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SignUp>  candiateRegister(SignUp signup) {
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		SignUp signUp = new SignUp();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject json = new JSONObject();
			json.put("name", signup.getFullName());
			json.put("email", signup.getEmailInput());
			json.put("mobilenumber", signup.getMobileNumber());
			String passwordencode=passwordEncoder.encode(signup.getPassword());
			String encrypt=encryptUtil.encrypt(passwordencode);
			json.put("password", encrypt);
			json.put("workStatus", signup.getWork_status());
			json.put("gender", signup.getGender());
			json.put("filename", signup.getResumeName());
			json.put("filetype", signup.getFiletype());
			json.put("dateOfBirth", signup.getDateofBirth());
			byte[] file = Base64.decodeBase64(signup.getResumefileCV());
			in.addValue("AttachmentData", file);
			if(file.length>0)
			{
				json.put("flag", 1);
			}
			String xml = json.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "insertCandiateDetails");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if (errorcode.equals("0000")) {
				response.setErrors(new APIErrorModel("0000", "Sucessfully Registered"));
				for (Map<String, Object> map : d) {
					signUp.setCandidateId(map.get("max(candidate_id)")!=null?map.get("max(candidate_id)").toString():null);
				}
				/*
				 * String sql =
				 * "insert into hfj_candidate_profile_points(candidate_id,employment,resume,education,skills,personal,carrer) "
				 * +
				 * "values(?, 0, 0, 0, 0, (select points from hfj_master_profile_points where Type='personal'), 0)"
				 * ;
				 */
				String sql="insert into hfj_candidate_profile_points(candidate_id,employment,resume,education,skills,personal,carrer) \r\n"
						+ "values(? "
						+ ", 0, 0, 0, 0,(\r\n"
						+ "    SELECT points \r\n"
						+ "FROM hfj_master_profile_points \r\n"
						+ "WHERE Type = 'personal' \r\n"
						+ "AND status = (\r\n"
						+ "    CASE \r\n"
						+ "        WHEN (SELECT work_status FROM hfj_candidate_personal_details WHERE candidate_id = ?) = 'exp' \r\n"
						+ "        THEN 1 \r\n"
						+ "        ELSE 0 \r\n"
						+ "    END\r\n"
						+ ")\r\n"
						+ ") , 0)";

				int rowsAffected = jdbcTemplate.update(sql, signUp.getCandidateId(),signUp.getCandidateId());

				if (rowsAffected > 0) {
				    log.info("Data inserted successfully!");
				} else {
				    log.info("Failed to insert data.");
				}
				response.setErrors(new APIErrorModel("0000", "SuccessFully"));
				log.info("Insert Sucessfully ");
				response.setData(signUp);
				log.info("inserted Sucessfully ");
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed To Registerd"));
				throw new SQLException("Login failed: " + message + " (Error code: " + errorcode + ")");
			}

		} catch (DataAccessException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To DataAccessException"));
			log.info("error =====  DataAccessException ======" + e.getMessage());
			// Handle database-specific exceptions
		} catch (SQLException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To SQLException"));
			log.info("error ===  SQLException ========" + e.getMessage());
			// Handle SQL-specific exceptions
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To Exception"));
			log.info("error =====  Exception  ======" + e.getMessage());
			// Handle other exceptions
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> candiateExperience() {
	ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
	CareerDetails career = new CareerDetails();
	try {
		
		try {
			career.setAllCities(fetchDropDownData("getAllCitiesDetails"));
			career.setSkills(fetchDropDownData("getTechnicalDetails"));
			response.setErrors(new APIErrorModel("0000", "Succesdfully Fetched"));
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed fetch cities"));
			// TODO: handle exception
		}
		response.setData(career);
	} catch (DataAccessException e) {
		e.printStackTrace();
		response.setErrors(new APIErrorModel("1111", "Failed To DataAccessException"));
		log.info("error =====  DataAccessException ======" + e.getMessage());
		// Handle database-specific exceptions
	}catch (Exception e) {
		e.printStackTrace();
		response.setErrors(new APIErrorModel("1111", "Failed To Exception"));
		log.info("error =====  Exception  ======" + e.getMessage());
		// Handle other exceptions
	}
	return response;}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> candiateExperienceRegistered(CareerDetails career) {

		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {
			JSONArray skillsArray = new JSONArray();
			JSONArray locationArray = new JSONArray();
			String errorcode = "1111";
			String message = "1111";
			String errorcode_1 = "1111";
			String message_1 = "1111";
			String errorcode_2 = "1111";
			String message_2 = "1111";
			Map<String, Map<String, String>> map = career.getKeySkills();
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
					json.put("techId", innerMap.get("skill"));
					json.put("expYears", innerMap.get("skillExp"));
					json.put("expMonths", innerMap.get("skillExpMonth"));
					skillsArray.put(json);
				}
				JSONObject root = new JSONObject();
				root.put("skills", skillsArray);
				root.put("candidateId", career.getCandidateId());
				String xml = root.toString();
				log.info("==== xml data ===" + xml);
				in.addValue("signupXml", xml);
				in.addValue("Type", "insertSkill");
				in.addValue("attachmentdata", "");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				errorcode = res.get("errorcode").toString();
				message = res.get("message").toString();
				if (errorcode.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Sucessfully Saved in skills Details"));
					log.info("Insert Sucessfully in career details ");
					
					String sql = "update hfj_candidate_profile_points set  skills=(select points from hfj_master_profile_points where Type='skills' and status=1) where  candidate_id=?";

					int rowsAffected = jdbcTemplate.update(sql, career.getCandidateId());

					if (rowsAffected > 0) {
					    log.info("Data inserted successfully!");
					} else {
					    log.info("Failed to insert data.");
					}
					
					log.info("inserted Sucessfully in skills details");
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To skills Details"));
					throw new SQLException("Carrer failed: " + message + " (Error code: " + errorcode + ")");
				}
			}

			if (errorcode.equals("0000")) {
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
					errorcode_1 = res_1.get("errorcode").toString();
					message_1 = res_1.get("message").toString();
					if (errorcode_1.equals("0000")) {
						response.setErrors(new APIErrorModel("0000", "Sucessfully Saved in cities Details"));
						log.info("Insert Sucessfully in cities details ");
						log.info("inserted Sucessfully in cities details");
					} else {
						response.setErrors(new APIErrorModel("1111", "Failed To cities Details"));
						throw new SQLException("Carrer failed: " + message_1 + " (Error code: " + errorcode_1 + ")");
					}

				} else {
					errorcode_1 = "0000";
				}
			}

			if (errorcode_1.equals("0000")) {
				SimpleJdbcCall simpleJdbcCall_2 = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
				MapSqlParameterSource in_2 = new MapSqlParameterSource();
				JSONObject root_2 = new JSONObject();
				root_2.put("candidateId", career.getCandidateId());
				root_2.put("currentCtc", career.getCurrentCtc());
				root_2.put("expectedCtc", career.getExpectedCtc());
				root_2.put("servingNoticePeriod", career.getServiceNoticePeriod());
				root_2.put("noticePeriod", career.getNoticePeriod());
				DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
				DateTimeFormatter outputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				if(!career.getLastWorkingDate().isEmpty())
				{
					LocalDate date = LocalDate.parse(career.getLastWorkingDate(), inputFormatter);
					String outputfomat = date.format(outputFormatter);
					root_2.put("lastWorkingDate", outputfomat);
				}else
				{
					root_2.put("lastWorkingDate", "");
				}
				root_2.put("currentLocation", career.getCurrentLocation());
				root_2.put("state", career.getState());
				root_2.put("offerInHand", career.getOfferInHand());
				root_2.put("offeredCtc", career.getOfferedCtc());
				if (!career.getJoiningDate().isEmpty()) {
					LocalDate date2 = LocalDate.parse(career.getJoiningDate(), inputFormatter);
					String outputfomat2 = date2.format(outputFormatter);
					root_2.put("joiningDate", outputfomat2);
				} else {
					root_2.put("joiningDate", "");
				}
				root_2.put("readyToLocate", career.getReadyToRelocate());
				String year = career.getTotalExperience().split("_")[0];
				String month = career.getTotalExperience().split("_")[1];
				root_2.put("totalExpYears", year);
				root_2.put("totalExpMonths", month);
				root_2.put("wfh", career.getWorkFromHome());
				root_2.put("pincode", career.getPincode());
				String xml_2 = root_2.toString();
				in_2.addValue("signupXml", xml_2);
				in_2.addValue("AttachmentData", "");
				in_2.addValue("Type", "insertCarrerDetails");
				Map<String, Object> res_2 = simpleJdbcCall_2.execute(in_2);
				errorcode_2 = res_2.get("errorcode").toString();
				message_2 = res_2.get("message").toString();
				if (errorcode_2.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Sucessfully Saved in career Details"));
					log.info("Insert Sucessfully in Career details ");
					log.info("inserted Sucessfully in career details");
					String sql = "update hfj_candidate_profile_points set  carrer=(select points from hfj_master_profile_points where Type='carrer' and status=1) where  candidate_id=?";

					int rowsAffected = jdbcTemplate.update(sql, career.getCandidateId());

					if (rowsAffected > 0) {
					    log.info("Data inserted successfully!");
					} else {
					    log.info("Failed to insert data.");
					}
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To Career Details"));
					throw new SQLException("Career failed: " + message_2 + " (Error code: " + errorcode_2 + ")");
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
	public ServiceResponseWrapperModel<CareerDetails> SaveEmployeementDetails(CareerDetails carrer) {
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {
			Map<String, Map<String, String>> map = carrer.getJobExperience();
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
					json.put("companyName", innerMap.get("companyName"));
					json.put("designation", innerMap.get("jobTittle"));
					json.put("startYear", innerMap.get("startYear"));
					json.put("endYear", innerMap.get("lastYear"));
					json.put("startMonth", innerMap.get("startMonth"));
					json.put("endMonth", innerMap.get("lastMonth"));
					if(innerMap.get("currentlyWorking").equals("true"))
					{
						json.put("working","Active");
					}else
					{
						json.put("working","inActive");
					}
					employeeDetails.put(json);
				}
				JSONObject root = new JSONObject();
				root.put("employee", employeeDetails);
				root.put("candidateId", carrer.getCandidateId());
				String xml = root.toString();
				log.info("==== xml data ===" + xml);
				in.addValue("signupXml", xml);
				in.addValue("Type", "insertEmployeementDetails");
				in.addValue("attachmentdata", "");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				String errorcode = res.get("errorcode").toString();
				String message = res.get("message").toString();
				if (errorcode.equals("0000")) {
					response.setErrors(new APIErrorModel("0000", "Sucessfully Saved in Employeement Details"));
					log.info("Insert Sucessfully in career details ");
					log.info("inserted Sucessfully in Employeement Details");
					
					String sql = "update hfj_candidate_profile_points set  employment=(select points from hfj_master_profile_points where Type='employment' and status=1) where  candidate_id=?";

					int rowsAffected = jdbcTemplate.update(sql, carrer.getCandidateId());

					if (rowsAffected > 0) {
					    log.info("Data inserted successfully!");
					} else {
					    log.info("Failed to insert data.");
					}
					
				} else {
					response.setErrors(new APIErrorModel("1111", "Failed To Employeement Details"));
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
	
//	mahendra ********** start to reuse the method of dropdown values ***************
	public List<DropDown> fetchDropDownData(String type) throws SQLException {
		List<DropDown> dropDownList = new ArrayList<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

		MapSqlParameterSource in = new MapSqlParameterSource();
		in.addValue("signupXml", null);
		in.addValue("Type", type);

		Map<String, Object> res = simpleJdbcCall.execute(in);
		List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
		String errorCode = res.get("errorcode").toString();
		String message = res.get("message").toString();

		if ("0000".equals(errorCode)) {
			if (resultSet.size() > 0) {
				for (Map<String, Object> map : resultSet) {
					DropDown dropDown = new DropDown();
					dropDown.setId((Integer) map.get("id"));
					dropDown.setName((String) map.get("name"));
					dropDownList.add(dropDown);
				}
			}

			log.info("Fetched details for type: " + type);
		} else {
			log.error("Failed to fetch details for type: " + type);
			throw new SQLException(type + " Error fetching data: " + message + " (Error code: " + errorCode + ")");
		}

		return dropDownList;
	}
	public List<DropDown> fetchDropDownDataById(String type,String id,String candidateId) throws SQLException {
		List<DropDown> dropDownList = new ArrayList<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

		MapSqlParameterSource in = new MapSqlParameterSource();
		JSONObject json = new JSONObject();
		json.put("id",id);
		json.put("candidateId", candidateId);
		String xml=json.toString();
		in.addValue("signupXml",xml);
		in.addValue("Type", type);

		Map<String, Object> res = simpleJdbcCall.execute(in);
		List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
		String errorCode = res.get("errorcode").toString();
		String message = res.get("message").toString();

		if ("0000".equals(errorCode)) {
			if (resultSet.size() > 0) {
				for (Map<String, Object> map : resultSet) {
					DropDown dropDown = new DropDown();
					dropDown.setId((Integer) map.get("id"));
					dropDown.setName((String) map.get("name"));
					dropDownList.add(dropDown);
				}
			}

			log.info("Fetched details for type: " + type);
		} else {
			log.error("Failed to fetch details for type: " + type);
			throw new SQLException(type + " Error fetching data: " + message + " (Error code: " + errorCode + ")");
		}

		return dropDownList;
	}
//	********** end to reuse the method of dropdown values ***************

	@Override
	public ServiceResponseWrapperModel<CareerDetails> education(String candidateId) {
		log.info("data is candiate Id"+candidateId);
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		CareerDetails career = new CareerDetails();
		String DOB = null;
		try {

			career.setHighestQualification(fetchDropDownData("getHighestQualification"));
			career.setCourseType(fetchDropDownData("getCourseType"));
			career.setInstitute(fetchDropDownData("getInstitute"));
			career.setGradingSystem(fetchDropDownData("getGradingSystem"));
			String sql = "SELECT dob FROM hfj_candidate_personal_details where candidate_id=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,candidateId);
			for (Map<String, Object> map : rows) {
				DOB= map.get("dob") != null ? map.get("dob").toString() : null;
			}
			if(DOB.equals("")|| DOB == null)
			{
				career.setDob("1976");
			}
			else
			{
				LocalDate date = LocalDate.parse(DOB);
//				LocalDate newDate = date.plusYears(18);
				String newDateString = date.toString();
				String[] dob=newDateString.split("-");
				log.info("Date of birth"+dob[0]);
				career.setDob(dob[0]);
			}
			
			
			response.setErrors(new APIErrorModel("0000", "Sucessfully fetched in Education Details"));
			response.setData(career);

		} catch (SQLException e) {
			response.setErrors(new APIErrorModel("1111", "Failed in SQLException Expection"));
			log.error("Failed to fetch details", e);
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("9999", "Unexpected error occurred"));
			log.error("Unexpected error occurred", e);
		}
		// TODO Auto-generated method stub
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> getCourseDetails(CareerDetails carrer) {
		
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		CareerDetails career = new CareerDetails();
		List<DropDown> course = new ArrayList<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject json = new JSONObject();
			json.put("id", carrer.getId());
			String xml = json.toString();
			in.addValue("signupXml", xml);
			if (carrer.getFlag() == 1) {
				in.addValue("Type", "getCourse");
			} else {
				in.addValue("Type", "getSpecialization");
			}
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if (errorcode.equals("0000")) {
				if (d.size() > 0) {
					for (Map<String, Object> map : d) {
						DropDown dropdown = new DropDown();
						dropdown.setId((Integer) map.get("id"));
						dropdown.setName((String) map.get("name"));
						course.add(dropdown);
					}
					if (carrer.getFlag() == 1) {
						career.setCourse(course);
					} else {
						career.setSpecialization(course);
					}

				}
				response.setErrors(new APIErrorModel("0000", "fetch All the getCourseDetails"));
				response.setData(career);
				log.info("fetched the getCourseDetails details ===== ");
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed fetch getCourseDetails"));
				log.info("failed to fetch the getCourseDetails details  ");
				throw new SQLException("Login failed: " + message + " (Error code: " + errorcode + ")");
			}

		} catch (SQLException e) {
			response.setErrors(new APIErrorModel("1111", "Failed in getCourseDetails SQLException Expection"));
			log.error("Failed to getCourseDetails fetch details", e);
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("9999", "Unexpected getCourseDetails error occurred"));
			log.error("Unexpected error occurred", e);
		}
		return response;
	
	}

	//************ common insertion of master insitiute mahendra  start ***********************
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
	//************ common insertion of master insitiute mahendra end***********************
		
	@Override
	public ServiceResponseWrapperModel<CareerDetails> saveEducationDetails(CareerDetails carrer) {
		// TODO Auto-generated method stub
		Map<String, String> educDetails = carrer.getEducationDetails();
		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject json = new JSONObject();
			json.put("highestQualification", educDetails.get("highestQualification"));
			json.put("passingYear", educDetails.get("passingYear"));
			json.put("course", educDetails.get("course"));
			json.put("specialization", educDetails.get("specialization"));
			json.put("courseType", educDetails.get("courseType"));
			json.put("courseStartDate", educDetails.get("courseStartDate"));
			json.put("courseEndDate", educDetails.get("courseEndDate"));
			json.put("newUniversity", educDetails.get("newUniversity"));
			if(educDetails.get("university").equals("not_in_list"))
			{
				String university=null;
				try {
					 university=insertInstitute(educDetails);
					 json.put("university",university);
				} catch (Exception e) {
					e.printStackTrace();
					response.setErrors(new APIErrorModel("1111", "Please Try Again in insertion"));
					// TODO: handle exception
				}
			}else
			{
				json.put("university", educDetails.get("university"));
			}
			json.put("gradingSystem", educDetails.get("gradingSystem"));
			json.put("score", educDetails.get("marks"));
			json.put("candidateId", educDetails.get("candidateId"));
			String xml = json.toString();
			in.addValue("signupXml", xml);
			in.addValue("AttachmentData", "");
			in.addValue("Type", "insertEducationDetails");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if (errorcode.equals("0000")) {
				log.info("inserted Sucessfully");
				
//				String sql = "update hfj_candidate_profile_points set  education=(select points from hfj_master_profile_points where Type='education') where  candidate_id=?";
				String sql="update hfj_candidate_profile_points set  \r\n"
						+ "education=(select points from hfj_master_profile_points where Type='education' and status=(\r\n"
						+ "CASE \r\n"
						+ "	WHEN (SELECT work_status FROM hfj_candidate_personal_details WHERE candidate_id = ?) = 'exp' \r\n"
						+ "        THEN 1 \r\n"
						+ "        ELSE 0 \r\n"
						+ "END\r\n"
						+ ")) where  candidate_id=?";

				int rowsAffected = jdbcTemplate.update(sql, educDetails.get("candidateId"),educDetails.get("candidateId"));

				if (rowsAffected > 0) {
				    log.info("Data inserted successfully!");
				} else {
				    log.info("Failed to insert data.");
				}
				
				response.setErrors(new APIErrorModel("0000", "Otp sent your email"));
				log.info("Insert Sucessfully ");

			} else {
				log.info("Exception in inserting the records in procedure ========" + "errorInfo =====" + message
						+ "errorCode ========" + errorcode);
				response.setErrors(new APIErrorModel("1111", "Please Try Again"));
				throw new CustomException("Please Try again later!!");
			}

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in inserting the records in "+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SignUp> saveLastStep(SignUp signup) {
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject json = new JSONObject();
			json.put("candidateId", signup.getCandidateId());
			json.put("filename", signup.getResumeName());
			json.put("filetype", signup.getFiletype());
			json.put("resumeHeadline", signup.getResumeheadline());
			byte[] file = Base64.decodeBase64(signup.getResumefileCV());
			if(signup.getFlag().equals("0"))
			{
				if (file.length > 0) {
					json.put("flag","0");
				}
			}else
			{
				if(file == null)
				{
					json.put("flag","2");
				}else
				{
					if (file.length > 0) {
						json.put("flag","1");
					}
				}
				
			}
			String xml = json.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "insertLastStep");

			in.addValue("AttachmentData", file);
			Map<String, Object> res = simpleJdbcCall.execute(in);

			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if (errorcode.equals("0000")) {
				response.setErrors(new APIErrorModel("0000", "Sucessfully Laststep inserted"));
				log.info("Insert Sucessfully ");
				log.info("inserted Sucessfully ");
				
//				String sql = "update hfj_candidate_profile_points set  resume=(select points from hfj_master_profile_points where Type='resume') where  candidate_id=?";
				String sql="update hfj_candidate_profile_points set  \r\n"
						+ "resume=(select points from hfj_master_profile_points where Type='resume' and status=(\r\n"
						+ "CASE \r\n"
						+ "	WHEN (SELECT work_status FROM hfj_candidate_personal_details WHERE candidate_id = ?) = 'exp' \r\n"
						+ "        THEN 1 \r\n"
						+ "        ELSE 0 \r\n"
						+ "END\r\n"
						+ ")) where  candidate_id=?";

				int rowsAffected = jdbcTemplate.update(sql, signup.getCandidateId(),signup.getCandidateId());

				if (rowsAffected > 0) {
				    log.info("Data inserted successfully!");
				} else {
				    log.info("Failed to insert data.");
				}
				
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed To Laststep"));
				throw new SQLException("Login failed: " + message + " (Error code: " + errorcode + ")");
			}

		} catch (DataAccessException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To DataAccessException"));
			log.info("error =====  DataAccessException ======" + e.getMessage());
			// Handle database-specific exceptions
		} catch (SQLException e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To SQLException"));
			log.info("error ===  SQLException ========" + e.getMessage());
			// Handle SQL-specific exceptions
		} catch (Exception e) {
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Failed To Exception"));
			log.info("error =====  Exception  ======" + e.getMessage());
			// Handle other exceptions
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<CareerDetails> lastStep(CareerDetails careers) {

		ServiceResponseWrapperModel<CareerDetails> response = new ServiceResponseWrapperModel<>();
		CareerDetails career = new CareerDetails();
		try {

			String sql = "SELECT * FROM HFJ_CANDIDATE_CV_DETAILS WHERE CANDIDATE_ID=(SELECT CANDIDATE_ID FROM HFJ_CANDIDATE_USER_MASTER  WHERE CANDIDATE_ID=?)";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, careers.getCandidateId());
			int value = rows.size();
			if (value == 0) {
				career.setFlag(0);
			} else {
				career.setFlag(1);
			}
			List<Skills> dropDownList = new ArrayList<>();

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject obj = new JSONObject();
			obj.put("username", careers.getCandidateId());
			String xml = obj.toString();
			in.addValue("signupXml", xml);
			in.addValue("Type", "getCandiateSkills");
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
			List<Map<String, Object>> resultSet2 = (List<Map<String, Object>>) res.get("#result-set-2");
			String errorCode = res.get("errorcode").toString();
			String message = res.get("message").toString();

			if ("0000".equals(errorCode)) {
				if (resultSet.size() > 0) {
					for (Map<String, Object> map : resultSet) {
						Skills skills = new Skills();
						skills.setId(map.get("candidate_id") != null ? map.get("candidate_id").toString() : null);
						skills.setYears(map.get("exp_in_years") != null ? map.get("exp_in_years").toString() : null);
						skills.setMonths(map.get("exp_in_months") != null ? map.get("exp_in_months").toString() : null);
						skills.setTechId(map.get("tech_id") != null ? map.get("tech_id").toString() : null);
						skills.setTechName(map.get("tech_name") != null ? map.get("tech_name").toString() : null);
						dropDownList.add(skills);
					}
					career.setCandiateSkills(dropDownList);
					response.setErrors(new APIErrorModel("0000", "FECTCHED Sucessfully"));
				}
				if (resultSet2.size() > 0) {
					for (Map<String, Object> map : resultSet2) {
						career.setDesignation(
								map.get("designation") != null ? map.get("designation").toString() : null);
					}
					career.setCandiateSkills(dropDownList);
					response.setErrors(new APIErrorModel("0000", "FECTCHED Sucessfully"));
				}
				response.setErrors(new APIErrorModel("0000", "FECTCHED Sucessfully"));
			} else {
				response.setErrors(new APIErrorModel("1111", "Failed in FETCHING"));
			}
			response.setData(career);
		} catch (Exception e) {
			response.setErrors(new APIErrorModel("9999", "Unexpected error occurred"));
			log.error("Unexpected error occurred", e);
		}
		// TODO Auto-generated method stub
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SignUp> getEmploymentDetails(String candidateId) {
		SignUp signup = new SignUp();
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		String DOB=null;
		try {
			String sql = "SELECT dob FROM hfj_candidate_personal_details where candidate_id=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,candidateId);
			for (Map<String, Object> map : rows) {
				DOB= map.get("dob") != null ? map.get("dob").toString() : null;
			}
			signup.setDateofBirth(DOB);
			response.setData(signup);
			response.setErrors(new APIErrorModel("0000", "FECTCHED Sucessfully"));
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured"+e.getMessage());
			response.setErrors(new APIErrorModel("9999", "Unexpected error occurred"));
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> fetchCompanyDetails() {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<DropDown> fetchData = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag","FAC");
			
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
			resp.setFetchCompany(fetchData);
			response.setErrors(new APIErrorModel("0000", "FECTCHED Sucessfully"));
			response.setData(resp);
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured"+e.getMessage());
			response.setErrors(new APIErrorModel("9999", "Unexpected error occurred"));
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> addNewCompany(SignUp signup) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {
			
			String sql = "select * from  hfj_master_company where companyName like ?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,signup.getNewCompany());
			if(rows.size() == 0)
			{
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_INUP");
				MapSqlParameterSource in = new MapSqlParameterSource();
				JSONObject obj = new JSONObject();
				obj.put("companyName", signup.getNewCompany());
				obj.put("candidateId", signup.getCandidateId());
				String xml = obj.toString();
				in.addValue("signupXml", xml);
				in.addValue("AttachmentData", "");
				in.addValue("Type", "insertCompany");
				Map<String, Object> res = simpleJdbcCall.execute(in);
				String errorcode = res.get("errorcode").toString();
				String message = res.get("message").toString();
				if (errorcode.equals("0000")) {
					log.info("inserted Sucessfully");
					response.setErrors(new APIErrorModel("0000", "inserted sucessfully"));

				} else {
					log.info("Exception in inserting the records in procedure ========" + "errorInfo ====="
							+ message + "errorCode ========" + errorcode);
					response.setErrors(new APIErrorModel("1111", "Please Try Again"));
					throw new CustomException("Please Try again later!!");
				}
				response.setErrors(new APIErrorModel("0000", "Created Sucessfully"));
				
			}else
			{
				response.setErrors(new APIErrorModel("0000", "Already Existed"));
			}
			
			
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured addNewCompany "+e.getMessage());
			response.setErrors(new APIErrorModel("9999", "Unexpected error occurred"));
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SignUp> resendotpcandidate(SignUp signup) {
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		Random rand = new Random();
		long randomNo = rand.nextInt(9000);
		try {
			
			if(signup.getType().equals("candidate"))
			{
				StringBuilder otp = new StringBuilder();

				for (int i = 0; i < 4; i++) {
				    int digit = rand.nextInt(10); // Generates a digit from 0 to 9
				    otp.append(digit);
				}

				String sql_1 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_1);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				body = body.replaceAll("<candidate_otp>", String.valueOf(otp.toString()));
				String status = mail.mailSendHtml(signup.getEmailInput(),subject ,body);
				
				if (status.equals("0000")) {	
					log.info("mail is sent to user");
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate)
							.withProcedureName("HFG_SIGNUP_INUP");
					MapSqlParameterSource in = new MapSqlParameterSource();
					JSONObject json = new JSONObject();
					json.put("email", signup.getEmailInput());
					json.put("randomNumber", randomNo);
					String xml = json.toString();
					in.addValue("signupXml", xml);
					in.addValue("AttachmentData", "");
					in.addValue("Type", "candidateforgetpass");
					log.info("::::LLLL"+in);
					Map<String, Object> res = simpleJdbcCall.execute(in);
					String errorcode = res.get("errorcode").toString();
					String message = res.get("message").toString();
					if (errorcode.equals("0000")) {
						log.info("inserted Sucessfully");
						response.setErrors(new APIErrorModel("0000", "Otp sent your email"));
						log.info("Insert Sucessfully ");
					} else {
						log.info("Exception in inserting the records in procedure ========" + "errorInfo ====="
								+ message + "errorCode ========" + errorcode);
						response.setErrors(new APIErrorModel("1111", "Please Try Again"));
						throw new CustomException("Please Try again later!!");
					}
				} else {
					log.info("mail is not sent to user or mail Exception");
					response.setErrors(new APIErrorModel("1100", "please Try Again!!"));
				}
				
			}else
			{
				String sql_1 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_1);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				body = body.replaceAll("<candidate_otp>", String.valueOf(randomNo));
				String status = mail.mailSendHtml(signup.getEmailInput(),subject ,body);
				
				if (status.equals("0000")) {	
					log.info("mail is sent to user");
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate)
							.withProcedureName("HFG_SIGNUP_INUP");
					MapSqlParameterSource in = new MapSqlParameterSource();
					JSONObject json = new JSONObject();
					json.put("email", signup.getEmailInput());
					json.put("randomNumber", randomNo);
					String xml = json.toString();
					in.addValue("signupXml", xml);
					in.addValue("AttachmentData", "");
					in.addValue("Type", "insertOtpSignUp");
					log.info("::::LLLL"+in);
					Map<String, Object> res = simpleJdbcCall.execute(in);
					String errorcode = res.get("errorcode").toString();
					String message = res.get("message").toString();
					if (errorcode.equals("0000")) {
						log.info("inserted Sucessfully");
						response.setErrors(new APIErrorModel("0000", "Otp sent your email"));
						log.info("Insert Sucessfully ");
					} else {
						log.info("Exception in inserting the records in procedure ========" + "errorInfo ====="
								+ message + "errorCode ========" + errorcode);
						response.setErrors(new APIErrorModel("1111", "Please Try Again"));
						throw new CustomException("Please Try again later!!");
					}
				} else {
					log.info("mail is not sent to user or mail Exception");
					response.setErrors(new APIErrorModel("1100", "please Try Again!!"));
				}
			}
		
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in mail checking ====="+e);
			// TODO: handle exception
		}
		return response;
	}
	
	

}
