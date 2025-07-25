package com.comunus.hungryForJobCore.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.comunus.hungryForJobCore.model.AdminModel;
import com.comunus.hungryForJobCore.model.ScheduledModel;
import com.comunus.hungryForJobCore.util.EmailUtil;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class Schedulerserviceimpl {

	@Autowired
    JdbcTemplate jdbcTemplate;
	
	@Autowired
	EmailUtil emailutil;
	
	@Scheduled(cron = "0 0 12,15,18,21,0 * * *")
//	@Scheduled(cron = "0 * * * * *")  
	public void changeToActiveOrDeActivatePlan()
	{
		try {
			
			DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
			String formattedDate = LocalDateTime.now().format(formatter1);
			HashMap<String, List<HashMap<String, String>>> values = new HashMap<>();
			List<HashMap<String, String>> jobList = new ArrayList<>();
			
			
			HashMap<String, String> jobhistory = new HashMap<>();
			HashMap<String, String> jobhistory2 = new HashMap<>();
			HashMap<String, String> jobhistory3 = new HashMap<>();
			
			jobhistory.put("starttime", formattedDate);
			jobhistory.put("job_name", "changeToActiveOrDeActivatePlan");
			
			List<ScheduledModel> statusActive = new ArrayList<>();
			List<ScheduledModel> statusProcess = new ArrayList<>();
			List<ScheduledModel> plandetails = new ArrayList<>();
			log.info("scheduler servive is called ");
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag","scheduledplanstatus");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_ADMIN_INUP").execute(in);
			jobhistory.put("job_group", "procedure name : HFJ_ADMIN_INUP and flag=scheduledplanstatus");
			String sp_status = out.get("sp_status").toString();
			String message = Optional.ofNullable(out.get("message")).map(Object::toString).orElse("");
			jobhistory.put("status", sp_status);
			jobhistory.put("error_message", message);
			if((Integer) out.get("sp_status") == 0)
			{
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-2");
				List<Map<String, Object>> resultSet_1 = (List<Map<String, Object>>) out.get("#result-set-1");
				List<Map<String, Object>> resultSet_2 = (List<Map<String, Object>>) out.get("#result-set-3");
				
				for (Map<String, Object> map : resultSet) {
					ScheduledModel active = new ScheduledModel();
					active.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					active.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(""));
					active.setValidity(Optional.ofNullable(map.get("validity")).map(Object::toString).map(value ->{
						String parts[]=value.split("-");
						return parts.length == 3 ? parts[0]+"-"+parts[1]+"-"+parts[2]:value;
					}).orElse(""));
					active.setCompanyId(Optional.ofNullable(map.get("companyId")).map(Object::toString).orElse(""));
					statusActive.add(active);
				}
				
				for (Map<String, Object> map : resultSet_1) {
					ScheduledModel active = new ScheduledModel();
					active.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					active.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(""));
					active.setStartDate(Optional.ofNullable(map.get("start_date")).map(Object::toString).orElse(""));;
					active.setCompanyId(Optional.ofNullable(map.get("companyId")).map(Object::toString).orElse(""));
					active.setPlanId(Optional.ofNullable(map.get("plan_id")).map(Object::toString).orElse(""));
					statusProcess.add(active);
				}
				
				for (Map<String, Object> map : resultSet_2) {
					ScheduledModel active = new ScheduledModel();
					active.setPlanId(Optional.ofNullable(map.get("ID")).map(Object::toString).orElse(""));;
					active.setValidity(Optional.ofNullable(map.get("VALIDITY")).map(Object::toString).orElse(""));
					plandetails.add(active);
				}
			}
			jobhistory.put("endtime", formattedDate);
			jobhistory2.put("starttime", formattedDate);
			jobhistory2.put("job_name", "changeToActiveOrDeActivatePlan");
			jobhistory2.put("job_group", "procedure name : HFJ_ADMIN_INUP and flag=planexpire");
			jobhistory2.put("status", "skipped");
			for (ScheduledModel scheduledModel : statusActive) {
				
				DateTimeFormatter inputFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
				
				String startDateStr = scheduledModel.getValidity();
				LocalDate startDate = LocalDate.parse(startDateStr, inputFormatter);
				LocalDate formattedStartDate = startDate.plusDays(1);
						
				LocalDate currentDate = LocalDate.now();
				if(currentDate.equals(formattedStartDate))
				{
					SimpleJdbcCall simpleJdbcCall_1 = new SimpleJdbcCall(jdbcTemplate);
					SqlParameterSource in_1 = new MapSqlParameterSource().addValue("Json_data",new JSONObject(scheduledModel)).addValue("flag","planexpire");
					Map<String, Object> out_1 = simpleJdbcCall_1.withProcedureName("HFJ_ADMIN_INUP").execute(in_1);
					log.info(out_1);
					log.info(out_1.get("sp_status"));
					log.info(out_1.get("message"));
					String sp_status1 = out_1.get("sp_status").toString();
					String message1 = Optional.ofNullable(out_1.get("message")).map(Object::toString).orElse("");
					jobhistory2.put("status", sp_status1);
					jobhistory2.put("error_message", message1);
					if((Integer) out_1.get("sp_status") == 0)
					{
						log.info(" ====  completed");
					}
				}

			}
			jobhistory2.put("endtime", formattedDate);
			jobhistory3.put("starttime", formattedDate);
			jobhistory3.put("job_name", "changeToActiveOrDeActivatePlan");
			jobhistory3.put("job_group", "procedure name : HFJ_ADMIN_INUP and flag=activePlan");
			jobhistory3.put("status", "skipped");
			
				for (ScheduledModel scheduledModel : statusProcess) {
				
					DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
					String startDateStr = scheduledModel.getStartDate();
					LocalDate startDate = LocalDate.parse(startDateStr, formatter);
					LocalDate currentDate = LocalDate.now();
					LocalDate validityDate = LocalDate.now();
					String validity = plandetails.stream()
					        .filter(p -> p.getPlanId().equals(scheduledModel.getPlanId()))
					        .map(ScheduledModel::getValidity) 
					        .findFirst()
					        .orElse(null); 
					String parts[] = validity.split(" ");
					String value=parts[1];
					String number=parts[0];
					if(value.equals("year"))
					{
						validityDate = validityDate.plusDays(365);
						String reversedDate = validityDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
						scheduledModel.setValidity(reversedDate);
					}
					if(value.equals("month"))
					{
						validityDate.plusDays(30);
						String reversedDate = validityDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
						scheduledModel.setValidity(reversedDate);
					}
					if(value.equals("days"))
					{
						validityDate.plusDays(Integer.parseInt(number));
						String reversedDate = validityDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
						scheduledModel.setValidity(reversedDate);
					}

					if(currentDate.equals(startDate))
					{
						SimpleJdbcCall simpleJdbcCall_1 = new SimpleJdbcCall(jdbcTemplate);
						SqlParameterSource in_1 = new MapSqlParameterSource().addValue("Json_data",new JSONObject(scheduledModel)).addValue("flag","activePlan");
						Map<String, Object> out_1 = simpleJdbcCall_1.withProcedureName("HFJ_ADMIN_INUP").execute(in_1);
						log.info(out_1);
						log.info(out_1.get("sp_status"));
						log.info(out_1.get("message"));
						String sp_status1 = out_1.get("sp_status").toString();
						String message1 = Optional.ofNullable(out_1.get("message")).map(Object::toString).orElse("");
						jobhistory3.put("status", sp_status1);
						jobhistory3.put("error_message", message1);
						if((Integer) out_1.get("sp_status") == 0)
						{
							log.info(" ====  completed");
						}
					}
			}
				jobhistory3.put("endtime", formattedDate);
				jobList.add(jobhistory);
				jobList.add(jobhistory2);
				jobList.add(jobhistory3);
				values.put("jobs", jobList);
				schedulerhistory(values);
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured === "+e);
		}
	}
	
	// maintain scheduler history
	public void schedulerhistory(HashMap<String, List<HashMap<String, String>>> values) { 
		
		for (Map.Entry<String, List<HashMap<String, String>>> entry : values.entrySet()) {
	        System.out.println("Category: " + entry.getKey());
	        for (HashMap<String, String> job : entry.getValue()) {
	            System.out.println("Job Details: " + job);
	            System.out.println("Job error message: " + job.get("error_message"));
	            String jobname=job.getOrDefault("job_name", "");
	            String jobgroup=job.getOrDefault("job_group","");
	            String starttime = job.getOrDefault("starttime", "");
	            String endtime = job.getOrDefault("endtime", "");
	            String status = job.getOrDefault("status", "");
	            String error_message = job.getOrDefault("error_message", "");
	            if(!status.isEmpty())
	            {
	            	if(status.equals("0"))
	            	{
	            		status="success";
	            	}
	            }
	            
	            String sql = "insert into hfj_schedulerhistory(job_name,job_group,start_time,end_time,status,error_message)values(?,?,?,?,?,?)";
				int result = jdbcTemplate.update(sql,jobname,jobgroup,starttime,endtime,status,error_message);
	            if (result > 0) {
     				log.info("Data Updated Successfully");
     			} else {
     				log.info("Error While Updating");
     			}
	        }
	    }
	}
	
	@Scheduled(cron = "0 0 10 * * *")  
	public void schedulerCredits()
	{
		String status="0000";
		HashMap<String, List<HashMap<String, String>>> values = new HashMap<>();
		List<HashMap<String, String>> jobList = new ArrayList<>();
		HashMap<String, String> jobhistory = new HashMap<>();
		DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		String formattedDate = LocalDateTime.now().format(formatter1);
		
		jobhistory.put("starttime", formattedDate);
		jobhistory.put("job_name", "schedulerCredits");
		
		
		List<AdminModel> listOfDetails = new ArrayList<>();
		List<AdminModel> creditsdetails = new ArrayList<>();
		
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag","jobplanactive");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_ADMIN_INUP").execute(in);
			jobhistory.put("job_group", "procedure name : HFJ_ADMIN_INUP and flag=jobplanactive");
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			jobhistory.put("status", out.get("sp_status").toString());
			jobhistory.put("error_message", out.get("message").toString());
			if((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				List<Map<String, Object>> resultSet2 = (List<Map<String, Object>>) out.get("#result-set-2");
				for (Map<String, Object> map : resultSet) {
					AdminModel plancredits = new AdminModel();
					plancredits.setCompanyId(Optional.ofNullable(map.get("companyId")).map(Object::toString).orElse(""));
					plancredits.setPlanSearch(Optional.ofNullable(map.get("searches")).map(Object::toString).orElse(""));
					plancredits.setPlanClicks(Optional.ofNullable(map.get("clicks")).map(Object::toString).orElse(""));
					plancredits.setPlanJobpost(Optional.ofNullable(map.get("job_posting")).map(Object::toString).orElse(""));
					plancredits.setCompanyEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(""));
					plancredits.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(""));
					plancredits.setPlanValidity(Optional.ofNullable(map.get("validity")).map(Object::toString).orElse(""));
					listOfDetails.add(plancredits);
				}
				
				for (Map<String, Object> map : resultSet2) {
					AdminModel plancredits = new AdminModel();
					plancredits.setCompanyId(Optional.ofNullable(map.get("companyId")).map(Object::toString).orElse(""));
					plancredits.setCountCviews(Optional.ofNullable(map.get("cvviews")).map(Object::toString).orElse(""));
					plancredits.setCountSearch(Optional.ofNullable(map.get("search")).map(Object::toString).orElse(""));
					plancredits.setCountPosting(Optional.ofNullable(map.get("posting")).map(Object::toString).orElse(""));
					creditsdetails.add(plancredits);
				}
				
			}
			for (AdminModel adminModel : listOfDetails) {
				Integer creditcv = creditsdetails.stream()
					    .filter(credit -> credit.getCompanyId().equals(adminModel.getCompanyId())) 
					    .map(credit -> (int) Double.parseDouble(credit.getCountCviews())) 
					    .findFirst() 
					    .orElse(0); 
				Integer creditSearch = creditsdetails.stream()
					    .filter(credit -> credit.getCompanyId().equals(adminModel.getCompanyId())) 
					    .map(credit -> (int) Double.parseDouble(credit.getCountSearch())) 
					    .findFirst() 
					    .orElse(0); 
				Integer creditpost = creditsdetails.stream()
					    .filter(credit -> credit.getCompanyId().equals(adminModel.getCompanyId())) 
					    .map(credit -> (int) Double.parseDouble(credit.getCountPosting())) 
					    .findFirst() // Get the first matching result
					    .orElse(0); // Default value if no match is found
				
				int postingRemain= Integer.parseInt(adminModel.getPlanJobpost().trim()) - creditpost;
				int searchRemain=  Integer.parseInt(adminModel.getPlanSearch().trim()) - creditSearch;
				int cvRemain= Integer.parseInt(adminModel.getPlanClicks().trim()) - creditcv;
				if(Integer.parseInt(adminModel.getPlanSearch().trim().toString()) == creditSearch)
				{
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='plancredit.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='plancredit.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_name>",adminModel.getName()).replaceAll("<employer_expireplan>", adminModel.getPlanValidity())
							.replaceAll("<employer_totalpointsposting>",adminModel.getPlanJobpost().trim())
							.replaceAll("<employer_totalsearches>", adminModel.getPlanSearch().trim())
							.replaceAll("<employer_totalcvviews>", adminModel.getPlanClicks().trim())
							.replaceAll("<employer_remainposting>",String.valueOf(postingRemain))
							.replaceAll("<employer_remainsearches>", String.valueOf(searchRemain))
							.replaceAll("<employer_remaincvviews>", String.valueOf(cvRemain) )
							.replaceAll("<employer_type>","search");
					
					status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
					
					
				}
				if(Integer.parseInt(adminModel.getPlanClicks().trim().toString()) == creditcv)
				{
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='plancredit.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='plancredit.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_name>",adminModel.getName()).replaceAll("<employer_expireplan>", adminModel.getPlanValidity())
							.replaceAll("<employer_totalpointsposting>",adminModel.getPlanJobpost().trim())
							.replaceAll("<employer_totalsearches>", adminModel.getPlanSearch().trim())
							.replaceAll("<employer_totalcvviews>", adminModel.getPlanClicks().trim())
							.replaceAll("<employer_remainposting>",String.valueOf(postingRemain))
							.replaceAll("<employer_remainsearches>", String.valueOf(searchRemain))
							.replaceAll("<employer_remaincvviews>", String.valueOf(cvRemain) )
							.replaceAll("<employer_type>","CV Views");
					
					status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
				}
				if(Integer.parseInt(adminModel.getPlanJobpost().trim().toString()) == creditpost)
				{
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='plancredit.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='plancredit.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_name>",adminModel.getName()).replaceAll("<employer_expireplan>", adminModel.getPlanValidity())
							.replaceAll("<employer_totalpointsposting>",adminModel.getPlanJobpost().trim())
							.replaceAll("<employer_totalsearches>", adminModel.getPlanSearch().trim())
							.replaceAll("<employer_totalcvviews>", adminModel.getPlanClicks().trim())
							.replaceAll("<employer_remainposting>",String.valueOf(postingRemain))
							.replaceAll("<employer_remainsearches>", String.valueOf(searchRemain))
							.replaceAll("<employer_remaincvviews>", String.valueOf(cvRemain) )
							.replaceAll("<employer_type>","Postings");
					
					status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
				}
			}
			jobhistory.put("endtime", formattedDate);
			jobList.add(jobhistory);
			values.put("jobs", jobList);
			schedulerhistory(values);
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured == "+e);
		}
		
	}
	
	
	@Scheduled(cron = "0 0 11 * * *")  
	public void schedulerPlanGoingToExpire()
	{
		List<AdminModel> plandetails = new ArrayList<>();
		String status="1111";
		HashMap<String, List<HashMap<String, String>>> values = new HashMap<>();
		List<HashMap<String, String>> jobList = new ArrayList<>();
		HashMap<String, String> jobhistory = new HashMap<>();
		DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		String formattedDate = LocalDateTime.now().format(formatter1);
		
		jobhistory.put("starttime", formattedDate);
		jobhistory.put("job_name", "schedulerPlanGoingToExpire");
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag","plandetails");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_ADMIN_INUP").execute(in);
			jobhistory.put("job_group", "procedure name : HFJ_ADMIN_INUP and flag=plandetails");
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			jobhistory.put("status", out.get("sp_status").toString());
			jobhistory.put("error_message",Optional.ofNullable(out.get("message")).map(Object::toString).orElse(""));
			if((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					AdminModel admin = new AdminModel();
					admin.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					admin.setCompanyId(Optional.ofNullable(map.get("companyId")).map(Object::toString).orElse(""));
					admin.setPlanValidity(Optional.ofNullable(map.get("validity")).map(Object::toString).orElse(""));
					admin.setPlanName(Optional.ofNullable(map.get("NAME")).map(Object::toString).orElse(""));
					admin.setCompanyEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(""));
					admin.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(""));
					plandetails.add(admin);
				}
			}
			for (AdminModel adminModel : plandetails) {
				DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
		        LocalDate givendate = LocalDate.parse(adminModel.getPlanValidity(), formatter);
				LocalDate today = LocalDate.now();
				
				long daysDiff = ChronoUnit.DAYS.between(givendate, today);
				if(daysDiff == 3)
				{
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planrenewal.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planrenewal.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_name>", adminModel.getName())
							.replaceAll("<employer_plantype>", adminModel.getPlanName())
							.replaceAll("<employer_validity>", adminModel.getPlanValidity());
					
					status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
					
				}else if(daysDiff == 15)
				{
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planrenewal.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planrenewal.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_name>", adminModel.getName())
							.replaceAll("<employer_plantype>", adminModel.getPlanName())
							.replaceAll("<employer_validity>", adminModel.getPlanValidity());
					
					status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
					
				}else if(daysDiff == 30)
				{
					String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planrenewal.mail.subject'";
					List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
					String subject = sqlquery.get(0).get("VALUE").toString();
					String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planrenewal.mail.body'";
					List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
					String body = sqlquery1.get(0).get("VALUE").toString();
					body = body.replaceAll("<employer_name>", adminModel.getName())
							.replaceAll("<employer_plantype>", adminModel.getPlanName())
							.replaceAll("<employer_validity>", adminModel.getPlanValidity());
					
					status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
				}
			}
			jobhistory.put("endtime", formattedDate);
			jobList.add(jobhistory);
			values.put("jobs", jobList);
			schedulerhistory(values);
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured == "+e);
		}
	}
	
	@Scheduled(cron = "0 0 12 * * *")  
	public void schedulerPlanIsExpireRenewalIt()
	{
		List<AdminModel> plandetails = new ArrayList<>();
		String status="1111";
		HashMap<String, List<HashMap<String, String>>> values = new HashMap<>();
		List<HashMap<String, String>> jobList = new ArrayList<>();
		HashMap<String, String> jobhistory = new HashMap<>();
		DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		String formattedDate = LocalDateTime.now().format(formatter1);
		
		jobhistory.put("starttime", formattedDate);
		jobhistory.put("job_name", "schedulerPlanGoingToExpire");
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag","planexpiredetails");
			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_ADMIN_INUP").execute(in);
			jobhistory.put("job_group", "procedure name : HFJ_ADMIN_INUP and flag=planexpiredetails");
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));
			jobhistory.put("status",Optional.ofNullable(out.get("sp_status")).map(Object::toString).orElse(""));
			jobhistory.put("error_message", Optional.ofNullable(out.get("message")).map(Object::toString).orElse(""));
			if((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					AdminModel admin = new AdminModel();
					admin.setId(Optional.ofNullable(map.get("id")).map(Object::toString).orElse(""));
					admin.setCompanyId(Optional.ofNullable(map.get("companyId")).map(Object::toString).orElse(""));
					admin.setPlanValidity(Optional.ofNullable(map.get("validity")).map(Object::toString).orElse(""));
					admin.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(""));
					admin.setCompanyEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(""));
					plandetails.add(admin);
				}
			}
			for (AdminModel adminModel : plandetails) {
				
				String sql_l = "Select VALUE from hfj_master_email where KEY_NAME='planexpire.mail.subject'";
				List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql_l);
				String subject = sqlquery.get(0).get("VALUE").toString();
				String sql_2 = "Select VALUE from hfj_master_email where KEY_NAME='planexpire.mail.body'";
				List<Map<String, Object>> sqlquery1 = jdbcTemplate.queryForList(sql_2);
				String body = sqlquery1.get(0).get("VALUE").toString();
				body = body.replaceAll("<employer_name>", adminModel.getName());
				
				status = emailutil.mailSendHtml(adminModel.getCompanyEmailId(), subject, body);
				
			}
			jobhistory.put("endtime", formattedDate);
			jobList.add(jobhistory);
			values.put("jobs", jobList);
			schedulerhistory(values);
			
		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exception is occured == "+e);
		}
	}
	
	
	@Scheduled(cron = "0 0 9 * * *")  
//	@Scheduled(cron = "0 */2 * * * *")  
	public void closeJobPost()
	{
		DateTimeFormatter formatter1 = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		String formattedDate = LocalDateTime.now().format(formatter1);
		
		String sql = "SELECT * FROM hfj_jobs_posting WHERE STATUS = 1 AND COMPANY_ID <> 1";
		List<Map<String, Object>> sqlquery = jdbcTemplate.queryForList(sql);
		for (Map<String, Object> map : sqlquery) {
			String createdDate = Optional.ofNullable(map.get("created_date")).map(Object::toString).orElse("");
			String id = Optional.ofNullable(map.get("ID")).map(Object::toString).orElse("");
			String jobPost = Optional.ofNullable(map.get("job_title")).map(Object::toString).orElse("");
			
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
			
			if (!createdDate.isEmpty()) {
				LocalDateTime givendate = LocalDateTime.parse(createdDate);
				LocalDateTime today = LocalDateTime.now();
				
				long daysDiff = ChronoUnit.DAYS.between(givendate, today);
				if(daysDiff > 30) {
					log.info("************************ : " + jobPost);
					String update = "UPDATE hfj_jobs_posting SET STATUS = 2 WHERE ID = ?";
					int update2 = jdbcTemplate.update(update, id);
					if (update2 > 0) {
						log.info("Updated Successfully of Id" + id);
					}
				}
			}
		}
	}

}
