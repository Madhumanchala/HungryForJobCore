package com.comunus.hungryForJobCore.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.comunus.hungryForJobCore.entity.CandidateUserMaster;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.ForgotPasswordResponse;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.security.model.LoginRequest;
import com.comunus.hungryForJobCore.util.EmailUtil;
import com.comunus.hungryForJobCore.util.EncryptUtil;

/*import com.comunus.hungryForJobsCore.entity.CandidateUserMaster;
import com.comunus.hungryForJobsCore.model.ForgotPasswordResponse;
import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.security.model.LoginRequest;
import com.comunus.hungryForJobsCore.util.EmailUtil;
import com.comunus.hungryForJobsCore.util.EncryptUtil;*/

import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
@Transactional
public class LoginServiceImpl  implements LoginService{
	
	@Autowired
	private JdbcTemplate jdbcTemplate;
	
	@Autowired
	private EmailUtil emailUtil;
	
	@Value("${mail.otp.expited.time.minutes}")
	private int otpExpirationTime;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private EncryptUtil encryptUtil;
	
	
	
	public ServiceResponseWrapperModel<ForgotPasswordResponse> verifyEmailOnForgotPassword(SignUp signUp) throws Exception {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response=new ServiceResponseWrapperModel<ForgotPasswordResponse>();
		ForgotPasswordResponse forgotPasswordResponse=new ForgotPasswordResponse();
		forgotPasswordResponse.setEmail(signUp.getEmailInput());
		//APIErrorModel errorModel=null;
		//Map<String,Boolean> result=new HashMap<>();
		try {
			if(signUp.getSessionForgetRole().equals("candidate"))
			{
				CandidateUserMaster candidateUserMaster = jdbcTemplate.queryForObject("select * from hfj_candidate_user_master where candidate_email=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), signUp.getEmailInput());
				log.info("@@candidateUserMaster :"+candidateUserMaster);
				if(candidateUserMaster==null) {
					forgotPasswordResponse.setEmailExist(false);
					response.setErrors(new APIErrorModel("1010", "email is not existed"));
				}else {
					forgotPasswordResponse.setEmailExist(true);
					forgotPasswordResponse.setOtpSent(false);
					//send otp email
					Random rand = new Random();
					int randomNo = rand.nextInt(10000);
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<candidate_otp>",String.valueOf(randomNo));
					
					String status =emailUtil.mailSendHtml(signUp.getEmailInput(),subject,body);
					if(status.equals("0000"))
					{
						//store otp in database and update all other otps to old one
						String updateQuery = "UPDATE HFJ_CAND_SYS_OTP_VERIFICATION SET USER_OTP=1 WHERE USER_ID=?";
						int updateResult = jdbcTemplate.update(updateQuery,candidateUserMaster.getCandidateId());
						if (updateResult >= 0) {
							String insertQuery = "INSERT INTO HFJ_CAND_SYS_OTP_VERIFICATION(SYS_OTP, USER_ID,USER_OTP,MAIL_SENT) VALUES (?, ?, ?, ?)";
							int insertResult = jdbcTemplate.update(insertQuery, randomNo,candidateUserMaster.getCandidateId(), 0, 1);
							if (insertResult > 0) {
							   log.info("inserted sucessfully");
							   forgotPasswordResponse.setOtpSent(true);
							} else {
								log.info("verifyEmail :Error while inserting records");
							}
						} else {
							log.info("verifyEmail :Error while Updating records");
						}
						response.setErrors(new APIErrorModel("0000", "otp is sent sucessfully"));
					}else {
						log.info("verifyEmail :Error while sending email");
						response.setErrors(new APIErrorModel("1100", "please try again "));
					}
					forgotPasswordResponse.setOtpSent(true);
				}
			}else if(signUp.getSessionForgetRole().equals("employer"))
			{
				boolean emailExists=false;
				Integer id=null;
				String sql = "SELECT id FROM hfj_company_user_master WHERE user_email = ?";
				List<Integer> ids = jdbcTemplate.queryForList(sql, Integer.class, signUp.getEmailInput());

				int count = ids.size();
				emailExists = count > 0;
				if(emailExists == false)
				{
					String sql1 = "SELECT userid FROM hfj_candidate_company_master WHERE companyEmailId = ?";
					ids = jdbcTemplate.queryForList(sql1, Integer.class, signUp.getEmailInput());
					int count1=ids.size();
					emailExists = count1 > 0;
					if(emailExists)
					{
						id=ids.get(0);
					}
				}
				Random rand = new Random();
				int randomNo = rand.nextInt(10000);
				String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				body = body.replaceAll("<candidate_otp>",String.valueOf(randomNo));
				
				String status =emailUtil.mailSendHtml(signUp.getEmailInput(),subject,body);
				if(status.equals("0000"))
				{
					if(emailExists)
					{
						id=ids.get(0);
						String updateQuery = "UPDATE HFJ_CAND_SYS_OTP_VERIFICATION SET USER_OTP=1 WHERE USER_ID=?";
						int updateResult = jdbcTemplate.update(updateQuery,id);
						if (updateResult >= 0) {
							String insertQuery = "INSERT INTO HFJ_CAND_SYS_OTP_VERIFICATION(SYS_OTP, USER_ID,USER_OTP,MAIL_SENT) VALUES (?, ?, ?, ?)";
							int insertResult = jdbcTemplate.update(insertQuery, randomNo,id, 0, 1);
							if (insertResult > 0) {
							   log.info("inserted sucessfully");
							   forgotPasswordResponse.setOtpSent(true);
							} else {
								log.info("verifyEmail :Error while inserting records");
							}
						} else {
							log.info("verifyEmail :Error while Updating records");
						}
						response.setErrors(new APIErrorModel("0000", "otp is sent sucessfully"));
					}else
					{
						response.setErrors(new APIErrorModel("1010", "email is not existed"));
					}
				}else {
					log.info("verifyEmail :Error while sending email");
					response.setErrors(new APIErrorModel("1100", "please try again "));
				}

			}else
			{
				response.setErrors(new APIErrorModel("0101", "please contact admin"));
			}
		}catch(EmptyResultDataAccessException e) {
			log.error(e.getMessage());
			forgotPasswordResponse.setOtpSent(false);
			response.setErrors(new APIErrorModel("1010", "email is not existed"));
		} 
		catch(Exception e) {
			log.info("Exception in verifyEmailOnForgotPassword"+e.getMessage());
			throw new Exception(e.getMessage());
		}
		//response.setErrors(errorModel);
		response.setData(forgotPasswordResponse);
		return response;
	}
	
	public ServiceResponseWrapperModel<ForgotPasswordResponse> verifyOTPOnForgotPassword(SignUp signUp) {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response=new ServiceResponseWrapperModel<ForgotPasswordResponse>();
		ForgotPasswordResponse forgotPasswordResponse=new ForgotPasswordResponse();
		forgotPasswordResponse.setEmail(signUp.getEmailInput());
		try {
			CandidateUserMaster candidateUserMaster = new CandidateUserMaster();
			if(signUp.getSessionForgetRole().equals("candidate"))
			{
				candidateUserMaster = jdbcTemplate.queryForObject("select * from hfj_candidate_user_master where candidate_email=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), signUp.getEmailInput());
			}
			else if(signUp.getSessionForgetRole().equals("employer"))
			{
				boolean emailExists=false;
				int id=0;
				String sql = "SELECT id FROM hfj_company_user_master WHERE user_email = ?";
				List<Integer> ids = jdbcTemplate.queryForList(sql, Integer.class, signUp.getEmailInput());
				int count=ids.size();
				emailExists = count > 0;
				if(emailExists)
				{
					id=ids.get(0);
					candidateUserMaster.setCandidateId(id);
				}else if(emailExists == false)
				{
					String sql1 = "SELECT userid FROM hfj_candidate_company_master WHERE companyEmailId = ?";
					List<Integer> ids1 = jdbcTemplate.queryForList(sql1, Integer.class, signUp.getEmailInput());
					int count1=ids1.size();
					emailExists = count1 > 0;
					if(emailExists)
					{
						id=ids.get(0);
						candidateUserMaster.setCandidateId(id);
					}
				}
					
			}
			String createdDate=null;
	        String fetchRecordOnIdAndOTP = "SELECT SYS_OTP,CREATED_DATE FROM HFJ_CAND_SYS_OTP_VERIFICATION WHERE USER_ID=? AND USER_OTP=0 AND SYS_OTP=?";
			List<Map<String, Object>> rows =jdbcTemplate.queryForList(fetchRecordOnIdAndOTP,candidateUserMaster.getCandidateId(),signUp.getOtpInput());
			if(rows!=null && rows.size()>0) {
				for (Map<String, Object> map : rows) {
					createdDate=map.get("CREATED_DATE")!=null?map.get("CREATED_DATE").toString():null;
				}
				// Parse the string date to LocalDateTime
		        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
		        LocalDateTime dateTime = LocalDateTime.parse(createdDate, formatter);
		        
				// Get the current date and time
		        LocalDateTime currentDateTime = LocalDateTime.now();

		        // Check if the date is today
		        if (dateTime.toLocalDate().isEqual(LocalDate.now())) {
		            // Calculate the difference in minutes
		            Duration duration = Duration.between(dateTime, currentDateTime);
		            long differenceInMinutes = duration.toMinutes();
		            // Check if the difference is less than 2 minutes
		            if (differenceInMinutes < otpExpirationTime) {
		            	LocalDateTime now = LocalDateTime.now();
		                log.info("The date is today and less than two minutes old.");
		                String updateForNonExpiredValidOTP = "UPDATE HFJ_CAND_SYS_OTP_VERIFICATION SET USER_OTP=1,updated_date=? WHERE USER_ID=? AND USER_OTP=0";
						int result2 = jdbcTemplate.update(updateForNonExpiredValidOTP,now,candidateUserMaster.getCandidateId());
						forgotPasswordResponse.setOtpVerified(true);
						forgotPasswordResponse.setOtpExpired(false);
						log.info("Valid and Non expired OTP for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
						response.setErrors(new APIErrorModel("0000", "otp is verified"));
			        } else {
		            	
		            	String updateForExpiredValidOTP = "UPDATE HFJ_CAND_SYS_OTP_VERIFICATION SET user_otp=1 WHERE USER_ID=?";
						jdbcTemplate.update(updateForExpiredValidOTP, candidateUserMaster.getCandidateId());
						log.info("OTP expired for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
						forgotPasswordResponse.setOtpExpired(true);
						forgotPasswordResponse.setOtpVerified(false);
						response.setErrors(new APIErrorModel("1010", "otp is expired"));
		            }
		        }else {
		        	log.info("OTP expired for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
					forgotPasswordResponse.setOtpVerified(false);
					forgotPasswordResponse.setOtpExpired(true);
					response.setErrors(new APIErrorModel("1010", "otp is expired"));
		        }
				
			}else {
				log.info("Record not present for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
				forgotPasswordResponse.setOtpVerified(false);
				response.setErrors(new APIErrorModel("1100", "service failure or otp is expired"));
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured verifyOTPOnForgotPassword"+e.getMessage());
			response.setErrors(new APIErrorModel("1111", "failure"));
			// TODO: handle exception
		}
		//response.setErrors(errorModel);
	    response.setData(forgotPasswordResponse);
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ForgotPasswordResponse> forgotPassChangePassword(LoginRequest loginRequest) throws Exception {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response=new ServiceResponseWrapperModel<ForgotPasswordResponse>();
		ForgotPasswordResponse forgotPasswordResponse=new ForgotPasswordResponse();
		try {
			if(loginRequest.getSessionForgetRole().equals("candidate"))
			{
				forgotPasswordResponse.setEmail(loginRequest.getUsername());
				if(loginRequest.getPassword()==null || loginRequest.getConfirmPassword()==null) {
					log.error("Null Fields :: loginRequest :"+loginRequest);
					response.setErrors( new APIErrorModel("1010", "password is null"));
					throw new Exception("Fields should not be null");
				}else if(!loginRequest.getPassword().equals(loginRequest.getConfirmPassword())) {
					log.error("password not matching :: loginRequest :"+loginRequest);
					response.setErrors( new APIErrorModel("1010", "password and confirm password is not matched"));
					forgotPasswordResponse.setPasswordUpdated(false);
					forgotPasswordResponse.setPasswordMatch(false);
				}else {
					forgotPasswordResponse.setPasswordMatch(true);
					String encodedPassword= passwordEncoder.encode(loginRequest.getPassword());
					log.info("encodedPassword :: "+encodedPassword);
					String encryptedPassword =encryptUtil.encrypt(encodedPassword);
					log.info("encryptedPassword :: "+encryptedPassword);
					String updateQuery = "UPDATE hfj_candidate_user_master SET password=? WHERE candidate_email=?";
					int updateResult = jdbcTemplate.update(updateQuery,encryptedPassword,loginRequest.getUsername());
					if(updateResult>0) {
						forgotPasswordResponse.setPasswordUpdated(true);
						response.setErrors( new APIErrorModel("0000", "password is updated successfully"));
					}else {
						forgotPasswordResponse.setPasswordUpdated(false);
						response.setErrors( new APIErrorModel("0000", "password is updated successfully"));
					}
				}
				
			}else if(loginRequest.getSessionForgetRole().equals("employer"))
			{
				forgotPasswordResponse.setEmail(loginRequest.getUsername());
				if(loginRequest.getPassword()==null || loginRequest.getConfirmPassword()==null) {
					log.error("Null Fields :: loginRequest :"+loginRequest);
					throw new Exception("Fields should not be null");
				}else if(!loginRequest.getPassword().equals(loginRequest.getConfirmPassword())) {
					log.error("password not matching :: loginRequest :"+loginRequest);
					forgotPasswordResponse.setPasswordUpdated(false);
					forgotPasswordResponse.setPasswordMatch(false);
				}else {
					String encodedPassword= passwordEncoder.encode(loginRequest.getPassword());
					String encryptedPassword =encryptUtil.encrypt(encodedPassword);
					loginRequest.setPassword(encryptedPassword);
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
					SqlParameterSource in = new MapSqlParameterSource().addValue("signupXml", new JSONObject(loginRequest)).addValue("Type", "forgetchangepassword")
							.addValue("AttachmentData", "");

					Map<String, Object> out = simpleJdbcCall.withProcedureName("HFG_SIGNUP_INUP").execute(in);
					log.info(out);
					log.info(out.get("errorcode"));
					log.info(out.get("message"));

					if (out.get("errorcode").equals("0000")) {
										
						response.setErrors(new APIErrorModel("0000", "Updated Sucessfully"));
						forgotPasswordResponse.setPasswordUpdated(true);
					} else {
						forgotPasswordResponse.setPasswordUpdated(false);
						log.info(out.get("sp_status"));
						log.info(out.get("message"));
						response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
						throw new CustomException("Please Try again later!!");
					}
				}
				
			}else
			{
				log.info("Exception session is not set in got error ");
			}
			
			response.setData(forgotPasswordResponse);
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occurred"+e.getMessage());
			// TODO: handle exception
		}
		
		return response;
	}

}
