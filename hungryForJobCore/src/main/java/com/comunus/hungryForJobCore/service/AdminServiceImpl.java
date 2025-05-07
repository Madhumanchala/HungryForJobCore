package com.comunus.hungryForJobCore.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.AdminModel;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.util.EmailUtil;
import com.google.common.base.Objects;

//import com.comunus.hungryForJobsCore.model.APIErrorModel;
//import com.comunus.hungryForJobsCore.model.AdminModel;
//import com.comunus.hungryForJobsCore.model.CareerDetails;
//import com.comunus.hungryForJobsCore.model.ResponseModel;
//import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class AdminServiceImpl implements AdminService {

	@Autowired
	JdbcTemplate jdbcTemplate;

	@Autowired
	EmailUtil email;

	@Override
	public ServiceResponseWrapperModel<ResponseModel> updateplanpriority(Dashboard dash) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dash))
					.addValue("flag", dash.getType());

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_PRICE_MASTER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "Inserted Successfully"));
			} else {
				response.setErrors(new APIErrorModel("0000", "failed to insert "));
			}

			response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));

		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error fetching business users details", e);
		}
		return response;
	}

	public ServiceResponseWrapperModel<ResponseModel> UpdatePlanStatus(AdminModel companyplanDetails) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		AdminModel plandetails = new AdminModel();
		String status = "1111";
		try {

			String sql_3 = "select companymaster.companyEmailId,companymaster.fullName,companymaster.companyName,pricedetails.NAME,plandetails.utr_no,plandetails.start_date,plandetails.validity,\r\n"
					+ " plandetails.amount,plandetails.user_access as USER_ACCESS,plandetails.job_posting as JOB_POSTINGS,plandetails.SEARCHES as SEARCHES,plandetails.clicks as CV_VIEWS,plandetails.utr_date,companymaster.mobileNo,plandetails.plan_amount,plandetails.gst_no\r\n"
					+ " from hfj_job_plan plandetails\r\n"
					+ " left outer join hfj_employer_price_details pricedetails on plandetails.plan_id=pricedetails.ID\r\n"
					+ " left outer join hfj_candidate_company_master companymaster on companymaster.company_id=plandetails.companyId\r\n"
					+ " where plandetails.id=?";
			Map<String, Object> sqldetails = jdbcTemplate.queryForMap(sql_3, companyplanDetails.getId());
			plandetails.setCompanyName(
					Optional.ofNullable(sqldetails.get("companyName")).map(Object::toString).orElse(""));
			plandetails.setPlanName(Optional.ofNullable(sqldetails.get("NAME")).map(Object::toString).orElse(""));
			plandetails.setUtr_no(Optional.ofNullable(sqldetails.get("utr_no")).map(Object::toString).orElse(""));
			plandetails
					.setStartDate(Optional.ofNullable(sqldetails.get("start_date")).map(Object::toString).orElse(""));
			String validity = Stream.of(sqldetails.get("validity")).filter(v -> v != null).map(Object::toString)
					.map(s -> {
						String[] parts = s.split("-");
						Collections.reverse(Arrays.asList(parts));
						return String.join("-", parts);
					}).findFirst().orElse("");
			plandetails.setValidity(validity);
			plandetails.setAmount(Optional.ofNullable(sqldetails.get("amount")).map(Object::toString).orElse(""));
			plandetails
					.setUserAccess(Optional.ofNullable(sqldetails.get("USER_ACCESS")).map(Object::toString).orElse(""));
			plandetails.setPlanJobpost(
					Optional.ofNullable(sqldetails.get("JOB_POSTINGS")).map(Object::toString).orElse(""));
			plandetails.setPlanSearch(Optional.ofNullable(sqldetails.get("SEARCHES")).map(Object::toString).orElse(""));
			plandetails.setPlanCv(Optional.ofNullable(sqldetails.get("CV_VIEWS")).map(Object::toString).orElse(""));
			plandetails.setName(Optional.ofNullable(sqldetails.get("fullName")).map(Object::toString).orElse(""));
			plandetails.setCompanyEmailId(
					Optional.ofNullable(sqldetails.get("companyEmailId")).map(Object::toString).orElse(""));
			plandetails.setUtrDate(
					Optional.ofNullable(sqldetails.get("utr_date")).map(Object::toString).map(s ->{
						String[] parts = s.split("-");
						Collections.reverse(Arrays.asList(parts));
						return String.join("-", parts);
					}).orElse(""));
			plandetails.setMobileNo(Optional.ofNullable(sqldetails.get("mobileNo")).map(Object::toString).orElse(""));
			plandetails.setPlanAmount(Optional.ofNullable(sqldetails.get("plan_amount")).map(Object::toString).orElse(""));
			plandetails.setGst_no(Optional.ofNullable(sqldetails.get("gst_no")).map(Object::toString).orElse(""));

			if (Optional.ofNullable(companyplanDetails.getStatus()).filter(s -> !s.isEmpty()).isPresent()) {
				
				String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planfailed.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planfailed.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				LocalDate today = LocalDate.now();
				DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
				String formattedDate = today.format(formatter1);
				body = body.replaceAll("<employer_name>", plandetails.getName())
						.replaceAll("<employer_companyname>", plandetails.getCompanyName())
						.replaceAll("<employer_planname>", plandetails.getPlanName())
						.replaceAll("<employer_utrno>", plandetails.getUtr_no())
						.replaceAll("<employer_plantotalamount>", plandetails.getAmount())
						.replaceAll("<employer_utrdate>", plandetails.getUtrDate())
						.replaceAll("<employer_mobileno>", plandetails.getMobileNo())
						.replaceAll("<employer_emailId>", plandetails.getCompanyEmailId())
						.replaceAll("<employer_planamount>", plandetails.getPlanAmount())
						.replaceAll("<employer_gstno>", plandetails.getGst_no());
				
				
				String sql = "UPDATE hfj_job_plan SET status = ? WHERE id = ?";
				status = email.mailSendHtml(plandetails.getCompanyEmailId(), subject, body);
				if (status.equals("0000")) {
					int result = jdbcTemplate.update(sql, companyplanDetails.getStatus(), companyplanDetails.getId());
					if (result > 0) {
						log.info("Data Updated Successfully");
						response.setErrors(new APIErrorModel("0000", "Data Updated Successfully"));
					} else {
						log.info("Error While Updating");
						response.setErrors(new APIErrorModel("1111", "Something Went Wrong"));
					}
				} else {
					response.setErrors(new APIErrorModel("1111", "something mail got wrong"));
				}

			} else {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
				LocalDate startDate = LocalDate.parse(companyplanDetails.getStartDate(), formatter);

				LocalDate currentDate = LocalDate.now();
				if (startDate.equals(currentDate)) {

					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planactivation.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planactivation.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					LocalDate today = LocalDate.now();
					DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					String formattedDate = today.format(formatter1);
					body = body.replaceAll("<employer_name>", plandetails.getName())
							.replaceAll("<employer_activateddate>", plandetails.getStartDate())
							.replaceAll("<employer_companyname>", plandetails.getCompanyName())
							.replaceAll("<employer_planname>", plandetails.getPlanName())
							.replaceAll("<employer_utrno>", plandetails.getUtr_no())
							.replaceAll("<employer_planstart>", formattedDate)
							.replaceAll("<employer_planend>", plandetails.getValidity())
							.replaceAll("<employer_plantotalamount>", plandetails.getAmount())
							.replaceAll("<employer_user>", plandetails.getUserAccess())
							.replaceAll("<employer_posting>", plandetails.getPlanJobpost())
							.replaceAll("<employer_searches>", plandetails.getPlanSearch())
							.replaceAll("<employer_cvviews>", plandetails.getPlanCv());

					status = email.mailSendHtml(plandetails.getCompanyEmailId(), subject, body);

					if (status.equals("0000")) {
						String sql = "UPDATE hfj_job_plan SET start_date = ?,status=1 WHERE id = ?";

						int result = jdbcTemplate.update(sql, companyplanDetails.getStartDate(),
								companyplanDetails.getId());
						if (result > 0) {
							log.info("Data Updated Successfully");
							response.setErrors(new APIErrorModel("0000", "Data Updated Successfully"));
						} else {
							log.info("Error While Updating");
							response.setErrors(new APIErrorModel("1111", "Something Went Wrong"));
						}
					} else {
						response.setErrors(new APIErrorModel("1111", "something mail got wrong"));
					}

				} else {

					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planprocessing.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planprocessing.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					LocalDate today = LocalDate.now();
					DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					String formattedDate = today.format(formatter1);
					body = body.replaceAll("<employer_name>", plandetails.getName())
							.replaceAll("<employer_activateddate>", plandetails.getStartDate())
							.replaceAll("<employer_companyname>", plandetails.getCompanyName())
							.replaceAll("<employer_planname>", plandetails.getPlanName())
							.replaceAll("<employer_utrno>", plandetails.getUtr_no())
							.replaceAll("<employer_planstart>", plandetails.getStartDate())
							.replaceAll("<employer_planend>", plandetails.getValidity())
							.replaceAll("<employer_plantotalamount>", plandetails.getAmount())
							.replaceAll("<employer_user>", plandetails.getUserAccess())
							.replaceAll("<employer_posting>", plandetails.getPlanJobpost())
							.replaceAll("<employer_searches>", plandetails.getPlanSearch())
							.replaceAll("<employer_cvviews>", plandetails.getPlanCv());

					String sql = "UPDATE hfj_job_plan SET start_date = ?,status=4 WHERE id = ?";

					status = email.mailSendHtml(plandetails.getCompanyEmailId(), subject, body);

					if (status.equals("0000")) {
						int result = jdbcTemplate.update(sql, companyplanDetails.getStartDate(),
								companyplanDetails.getId());
						if (result > 0) {
							log.info("Data Updated Successfully");
							response.setErrors(new APIErrorModel("0000", "Data Updated Successfully"));
						} else {
							log.info("Error While Updating");
							response.setErrors(new APIErrorModel("1111", "Something Went Wrong"));
						}
					} else {
						response.setErrors(new APIErrorModel("1111", "something mail got wrong"));
					}
				}

			}

		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error while Updating the company plan status : ", e);
			response.setErrors(new APIErrorModel("1111", "Something Went Wrong"));
		}
		return response;
	}

	public ServiceResponseWrapperModel<ResponseModel> registerPlanDetails(Dashboard dash) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {

			dash.setPlanValidity(dash.getPlanDays() + " " + dash.getPlanNumber());
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dash))
					.addValue("flag", "insertpricedetails");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_PRICE_MASTER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "Inserted Successfully"));
			} else {
				response.setErrors(new APIErrorModel("0000", "failed to insert "));
			}

		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error fetching business users details", e);
		}
		return response;
	}

	public ServiceResponseWrapperModel<ResponseModel> adminpricingplandetails(AdminModel admin) {
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<Dashboard> plandetails = new ArrayList<>();
		try {

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag",
					"plandetails");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_PRICE_MASTER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {

					Dashboard pricedetails = new Dashboard();
					pricedetails.setPlanId(Optional.ofNullable(map.get("ID")).map(Object::toString).orElse(""));
					pricedetails.setPlanName(Optional.ofNullable(map.get("NAME")).map(Object::toString).orElse(""));
					pricedetails.setPlanPrice(Optional.ofNullable(map.get("PRICE")).map(Object::toString).orElse(""));
					pricedetails.setPlanUser(Optional.ofNullable(map.get("USER_ACCESS")).map(Object::toString)
							.map(value -> value.replace("User", "").trim()).orElse("0"));
					;
					pricedetails.setPlanJobPost(
							Optional.ofNullable(map.get("JOB_POSTINGS")).map(Object::toString).map(value -> {
								if (value.equals("X")) {
									return "0";
								} else {
									return value.replace("Postings", "").trim();
								}
							}).orElse(""));
					pricedetails
							.setPlanSearch(Optional.ofNullable(map.get("SEARCHES")).map(Object::toString).orElse(""));
					pricedetails.setPlanCV(Optional.ofNullable(map.get("CV_VIEWS")).map(Object::toString).orElse(""));
					pricedetails
							.setPlanDays(Optional.ofNullable(map.get("VALIDITY")).map(Object::toString).map(value -> {
								String parts[] = value.split(" ", 2);
								if (parts.length == 2) {
									pricedetails.setPlanNumber(parts[0]);
									return parts[1];
								} else {
									pricedetails.setPlanNumber("0");
									return value;
								}
							}).orElse(""));
					pricedetails
							.setPlanStatus(Optional.ofNullable(map.get("STATUS")).map(Object::toString).orElse("0"));
					pricedetails.setPlanPriority(
							Optional.ofNullable(map.get("PRIORITY")).map(Object::toString).orElse("0"));
					plandetails.add(pricedetails);

				}
				resp.setPlandetails(plandetails);
			}

			response.setData(resp);
			response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));
		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error fetching business users details", e);
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> getListOfCompanyDetails(AdminModel admin) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<AdminModel> listedcompanydetails = new ArrayList<>();
		List<Dashboard> plandetails = new ArrayList<>();
		String adminstatus = Optional.ofNullable(admin.getAdminstatus()).orElse("");
		String flagvalue = null;
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag",
					"countoflistedcompany");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_ADMIN_INUP").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
//				List<Map<String, Object>> resultSet_2 = (List<Map<String, Object>>) out.get("#result-set-2");
				for (Map<String, Object> map : resultSet) {
					AdminModel countOfCompany = new AdminModel();
					countOfCompany
							.setCountActive(Optional.ofNullable(map.get("active")).map(Object::toString).orElse("0"));
					countOfCompany.setCountRegister(
							Optional.ofNullable(map.get("registered")).map(Object::toString).orElse("0"));
					countOfCompany
							.setCountPending(Optional.ofNullable(map.get("pending")).map(Object::toString).orElse("0"));
					countOfCompany
							.setCountFailure(Optional.ofNullable(map.get("failure")).map(Object::toString).orElse("0"));
					countOfCompany
							.setCountExpired(Optional.ofNullable(map.get("expired")).map(Object::toString).orElse("0"));
					countOfCompany.setCountProcessing(
							Optional.ofNullable(map.get("processing")).map(Object::toString).orElse("0"));
					resp.setCountOfCompanyDetails(countOfCompany);
				}
			}
			if (adminstatus.equals("")) {
				flagvalue = "companyregisterdetails";
			} else if (adminstatus.equals("Registered")) {
				flagvalue = "companyregisterdetails";
			} else {
				flagvalue = "allcompanydetails";
			}

			SimpleJdbcCall simpleJdbcCall_1 = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in_1 = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag",
					flagvalue);

			Map<String, Object> out_1 = simpleJdbcCall_1.withProcedureName("HFJ_ADMIN_INUP").execute(in_1);
			log.info(out_1);
			log.info(out_1.get("sp_status"));
			log.info(out_1.get("message"));
			if ((Integer) out_1.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet_1 = (List<Map<String, Object>>) out_1.get("#result-set-1");
				for (Map<String, Object> map : resultSet_1) {
					AdminModel details = new AdminModel();
					details.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					details.setCompanyName(
							Optional.ofNullable(map.get("companyName")).map(Object::toString).orElse(""));
					details.setLogo(Optional.ofNullable(map.get("logo")).map(Object::toString).orElse(""));
					details.setMobileNo(Optional.ofNullable(map.get("mobileNo")).map(Object::toString).orElse(""));
					details.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(""));
					details.setIndustry(Optional.ofNullable(map.get("industry")).map(Object::toString).orElse(""));
					details.setPlanName(Optional.ofNullable(map.get("NAME")).map(Object::toString).orElse(""));
					details.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(""));
					details.setAmount(Optional.ofNullable(map.get("amount")).map(Object::toString).orElse(""));
					details.setUserAccess(Optional.ofNullable(map.get("USER_ACCESS")).map(Object::toString).orElse(""));
					details.setUtr_no(Optional.ofNullable(map.get("utr_no")).map(Object::toString).orElse(""));
					details.setUtrDate(Optional.ofNullable(map.get("utr_date")).map(Object::toString).map(value -> {
						String[] parts = value.split("-");
						return parts.length == 3 ? parts[2] + "-" + parts[1] + "-" + parts[0] : value;
					}).orElse(""));
					details.setValidity(Optional.ofNullable(map.get("VALIDITY")).map(Object::toString).map(value -> {
						String[] parts = value.split("-");
						return parts.length == 3 ? parts[2] + "-" + parts[1] + "-" + parts[0] : value;
					}).orElse(""));
					details.setGst_no(Optional.ofNullable(map.get("gst_no")).map(Object::toString).orElse(""));
					details.setCompanyEmailId(
							Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(""));
					details.setPlanStart(Optional.ofNullable(map.get("start_date")).map(Object::toString).orElse(""));
					details.setStatuscolor(Optional.ofNullable(adminstatus).map(status -> {
						if (status.equals("Active")) {
							return "success";
						} else if (status.equals("Pending")) {
							return "pending";
						} else if (status.equals("Failure")) {
							return "failure";
						} else if (status.equals("Expired")) {
							return "expired";
						} else if (status.equals("Processing")) {
							return "Processing";
						} else {
							return ""; // Must return something for other cases
						}
					}).orElse("") // Handles null values
					);
					listedcompanydetails.add(details);
				}
			}
			if ("Active".equals(admin.getAdminstatus())) {
				List<AdminModel> active = listedcompanydetails.stream()
						.filter(company -> company.getStatus().equals("1")).collect(Collectors.toList());
				resp.setRegisterCompanyDetails(active);

			} else if ("Pending".equals(admin.getAdminstatus())) {
				List<AdminModel> active = listedcompanydetails.stream()
						.filter(company -> company.getStatus().equals("0")).collect(Collectors.toList());
				resp.setRegisterCompanyDetails(active);
			} else if ("Failure".equals(admin.getAdminstatus())) {
				List<AdminModel> active = listedcompanydetails.stream()
						.filter(company -> company.getStatus().equals("2")).collect(Collectors.toList());
				resp.setRegisterCompanyDetails(active);
			} else if ("Expired".equals(admin.getAdminstatus())) {
				List<AdminModel> active = listedcompanydetails.stream()
						.filter(company -> company.getStatus().equals("3")).collect(Collectors.toList());
				resp.setRegisterCompanyDetails(active);
			} else if ("Processing".equals(admin.getAdminstatus())) {
				List<AdminModel> active = listedcompanydetails.stream()
						.filter(company -> company.getStatus().equals("4")).collect(Collectors.toList());
				resp.setRegisterCompanyDetails(active);
			} else {
				resp.setRegisterCompanyDetails(listedcompanydetails);
			}

			SimpleJdbcCall simpleJdbcCall_2 = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in_2 = new MapSqlParameterSource().addValue("Json_data", "{}").addValue("flag",
					"pricedetail");

			Map<String, Object> out_2 = simpleJdbcCall_2.withProcedureName("HFJ_PRICE_MASTER").execute(in_2);
			log.info(out_2);
			log.info(out_2.get("sp_status"));
			log.info(out_2.get("message"));
			if ((Integer) out_2.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet_1 = (List<Map<String, Object>>) out_2.get("#result-set-1");
				for (Map<String, Object> map : resultSet_1) {

					Dashboard pricedetails = new Dashboard();
					pricedetails.setId(Optional.ofNullable(map.get("ID")).map(Object::toString).orElse(""));
					pricedetails.setPlanName(Optional.ofNullable(map.get("NAME")).map(Object::toString).orElse(""));
					plandetails.add(pricedetails);
				}
				resp.setPlandetails(plandetails);
			}
			response.setData(resp);
			response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is Occured ==== " + e.getMessage());
			response.setErrors(new APIErrorModel("1111", "failed"));
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> updateplandetails(Dashboard dash) {

		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		try {
			dash.setPlanValidity(dash.getPlanDays() + " " + dash.getPlanNumber());
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(dash))
					.addValue("flag", "updateplandetails");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_PRICE_MASTER").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "updated Successfully"));
			} else {
				response.setErrors(new APIErrorModel("0000", "failed to insert "));
			}

			response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));

		} catch (Exception e) {
			e.printStackTrace();
			log.error("Error fetching business users details", e);
		}
		return response;
	}

}