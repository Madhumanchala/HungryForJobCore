package com.comunus.hungryForJobCore.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.comunus.hungryForJobCore.model.ScheduledModel;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Component
public class Schedulerserviceimpl {

	@Autowired
    JdbcTemplate jdbcTemplate;
	
	@Scheduled(cron = "0 0 12,15,18,21,0 * * *")
	public void changeToActiveOrDeActivatePlana()
	{
		List<ScheduledModel> statusActive = new ArrayList<>();
		List<ScheduledModel> statusProcess = new ArrayList<>();
		List<ScheduledModel> plandetails = new ArrayList<>();
		
		log.info("scheduler servive is called ");
		SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate);
		SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data","{}").addValue("flag","scheduledplanstatus");
		Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_ADMIN_INUP").execute(in);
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
				if((Integer) out_1.get("sp_status") == 0)
				{
					log.info(" ====  completed");
				}
			}

		}
		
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
					if((Integer) out_1.get("sp_status") == 0)
					{
						log.info(" ====  completed");
					}
				}
		}
			
	}
}
