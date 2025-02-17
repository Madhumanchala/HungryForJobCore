package com.comunus.hungryForJobCore.service;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.comunus.hungryForJobCore.entity.CandidateUserMaster;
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
	
	
	
	public ServiceResponseWrapperModel<ForgotPasswordResponse> verifyEmailOnForgotPassword(String email) throws Exception {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response=new ServiceResponseWrapperModel<ForgotPasswordResponse>();
		ForgotPasswordResponse forgotPasswordResponse=new ForgotPasswordResponse();
		forgotPasswordResponse.setEmail(email);
		//APIErrorModel errorModel=null;
		//Map<String,Boolean> result=new HashMap<>();
		try {
			CandidateUserMaster candidateUserMaster = jdbcTemplate.queryForObject("select * from hfj_candidate_user_master where candidate_email=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), email);
			log.info("@@candidateUserMaster :"+candidateUserMaster);
			if(candidateUserMaster==null) {
				forgotPasswordResponse.setEmailExist(false);
			}else {
				forgotPasswordResponse.setEmailExist(true);
				forgotPasswordResponse.setOtpSent(false);
				//send otp email
				Random rand = new Random();
				int randomNo = rand.nextInt(10000);
				String status =emailUtil.mailSend(email,"OTP", "Your otp is "+randomNo);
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
					
				}else {
					log.info("verifyEmail :Error while sending email");
				}
				forgotPasswordResponse.setOtpSent(true);
			}
		}catch(EmptyResultDataAccessException e) {
			log.error(e.getMessage());
			forgotPasswordResponse.setOtpSent(false);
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
			
			CandidateUserMaster candidateUserMaster = jdbcTemplate.queryForObject("select * from hfj_candidate_user_master where candidate_email=?",new BeanPropertyRowMapper<CandidateUserMaster>(CandidateUserMaster.class), signUp.getEmailInput());
			log.info("@@candidateUserMaster :"+candidateUserMaster);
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
			        } else {
		            	
		            	String updateForExpiredValidOTP = "UPDATE HFJ_CAND_SYS_OTP_VERIFICATION SET user_otp=1 WHERE USER_ID=?";
						jdbcTemplate.update(updateForExpiredValidOTP, signUp.getEmailInput());
						log.info("OTP expired for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
						forgotPasswordResponse.setOtpExpired(true);
						forgotPasswordResponse.setOtpVerified(false);
		            }
		        }else {
		        	log.info("OTP expired for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
					forgotPasswordResponse.setOtpVerified(false);
					forgotPasswordResponse.setOtpExpired(true);
		        }
				
			}else {
				log.info("Record not present for id :"+signUp.getId() +" : OTP :"+signUp.getOtpInput());
				forgotPasswordResponse.setOtpVerified(false);
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured verifyOTPOnForgotPassword"+e.getMessage());
			// TODO: handle exception
		}
		//response.setErrors(errorModel);
	    response.setData(forgotPasswordResponse);
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ForgotPasswordResponse> forgotPassChangePassword(LoginRequest loginRequest) throws Exception {
		ServiceResponseWrapperModel<ForgotPasswordResponse> response=new ServiceResponseWrapperModel<ForgotPasswordResponse>();

		try {
			
			ForgotPasswordResponse forgotPasswordResponse=new ForgotPasswordResponse();
			forgotPasswordResponse.setEmail(loginRequest.getUsername());
			if(loginRequest.getPassword()==null || loginRequest.getConfirmPassword()==null) {
				log.error("Null Fields :: loginRequest :"+loginRequest);
				throw new Exception("Fields should not be null");
			}else if(!loginRequest.getPassword().equals(loginRequest.getConfirmPassword())) {
				log.error("password not matching :: loginRequest :"+loginRequest);
				forgotPasswordResponse.setPasswordUpdated(false);
				forgotPasswordResponse.setPasswordMatch(false);
			}else {
				forgotPasswordResponse.setPasswordMatch(true);
				String encodedPassword= passwordEncoder.encode(loginRequest.getPassword());
				log.info("encodedPassword :: "+encodedPassword);
				String encryptedPassword =encryptUtil.encrypt(encodedPassword);
				log.info("encryptedPassword :: "+encryptedPassword);
				String updateQuery = "UPDATE HFJ_CANDIDATE_USER_MASTER SET password=? WHERE candidate_email=?";
				int updateResult = jdbcTemplate.update(updateQuery,encryptedPassword,loginRequest.getUsername());
				if(updateResult>0) {
					forgotPasswordResponse.setPasswordUpdated(true);
				}else {
					forgotPasswordResponse.setPasswordUpdated(false);
				}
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
