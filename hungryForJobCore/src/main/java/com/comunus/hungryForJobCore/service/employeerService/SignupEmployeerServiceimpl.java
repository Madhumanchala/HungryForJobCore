package com.comunus.hungryForJobCore.service.employeerService;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import javax.servlet.http.HttpSession;

import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.comunus.hungryForJobCore.employeer.Model.EmployerSignup;
import com.comunus.hungryForJobCore.employeer.Model.IndustryResponse;
import com.comunus.hungryForJobCore.employeer.Model.Menu;
import com.comunus.hungryForJobCore.employeer.Model.PricingDetails;
import com.comunus.hungryForJobCore.employeer.Model.Signin;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.util.EmailUtil;
import com.comunus.hungryForJobCore.util.EncryptUtil;

/*import com.comunus.hungryForJobsCore.employeer.Model.EmployerSignup;
import com.comunus.hungryForJobsCore.employeer.Model.IndustryResponse;
import com.comunus.hungryForJobsCore.employeer.Model.Menu;
import com.comunus.hungryForJobsCore.employeer.Model.PricingDetails;
import com.comunus.hungryForJobsCore.employeer.Model.Signin;
import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.APIErrorModel;
import com.comunus.hungryForJobsCore.model.ResponseModel;
import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.util.EmailUtil;
import com.comunus.hungryForJobsCore.util.EncryptUtil;*/

import lombok.extern.log4j.Log4j2;

@Transactional
@Log4j2
@Service
public class SignupEmployeerServiceimpl implements SignupEmployeerService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	EmailUtil mail;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private EncryptUtil encryptUtil;

//	@Autowired
//	HttpServletRequest request;
//
//	@Autowired
//	ApplicationContext context;

	@Override	
	public ServiceResponseWrapperModel<EmployerSignup> checkExistedEmail(EmployerSignup employerSignup) {		ServiceResponseWrapperModel<EmployerSignup> response = new ServiceResponseWrapperModel<>();
		Random rand = new Random();
		int randomNo = 100000 + rand.nextInt(900000);
		int value=1;
		try {
			log.info("Service method checkExistedEmail is called ============ ");
			String sql = "SELECT * FROM HFJ_CANDIDATE_COMPANY_MASTER WHERE COMPANYEMAILID=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, employerSignup.getCompanyEmailId());
			value = rows.size();
			if(value == 0)
			{
				String sql1 = "SELECT * FROM hfj_company_user_master WHERE user_email=?";
				List<Map<String, Object>> rows1 = jdbcTemplate.queryForList(sql1, employerSignup.getCompanyEmailId());
				value=rows1.size();
			}
			if (value == 0) {
				String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='otp.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				body = body.replaceAll("<candidate_otp>",String.valueOf(randomNo));
				String status = mail.mailSendHtml(employerSignup.getCompanyEmailId(),subject,body);
				if (status.equals("0000")) {
					log.info("mail is sent to user");

					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate)
							.withProcedureName("HFG_SIGNUP_INUP");
					MapSqlParameterSource in = new MapSqlParameterSource();
					JSONObject json = new JSONObject();
					json.put("email", employerSignup.getCompanyEmailId());
					json.put("randomNumber", randomNo);
					String jsonString = json.toString();
					in.addValue("signupXml", jsonString);
					in.addValue("AttachmentData", "");
					in.addValue("Type", "insertOtpSignUp");
					log.info("::::LLLL" + in);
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
			log.info("Exception is ocurred"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	public ServiceResponseWrapperModel<EmployerSignup> validateOtp(EmployerSignup employerSignup) {
		ServiceResponseWrapperModel<EmployerSignup> response = new ServiceResponseWrapperModel<>();
		EmployerSignup employee = new EmployerSignup();
		String validateDate = null;
		log.info("::INSIDE validateOtp" + employerSignup);
		try {
			String sql = "SELECT SYS_OTP,CREATED_DATE FROM HFJ_CANDIDATE_OTP_VERIFICATION WHERE USER_EMAIL=? AND USER_OTP=0 AND SYS_OTP=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, employerSignup.getCompanyEmailId(),
					employerSignup.getOtpInput());
			for (Map<String, Object> map : rows) {
				validateDate = map.get("CREATED_DATE") != null ? map.get("CREATED_DATE").toString() : null;
			}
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
						int result2 = jdbcTemplate.update(sql2, now, employerSignup.getCompanyEmailId());
						if (result2 > 0) {
							response.setErrors(new APIErrorModel("0000", "OTP is Verified"));
							log.info("updated the otp value and it is hari confirmed" + employerSignup);
							log.info("otp is verified ============ " + employerSignup);

							SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate)
									.withProcedureName("HFG_COMPANY_INUP");
							MapSqlParameterSource in = new MapSqlParameterSource();
							JSONObject json = new JSONObject();
							json.put("companyEmailId", employerSignup.getCompanyEmailId());
							json.put("companyName", employerSignup.getCompanyName());
							json.put("confirmPassword", employerSignup.getConfirmPassword());
							json.put("fullName", employerSignup.getFullName());
							json.put("hiringFor", employerSignup.getHiringFor());
							json.put("mobileNo", employerSignup.getMobileNo());
							String passwordEncode = passwordEncoder.encode(employerSignup.getPassword());
							String encryptPassword=encryptUtil.encrypt(passwordEncode);
							json.put("password", encryptPassword);

							String jsonString = json.toString();
							in.addValue("signupXml", jsonString);
							in.addValue("Type", "insertCompanyDetails");
							log.info("::::LLLL" + in);
							Map<String, Object> res = simpleJdbcCall.execute(in);
							String errorcode = res.get("errorcode").toString();
							String message = res.get("message").toString();
							log.info(" messag ==========" + message);
							if (errorcode.equals("0000")) {
								List<Map<String, Object>> d = (List<Map<String, Object>>) res.get("#result-set-1");
								log.info(d);
								log.info("Company basic Details inserted Sucessfully");
								response.setErrors(new APIErrorModel("0000", "Details inserted"));
								log.info("Company basic Details Insert Sucessfully ");

								String sql4 = "SELECT COMPANY_ID FROM HFJ_CANDIDATE_COMPANY_MASTER WHERE COMPANYEMAILID=? ";
								List<Map<String, Object>> rowsd = jdbcTemplate.queryForList(sql4,
										employerSignup.getCompanyEmailId());
								log.info(rowsd);
								if (!rowsd.isEmpty()) {
									Map<String, Object> row = rowsd.get(0); // Get the first row
									Object companyIdObj = row.get("COMPANY_ID"); // Extract the COMPANY_ID
									String companyId = companyIdObj != null ? companyIdObj.toString() : null; // Convert
																												// to
																												// String
																												// if
																												// necessary
									employee.setCompanyid(companyId);
								}

							} else {
								log.info("Exception in inserting the records in procedure ========" + "errorInfo ====="
										+ message + "errorCode ========" + errorcode);
								response.setErrors(new APIErrorModel("1111", "Please Try Again"));
								throw new CustomException("Please Try again later!!");
							}

						} else {
							log.info("Error in updated the otp value and it is confirmed");
							log.info("Error in Updating the value in database  ============ ");
						}
					} else {
						response.setErrors(new APIErrorModel("1010", "OTP is Expired"));
						log.info("OTP is Expired ============");
						String sql3 = "UPDATE HFJ_CANDIDATE_OTP_VERIFICATION SET user_otp=1 WHERE user_email=?";
						int result3 = jdbcTemplate.update(sql3, employerSignup.getCompanyEmailId());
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
			response.setData(employee);
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is ocurred"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<SignUp> saveCompanydata(EmployerSignup employerSignup) {
		ServiceResponseWrapperModel<SignUp> response = new ServiceResponseWrapperModel<>();
		log.info("::INSIDE saveCompanydata" + employerSignup);
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_COMPANY_INUP");
			MapSqlParameterSource in = new MapSqlParameterSource();
			JSONObject json = new JSONObject();
			json.put("industry", employerSignup.getIndustry());
			json.put("numberofemployees", employerSignup.getNumberofemployees());
			json.put("designation", employerSignup.getDesignation());
			json.put("country", employerSignup.getCountry());
			json.put("state", employerSignup.getState());
			json.put("city", employerSignup.getCity());
			json.put("pincode", employerSignup.getPincode());
			json.put("companyaddress", employerSignup.getCompanyaddress());
			json.put("company_id", employerSignup.getCompanyid());

			String jsonString = json.toString();
			in.addValue("signupXml", jsonString);
			// in.addValue("AttachmentData", "");
			in.addValue("Type", "updateCompanyDetails");
			log.info("::::LLLL" + in);
			Map<String, Object> res = simpleJdbcCall.execute(in);
			String errorcode = res.get("errorcode").toString();
			String message = res.get("message").toString();
			if (errorcode.equals("0000")) {
				log.info("Updated Succesfully ");
				response.setErrors(new APIErrorModel("0000", "Otp sent your email"));
				log.info("Insert Sucessfully ");

			} else {
				log.info("Exception in inserting the records in procedure " + "errorInfo =====" + message
						+ "errorCode ========" + errorcode);
				response.setErrors(new APIErrorModel("1111", "Please Try Again"));
				throw new CustomException("Please Try again later!!");
			}

			// } else {
			response.setErrors(new APIErrorModel("1010", "OTP is Expired"));
			log.info("OTP is Expired ============");

			// }

		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is ocurred"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	// public ServiceResponseWrapperModel<List<IndustryResponse>>
	// getAllDepartments() throws CustomException {
	@Override
	public ServiceResponseWrapperModel<List<IndustryResponse>> getAllIndustries() throws CustomException {
		ServiceResponseWrapperModel<List<IndustryResponse>> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);

//		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(
//				context.getBean(request.getHeader("domainName"), JdbcTemplate.class));
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag", "FA");

		Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_INDUSTRY_MASTER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<IndustryResponse> allIndustries = new ArrayList<>();

			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				IndustryResponse industryResponse = new IndustryResponse();
				industryResponse.setId((Integer) map.get("ID"));
				industryResponse.setIndustryName((String) map.get("INDUSTRY_NAME"));
				allIndustries.add(industryResponse);
			}
			response.setData(allIndustries);
			response.setErrors(new APIErrorModel("0000", ""));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	// public ServiceResponseWrapperModel<IndustryResponse>
	// SaveIndustry(IndustryResponse industryResponse)
	@Override
	public ServiceResponseWrapperModel<IndustryResponse> SaveIndustry(IndustryResponse industryResponse)
			throws CustomException {
		ServiceResponseWrapperModel<IndustryResponse> response = new ServiceResponseWrapperModel<>();

		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(industryResponse))
				.addValue("flag", "I");
		Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_INDUSTRY_MASTER").execute(in);
		log.info("Request in core " + industryResponse);
		if ((Integer) out.get("sp_status") == 0) {
			List<Map<String, Object>> d = (List<Map<String, Object>>) out.get("#result-set-1");
			response.setData(industryResponse);
			response.setErrors(new APIErrorModel("0000", "Industry Details Saved Successfully"));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<PricingDetails>> getAllPriceDetails() throws CustomException {
		ServiceResponseWrapperModel<List<PricingDetails>> response = new ServiceResponseWrapperModel<>();
		log.info("Inside getAllPriceDetails Method ");
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag", "FA");
		Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_PRICE_MASTER").execute(in);
		log.info(out);
		log.info(out.get("sp_status"));
		log.info(out.get("message"));

		if ((Integer) out.get("sp_status") == 0) {
			List<PricingDetails> allDetails = new ArrayList<>();
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
			for (Map<String, Object> map : resultSet) {
				PricingDetails pricingDetails = new PricingDetails();
				pricingDetails.setId((Integer) map.get("ID"));
				pricingDetails.setName((String) map.get("NAME"));
				pricingDetails.setPrice((String) map.get("PRICE"));
				pricingDetails.setUserAccess((String) map.get("USER_ACCESS"));
				pricingDetails.setJobPostings((String) map.get("JOB_POSTINGS"));
				pricingDetails.setSearches((String) map.get("SEARCHES"));
				pricingDetails.setCvViews((String) map.get("CV_VIEWS"));
				pricingDetails.setValidity((String) map.get("VALIDITY"));
				pricingDetails.setStatus((String) map.get("STATUS"));
				pricingDetails.setPriority(Integer.parseInt(map.get("PRIORITY").toString()));
				allDetails.add(pricingDetails);
			}
			allDetails.sort(Comparator.comparingInt(pd -> pd.getPriority() == 0? Integer.MAX_VALUE:pd.getPriority()));
			response.setData(allDetails);
			response.setErrors(new APIErrorModel("0000", "Data Fetched Successfully "));
		} else {
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			throw new CustomException("Please Try again later!!");
		}
		return response;
	}

	public ServiceResponseWrapperModel<Signin> checkLogin(String email, String password) {
		
		ServiceResponseWrapperModel<Signin> response = new ServiceResponseWrapperModel<>();
		log.info("Inside getAllPriceDetails Method ");
		
        String sql = "SELECT cm.company_id,cm.userid,cm.companyName,cm.mobileNo,cm.companyEmailId,cm.fullName,cm.status,jp.status AS planstatus,jp.clicks\n"
        		+ "FROM hfj_job_plan jp\n"
        		+ "RIGHT JOIN hfj_candidate_company_master cm \n"
        		+ "    ON jp.companyId = cm.company_id\n"
        		+ "    where cm.companyEmailId=?\n"
        		+ "    and cm.Password=?";
        try {
        	
        	List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, email,password);
            
        	if (rows.size() == 1) {
                // Assuming you want to populate the Signin object with the retrieved data
                Map<String, Object> row = rows.get(0);
                Signin signin = new Signin();
                signin.setCompanyId(String.valueOf(row.get("COMPANY_ID")));
                signin.setUserId(String.valueOf(row.get("userid")));
//                signin.setCompanyId((String)(row.get("COMPANY_ID")));
                signin.setEmail((String) row.get("COMPANYEMAILID"));
                signin.setCompany_name((String) row.get("COMPANYNAME"));
                signin.setMobile_no((String) row.get("MOBILENO"));
                signin.setName((String) row.get("FULLNAME"));
                signin.setStatus(Optional.ofNullable((String) row.get("STATUS")).orElse("0"));
                signin.setPlanStatus(Optional.ofNullable((String) row.get("PLANSTATUS")).orElse("0"));
                signin.setCredit(Optional.ofNullable((String) row.get("CLICKS")).orElse("0"));
                
                response.setData(signin);
    			response.setErrors(new APIErrorModel("0000", "Data Fetched Successfully "));
            }
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured checkLogin"+e.getMessage());
		}
        
        
        
        return response; // Login failed
    }

	public ServiceResponseWrapperModel<ResponseModel> getAllMenu() {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		try {
			List<Menu> menuDetails = new ArrayList<>();
			String sql = "SELECT id,menu_name,parentId,menu_url,companystatus,priority FROM hfj_master_menu WHERE status=1";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
			for (Map<String, Object> map : rows) {
				Menu menu = new Menu();
				menu.setId(map.get("id").toString());
				menu.setMenuName(map.get("menu_name").toString());
				menu.setParentId(map.get("parentId")!=null?map.get("parentId").toString():null);
				menu.setMenuUrl(map.get("menu_url")!=null?map.get("menu_url").toString():null);
				menu.setPriority(Optional.ofNullable(map.get("priority")).map(Object::toString).map(Integer::parseInt).orElse(0));
				menu.setCompanyStatus(Optional.ofNullable(map.get("companystatus")).map(Object::toString).map(Integer::parseInt).orElse(0));
				menuDetails.add(menu);
			}
			menuDetails.sort(Comparator.comparingInt(pd -> pd.getPriority() == 0? Integer.MAX_VALUE:pd.getPriority()));
			log.info("sequennce of prority == "+menuDetails);
			resp.setMenudetails(menuDetails);
			response.setData(resp);
			response.setErrors(new APIErrorModel("0000", "Data Fetched Successfully "));
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in occured fetching menus"+e);
			response.setErrors(new APIErrorModel("0000", "Data Fetched Successfully "));
			// TODO: handle exception
		}
		
		
		return response;
	}

	public ServiceResponseWrapperModel<ResponseModel> expireOtp(Signin employerSignin) {

		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		try {
			String sql = "UPDATE hfj_candidate_otp_verification set user_otp=1 where user_email=?";
			int rows = jdbcTemplate.update(sql,employerSignin.getEmail());
			if (rows > 0) {
			    response.setErrors(new APIErrorModel("0000", "OTP updated successfully"));
			} else {
			    response.setErrors(new APIErrorModel("1111", "No record found for the given email"));
			}
			response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in occured expireOtp"+e);
			response.setErrors(new APIErrorModel("0000", "Data Fetched Successfully "));
			// TODO: handle exception
		}
		
		
		return response;
	}
	
	public String checkplanStatus(String userid,String flag)
	{
		String planstatus="0";
		try {
			
			if(flag.equals("admin"))
			{
				String sql1="select id,companyId,plan_id,status,validity from hfj_job_plan where companyId=(select company_id from hfj_candidate_company_master where userid=? and status=1) and status=1 ORDER BY id DESC \r\n"
						+ "LIMIT 1 ";
				List<Map<String, Object>> rows1 = jdbcTemplate.queryForList(sql1,userid);
				if(!rows1.isEmpty())
				{
					planstatus = rows1.get(0).get("status") != null ? rows1.get(0).get("status").toString() : "0";
				}
				if(planstatus.equals("1"))
				{
					String date=Optional.ofNullable(rows1.get(0).get("validity")).map(Object:: toString).orElse("0");
					if(!date.equals("0"))
					{
						String dateStr = date;
						 LocalDate givenDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
						 LocalDate today = LocalDate.now();
						 if (givenDate.isAfter(today)) {
					            return "1";
					      } else if (givenDate.isBefore(today)) {
					            return "0";
					        } else {
					            log.info("Anything is missing");
					            return "0";
					        }
						
					}else
					{
						return "0";
					}
					
				}
				String sql = "select id,companyId,plan_id,status from hfj_job_plan where companyId=(select company_id from hfj_candidate_company_master where userid=? and status=1) order by id desc limit 1";
				List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,userid);
				for (Map<String, Object> map : rows) {
					planstatus=map.get("status")!=null?map.get("status").toString():"0";
				}
				
			}else if(flag.equals("employeradmin"))
			{
				String sql1="select id,companyId,plan_id,status,validity from hfj_job_plan where companyId=(select company_id from hfj_company_user_master where id=? and status=1) and status=1 ORDER BY id DESC \r\n"
						+ "LIMIT 1 ";
				List<Map<String, Object>> rows1 = jdbcTemplate.queryForList(sql1,userid);
				if(!rows1.isEmpty())
				{
					planstatus = rows1.get(0).get("status") != null ? rows1.get(0).get("status").toString() : "0";
				}
				if(planstatus.equals("1"))
				{
					String date=Optional.ofNullable(rows1.get(0).get("validity")).map(Object:: toString).orElse("0");
					if(!date.equals("0"))
					{
						String dateStr = date;
						 LocalDate givenDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
						 LocalDate today = LocalDate.now();
						 if (givenDate.isAfter(today)) {
					            return "1";
					      } else if (givenDate.isBefore(today)) {
					            return "0";
					        } else {
					            log.info("Anything is missing");
					            return "0";
					        }
						
					}else
					{
						return "0";
					}
					
				}
				String sql = "select id,companyId,plan_id,status from hfj_job_plan where companyId=(select company_id from hfj_company_user_master where id=? and status=1) order by id desc limit 1";
				List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,userid);
				for (Map<String, Object> map : rows) {
					planstatus=map.get("status")!=null?map.get("status").toString():"0";
				}
			}
			else if(flag.equals("user"))
			{
				String sql1="select id,companyId,plan_id,status,validity from hfj_job_plan where companyId=(select company_id from hfj_company_user_master where id=? and status=1) and status=1 ORDER BY id DESC \r\n"
						+ "LIMIT 1 ";
				List<Map<String, Object>> rows1 = jdbcTemplate.queryForList(sql1,userid);
				if(!rows1.isEmpty())
				{
					planstatus = rows1.get(0).get("status") != null ? rows1.get(0).get("status").toString() : "0";
				}
				if(planstatus.equals("1"))
				{
					String date=Optional.ofNullable(rows1.get(0).get("validity")).map(Object:: toString).orElse("0");
					if(!date.equals("0"))
					{
						String dateStr = date;
						 LocalDate givenDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
						 LocalDate today = LocalDate.now();
						 if (givenDate.isAfter(today)) {
					            return "1";
					      } else if (givenDate.isBefore(today)) {
					            return "0";
					        } else {
					            log.info("Anything is missing");
					            return "0";
					        }
						
					}else
					{
						return "0";
					}
					
				}
				
				String sql = "select id,companyId,plan_id,status from hfj_job_plan where companyId=(select company_id from hfj_company_user_master where id=? and status=1) order by id  desc limit 1;";
				List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,userid);
				for (Map<String, Object> map : rows) {
					planstatus=map.get("status")!=null?map.get("status").toString():"0";
				}
			}
			else
			{
				log.info("planstatus is not getted");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Excecption is checkplanStatus occured"+e.getMessage());
			// TODO: handle exception
		}
		return planstatus;
	}

	public ServiceResponseWrapperModel<Signin> getplanDetails(SignUp signup) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<Signin> response = new ServiceResponseWrapperModel<>();
		try {
				String sql = "select company_id,userid,companyName,fullName,mobileNo,plan.clicks,companymaster.companyEmailId from hfj_candidate_company_master companymaster\r\n"
						+ "left outer join hfj_job_plan plan on plan.companyId=companymaster.company_id where companymaster.userid=?";
			
//			String sql ="select company_id,userid,companyEmailId,companyName,mobileNo,fullName from hfj_candidate_company_master where userid=?";
				List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,
						signup.getUserId()); /* signup.getCompanyId(); */
			for (Map<String, Object> row : rows) {
				Signin signin = new Signin();
                signin.setCompanyId(String.valueOf(row.get("company_id")));
                signin.setUserId(String.valueOf(row.get("userid")));
                signin.setEmail((String) row.get("companyEmailId"));
                signin.setCompany_name((String) row.get("companyName"));
                signin.setMobile_no((String) row.get("mobileNo"));
                signin.setName((String) row.get("fullName"));
                signin.setCredit(Optional.ofNullable((String) row.get("clicks")).orElse("0"));
                response.setData(signin);
                response.setErrors(new APIErrorModel("0000", "Data Fetched Successfully "));
			}
			
			
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured"+e.getMessage());
            response.setErrors(new APIErrorModel("1111", "Exception ocuureed"));

			// TODO: handle exception
		}
		return response;
	}

	public String checkNewemployee(Long id) {
		// TODO Auto-generated method stub
		String newuserflag="0";
		try {
			String sql = "select modified_date from hfj_company_user_master where id=?";
			List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql,id);
			if(!rows.isEmpty())
			{
				String modifiedDate = Optional.ofNullable(rows.get(0).get("modified_date")).map(Object::toString).orElse(null);
				if(modifiedDate == null)
				{
					return newuserflag="1";
				}
			}
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured in checknewemployee === "+e.getMessage());
		}
		
		return newuserflag;
	}

}
