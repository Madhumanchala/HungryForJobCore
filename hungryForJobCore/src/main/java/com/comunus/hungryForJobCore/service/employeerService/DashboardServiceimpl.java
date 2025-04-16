package com.comunus.hungryForJobCore.service.employeerService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import javax.servlet.http.HttpSession;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.DropDown;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.util.EmailUtil;
import com.comunus.hungryForJobCore.util.EncryptUtil;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class DashboardServiceimpl implements DashboardService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private EncryptUtil encryptUtil;

	@Autowired
	private EmailUtil emailUtil;
	
	@Autowired
	private HttpSession session;
	
	@Value("${employeruser.password}")
	private String hungryforjobpassword;

	@Override
	public ServiceResponseWrapperModel<companyProfiledetails> companyprofile(
			companyProfiledetails companyProfileDetails) {
		ServiceResponseWrapperModel<companyProfiledetails> profiledetails = new ServiceResponseWrapperModel<>();
		List<DropDown> industryDetails = new ArrayList<>();
		companyProfiledetails companyprofile = new companyProfiledetails();
		List<Map<String, Object>> queryForList = new ArrayList<>();
		try {
			String role=session.getAttribute("querytype").toString();
			if(role.equals("employeradmin"))
			{
				String query = "select companymaster.company_id,companymaster.fullName,companymaster.mobileNo,companymaster.companyName,companymaster.companyEmailId,companymaster.city,companymaster.state,\r\n"
						+ "companymaster.pincode,companymaster.industry,companymaster.companyaddress,jobplan.gst_no,jobplan.clicks from  hfj_candidate_company_master companymaster\r\n"
						+ "left outer join hfj_job_plan jobplan on jobplan.companyId=companymaster.company_id where companymaster.userid=(select company_id from hfj_company_user_master where id=?) order by jobplan.id desc limit 1";
				queryForList = jdbcTemplate.queryForList(query,
						companyProfileDetails.getUserId());
			}else
			{
				String query = "select companymaster.company_id,companymaster.fullName,companymaster.mobileNo,companymaster.companyName,companymaster.companyEmailId,companymaster.city,companymaster.state,\r\n"
						+ "companymaster.pincode,companymaster.industry,companymaster.companyaddress,jobplan.gst_no,jobplan.clicks from  hfj_candidate_company_master companymaster\r\n"
						+ "left outer join hfj_job_plan jobplan on jobplan.companyId=companymaster.company_id where companymaster.userid=? order by jobplan.id desc limit 1";
				queryForList = jdbcTemplate.queryForList(query,
						companyProfileDetails.getUserId());
			}
			
			for (Map<String, Object> map : queryForList) {
//				companyProfiledetails companydetails = new companyProfiledetails();
				companyprofile
						.setCompanyId(Optional.ofNullable(map.get("company_id")).map(Object::toString).orElse(null));
				companyprofile.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(null));
				companyprofile
						.setCompanyName(Optional.ofNullable(map.get("companyName")).map(Object::toString).orElse(null));
				companyprofile
						.setEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(null));
				companyprofile
						.setMobileNumber(Optional.ofNullable(map.get("mobileNo")).map(Object::toString).orElse(null));
				companyprofile
						.setIndustryType(Optional.ofNullable(map.get("industry")).map(Object::toString).orElse(null));
//				companyprofiledetails.setRole(query);
//				companyprofiledetails.setReportingManager(query);
//				companyprofiledetails.setPanNumber(Optional.ofNullable(map.get("mobileNo").toString()).orElse(null));
				companyprofile
						.setAddress(Optional.ofNullable(map.get("companyaddress")).map(Object::toString).orElse(null));
				companyprofile.setCity(Optional.ofNullable(map.get("city")).map(Object::toString).orElse(null));
				companyprofile.setState(Optional.ofNullable(map.get("state")).map(Object::toString).orElse(null));
				companyprofile.setPincode(Optional.ofNullable(map.get("pincode")).map(Object::toString).orElse(null));
				companyprofile.setGstnumber(
						Optional.ofNullable(map.get("gst_no")).map(Object::toString).orElse("Not Registered"));
				companyprofile.setCredits(Optional.ofNullable(map.get("clicks")).map(Object::toString).orElse("NA"));
//				profiledetails.setData(companydetails);
			}

			String sql = "Select ID,INDUSTRY_NAME from hfj_industry_master";
			List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql);
			for (Map<String, Object> map : sqlquery) {
				DropDown dropdown = new DropDown();
				dropdown.setId(Optional.ofNullable(map.get("ID")).map(id -> Integer.parseInt(id.toString())).orElse(0));
				dropdown.setName(Optional.ofNullable(map.get("INDUSTRY_NAME")).map(Object::toString).orElse(""));
				industryDetails.add(dropdown);
			}
			companyprofile.setIndustryMaster(industryDetails);
			profiledetails.setData(companyprofile);
			profiledetails.setErrors(new APIErrorModel("0000", "fetched sucessfully"));
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in companyprofile " + e.getMessage());
			profiledetails.setErrors(new APIErrorModel("1111", "fetched sucessfully"));
			// TODO: handle exception
		}

		return profiledetails;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> companydashboard(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {
			log.info("Type of " + dashboard.getType());
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
					.addValue("flag", dashboard.getType());

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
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
			log.info("Exception is ocuured === " + e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> createusers(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		String status="1111";
		String countadmin="1111";
		try {
			if (dashboard.getType().equals("createusers")) {
				String password = hungryforjobpassword;
				Integer count = jdbcTemplate.queryForObject(
						"SELECT COUNT(*) FROM hfj_company_user_master WHERE user_email = ?", Integer.class,
						dashboard.getEmailId());

				if (count != null && count > 0) {
					response.setErrors(new APIErrorModel("1010", "Already Email is Existed"));
					return response;
				}
				
//				  countadmin = jdbcTemplate.queryForObject(
//						"SELECT Password FROM hfj_candidate_company_master WHERE companyEmailId = ? ", String.class,
//						dashboard.getEmailId());
				  List<String> passwordadmin = jdbcTemplate.queryForList(
						    "SELECT Password FROM hfj_candidate_company_master WHERE companyEmailId = ?", 
						    String.class, 
						    dashboard.getEmailId()
						);
				countadmin = passwordadmin.isEmpty() ? "1111" : passwordadmin.get(0);
				if(!countadmin.equals("1111"))
				{
					dashboard.setPassword(countadmin);
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
					SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
							.addValue("flag", "createusers");

					Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
					log.info(out);
					log.info(out.get("sp_status"));
					log.info(out.get("message"));

					if ((Integer) out.get("sp_status") == 0) {
						response.setErrors(new APIErrorModel("0000", "created a user sucessfully"));
					} else {
						log.info(out.get("sp_status"));
						log.info(out.get("message"));
						response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
						throw new CustomException("Please Try again later!!");
					}
					return response;
				}else
				{
					String sql = "Select VALUE from hfj_master_email where KEY_NAME='user.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql);
					String subject = sqlquery.get(0).get("VALUE").toString();
					subject = subject.replaceAll("<name>", "HungryForJob Login Details");
					
					String employername = dashboard.getUserName();
					String formattedname = Arrays.stream(employername.trim().split(" ")).filter(word -> !word.isEmpty()).map(word -> Character.toUpperCase(word.charAt(0))+ word.substring(1)).collect(Collectors.joining(" "));


					String sql1 = "Select VALUE from hfj_master_email where KEY_NAME='user.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql1);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_password>", password).replaceAll("<employer_useremail>", dashboard.getEmailId())
							.replaceAll("<employer_userName>", formattedname);

					status = emailUtil.mailSendHtml(dashboard.getEmailId(), subject, body);
				}
				
				if (status.equals("0000")) {
					String passwordencode = passwordEncoder.encode(password);
					String encrypt = encryptUtil.encrypt(passwordencode);
					dashboard.setPassword(encrypt);
					SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
					SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
							.addValue("flag", "createusers");

					Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
					log.info(out);
					log.info(out.get("sp_status"));
					log.info(out.get("message"));

					if ((Integer) out.get("sp_status") == 0) {
						response.setErrors(new APIErrorModel("0000", "created a user sucessfully"));
					} else {
						log.info(out.get("sp_status"));
						log.info(out.get("message"));
						response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
						throw new CustomException("Please Try again later!!");
					}
				} else {
					response.setErrors(new APIErrorModel("1010", "Please Enter Valid Email Address "));
				}
			} else if (dashboard.getType().equals("updateusers")) {
				Integer count = jdbcTemplate.queryForObject(
						"SELECT COUNT(*) FROM hfj_company_user_master WHERE user_email = ?", Integer.class,
						dashboard.getEmailId());

				if (count != null && count > 0) {
					response.setErrors(new APIErrorModel("1010", "Already Email is Existed"));
					return response;
				}
				
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
						.addValue("flag", "updateusers");

				Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
				log.info(out);
				log.info(out.get("sp_status"));
				log.info(out.get("message"));

				if ((Integer) out.get("sp_status") == 0) {
					response.setErrors(new APIErrorModel("0000", "created a user sucessfully"));
				} else {
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}

			} else if (dashboard.getType().equals("deleteusers")) {
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
						.addValue("flag", "deleteusers");

				Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
				log.info(out);
				log.info(out.get("sp_status"));
				log.info(out.get("message"));

				if ((Integer) out.get("sp_status") == 0) {
					response.setErrors(new APIErrorModel("0000", "created a user sucessfully"));
				} else {
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
			} else {
				log.info("service is not called ====== ");
			}

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
			log.info("Exception is occured ===== " + e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> manageusers(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<Dashboard> details = new ArrayList<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
					.addValue("flag", "fetchusers");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					Dashboard dash = new Dashboard();
					dash.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					;
					dash.setUserName(Optional.ofNullable(map.get("user_name")).map(Object::toString).orElse(""));
					dash.setEmailId(Optional.ofNullable(map.get("user_email")).map(Object::toString).orElse(""));
					dash.setMobileNo(Optional.ofNullable(map.get("user_mobile")).map(Object::toString).orElse(""));
					dash.setRoleName(Optional.ofNullable(map.get("role_name")).map(Object::toString).orElse(""));
					details.add(dash);
				}

				List<Map<String, Object>> resultSet2 = (List<Map<String, Object>>) out.get("#result-set-2");
				List<Map<String, Object>> resultSet3 = (List<Map<String, Object>>) out.get("#result-set-3");
				for (Map<String, Object> map : resultSet2) {
					Dashboard dash = new Dashboard();
					dash.setUserName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(""));
					dash.setMobileNo(Optional.ofNullable(map.get("mobileNo")).map(Object::toString).orElse(""));
					dash.setEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(""));
					for (Map<String, Object> map1 : resultSet3) {
						dash.setUserAccess(
								Optional.ofNullable(map1.get("user_access")).map(Object::toString).orElse("0"));
					}
					resp.setUserdetails(dash);
				}

				response.setErrors(new APIErrorModel("0000", "created a user sucessfully"));

			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			resp.setManageUserDetails(details);
			response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured === " + e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> newpassword(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {
			String passwordencode = passwordEncoder.encode(dashboard.getPassword());
			String encrypt = encryptUtil.encrypt(passwordencode);
			dashboard.setPassword(encrypt);
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
					.addValue("flag", dashboard.getType());

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "changed password succesfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured ==== " + e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> mySubscription(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<Dashboard> plandetails = new ArrayList<>();
		try {

			if (dashboard.getType() == null) {
				dashboard.setType("subscriptiondetails");
			} else {
				if (dashboard.getType().equals("All")) {
					dashboard.setType("subscriptiondetails");
				}
			}

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
					.addValue("flag", dashboard.getType());

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					Dashboard dash = new Dashboard();
					dash.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					dash.setPlanId(Optional.ofNullable(map.get("plan_id")).map(Object::toString).orElse(""));
					dash.setDate(Optional.ofNullable(map.get("created_date")).map(Object::toString).orElse(""));
					if (!dash.getDate().equals("")) {
						String dateTimeString = dash.getDate();
						dateTimeString = dateTimeString.split("\\.")[0]; // Removes .0

						DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
						LocalDateTime dateTime = LocalDateTime.parse(dateTimeString, inputFormatter);

						// Format date to "DD-MM-YYYY"
						DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
						String formattedDate = dateTime.format(dateFormatter);

						// Format time to "hh:mm:ss a" (12-hour format with AM/PM)
						DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm:ss a");
						String formattedTime = dateTime.format(timeFormatter);

						dash.setDate(formattedDate);
						dash.setTime(formattedTime);
					}
					dash.setPlandetails(Optional.ofNullable(map.get("plandetails")).map(Object::toString).orElse(""));
					dash.setExpireOn(Optional.ofNullable(map.get("expire")).map(Object::toString).orElse(""));
					dash.setAmount(Optional.ofNullable(map.get("amount")).map(Object::toString).orElse(""));
					dash.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(""));
					if (!dash.getExpireOn().equals("")) {
						String dateStr = dash.getExpireOn();
						String[] Expire = dash.getExpireOn().split("-");
						dash.setExpireOn(Expire[2] + "-" + Expire[1] + "-" + Expire[0]);
						LocalDate givenDate = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
						LocalDate today = LocalDate.now();
						long daysBetween = ChronoUnit.DAYS.between(today, givenDate);
						if (dash.getStatus().equals("success")) {

							if (givenDate.isAfter(today)) {

								if (daysBetween <= 30) {
									dash.setAction("Renewal");
								} else {
									dash.setAction("Completed");
								}
							} else if (givenDate.isBefore(today)) {
								dash.setAction("Completed");
							} else {
								log.info("Anything is missing");
								dash.setAction("Completed");
							}
							if (daysBetween <= 30) {
								dash.setAction("Renewal");
							} else {
								dash.setAction("Completed");
							}
						} else {
							if (dash.getStatus().equals("pending")) {
								dash.setAction("");
							} else if (dash.getStatus().equals("failure")) {
								dash.setAction("Retry Payment");
							} else {
								dash.setAction("");
							}

						}
					}

					plandetails.add(dash);
				}
				resp.setPlandetails(plandetails);
				response.setErrors(new APIErrorModel("0000", "fetched sucessfully"));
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
			log.info("Exception is occured ==== " + e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> updategstnumber(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
					.addValue("flag", "updategstnumber");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "updated succesfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured === " + e.getMessage());
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> renewalPlan(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		Dashboard dash = new Dashboard();
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
					.addValue("flag", "fetchplandetails");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				List<Map<String, Object>> resultSet2 = (List<Map<String, Object>>) out.get("#result-set-2");
				for (Map<String, Object> map : resultSet) {
					
					dash.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(""));
					dash.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					dash.setMobileNo(Optional.ofNullable(map.get("mobileNo")).map(Object::toString).orElse(""));
					dash.setCompanyName(Optional.ofNullable(map.get("companyName")).map(Object::toString).orElse(""));
					dash.setEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(""));
					dash.setGstno(Optional.ofNullable(map.get("gst_no")).map(Object::toString).orElse(""));
					dash.setUtrNo(Optional.ofNullable(map.get("utr_no")).map(Object::toString).orElse(""));
					String[] utrdate = map.get("utr_date").toString().split("-");
					dash.setUtrDate(Optional.ofNullable(map.get("utr_date")).map(Object::toString).map(date->{
						String[] parts=date.split("-");
						return parts.length==3?parts[2] + "-" + parts[1] + "-" + parts[0] : date;
					})
							.orElse(""));
				}
				for (Map<String, Object> map : resultSet2) {
					dash.setPlanName(Optional.ofNullable(map.get("NAME")).map(Object::toString).orElse(""));
					dash.setPlanPrice(Optional.ofNullable(map.get("PRICE")).map(Object::toString).orElse(""));
					dash.setPlanUser(Optional.ofNullable(map.get("USER_ACCESS")).map(Object::toString).orElse(""));
					dash.setPlanJobPost(Optional.ofNullable(map.get("JOB_POSTINGS")).map(Object::toString).orElse(""));
					dash.setPlanSearch(Optional.ofNullable(map.get("SEARCHES")).map(Object::toString).orElse(""));
					dash.setPlanCV(Optional.ofNullable(map.get("CV_VIEWS")).map(Object::toString).orElse(""));
					dash.setPlanValidity(Optional.ofNullable(map.get("VALIDITY")).map(Object::toString).orElse(""));
				}
				resp.setUserdetails(dash);
				response.setData(resp);
				response.setErrors(new APIErrorModel("0000", "fetched succesfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured == "+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> updatePlanDetails(Dashboard dashboard) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		String status="1111";
		try {
			
			String sql = "Select VALUE from hfj_master_email where KEY_NAME='jobplanupdate.mail.subject'";
			List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql);
			String subject = sqlquery.get(0).get("VALUE").toString();
			String utrdate=Arrays.stream(dashboard.getUtrDate().split("-")).sorted((a,b) -> -1).collect(Collectors.joining("-"));
			String sql1 = "Select VALUE from hfj_master_email where KEY_NAME='jobplan.mail.body'";
			List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql1);
			String body = sqlquery1.get(0).get("VALUE").toString();
			body = body.replaceAll("<name>", Optional.ofNullable(dashboard.getUserName()).orElse("") ).replaceAll("<mobileno>", Optional.ofNullable(dashboard.getMobileNo()).orElse(""))
					.replaceAll("<companyname>",Optional.ofNullable(dashboard.getCompanyName()).orElse("")).replaceAll("<emailId>", Optional.ofNullable(dashboard.getEmailId()).orElse("") )
					.replaceAll("<gstno>", Optional.ofNullable(dashboard.getGstno()).orElse("") ).replaceAll("<utrno>", Optional.ofNullable(dashboard.getUtrNo()).orElse(""))
					.replaceAll("<utrdate>",Optional.ofNullable(dashboard.getUtrDate()).orElse("")).replaceAll("<planname>",Optional.ofNullable(dashboard.getPlanName()).orElse(""))
					.replaceAll("<planprice>",Optional.ofNullable(dashboard.getPlanPrice()).orElse(""));
			status=emailUtil.mailSend(dashboard.getEmailId(), subject, body);
			if("0000".equals(status))
			{
				dashboard.setUtrDate(utrdate);
				SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
				SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dashboard))
						.addValue("flag", "updateplandetails");

				Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_COMPANYDASHBOARD").execute(in);
				log.info(out);
				log.info(out.get("sp_status"));
				log.info(out.get("message"));

				if ((Integer) out.get("sp_status") == 0) {
					response.setErrors(new APIErrorModel("0000", "updated succesfully"));
				} else {
					log.info(out.get("sp_status"));
					log.info(out.get("message"));
					response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
					throw new CustomException("Please Try again later!!");
				}
			}else
			{
				response.setErrors(new APIErrorModel("1010", "Email error"));
			}
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("exception is occured === "+e.getMessage());
		}
		return response;
	}

}
