package com.comunus.hungryForJobCore.service.employeerService;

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
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
public class ClientServiceImpl implements ClientService {

	@Autowired
	JdbcTemplate jdbctemplate;

	@Override
	public ServiceResponseWrapperModel<List<companyProfiledetails>> addClient(companyProfiledetails companyProfiledetails) {

//		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();
		ServiceResponseWrapperModel<List<companyProfiledetails>> response = new ServiceResponseWrapperModel<>();

		try {

			if (companyProfiledetails.getFlag().equals("insert")) {

				String sql = "SELECT * FROM HFJ_MASTER_CLIENT WHERE CLIENT_NAME = ? AND COMPANYID = ?";
				List<Map<String, Object>> existingCleint = jdbctemplate.queryForList(sql,
						companyProfiledetails.getName(), companyProfiledetails.getCompanyId());

				// Step 2: If list is not empty, Client is already exists
				if (!existingCleint.isEmpty()) {
					response.setErrors(new APIErrorModel("1001", "Client already exists"));
					return response;
				}
			}

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbctemplate).withProcedureName("HFG_CLIENT_DETAILS");

			SqlParameterSource inParams = new MapSqlParameterSource()
					.addValue("Json_data", new JSONObject(companyProfiledetails).toString())
					.addValue("flag", companyProfiledetails.getFlag());

			Map<String, Object> out = simpleJdbcCall.execute(inParams);

			log.info("Procedure Output: {}", out);
			
			String sql = "SELECT * FROM HFJ_MASTER_CLIENT WHERE COMPANYID = ?";
			List<Map<String, Object>> list = jdbctemplate.queryForList(sql, companyProfiledetails.getCompanyId());

			List<companyProfiledetails> client = new ArrayList<>();

			for (Map<String, Object> map : list) {
				companyProfiledetails companyprofile = new companyProfiledetails();
				companyprofile.setId(Optional.ofNullable(map.get("client_id")).map(Object::toString).orElse(null));
				companyprofile.setName(Optional.ofNullable(map.get("client_name")).map(Object::toString).orElse(null));
				companyprofile.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(null));

				client.add(companyprofile);
			}
			
			response.setData(client);
			
			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "Client Details Saved Successfully"));
			} else {
				log.error("Stored procedure error: {}", out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please try again later!!"));
			}

		} catch (Exception e) {
			log.error("Exception while saving interviewer details", e);
			response.setErrors(new APIErrorModel("9999", "Internal Server Error"));
		}

		return response;
	}

	@Override
	public ServiceResponseWrapperModel<List<companyProfiledetails>> clientDetails(
			companyProfiledetails companyProfileDetails) {

		ServiceResponseWrapperModel<List<companyProfiledetails>> clientDetails = new ServiceResponseWrapperModel<>();

		try {
			String sql = "SELECT * FROM HFJ_MASTER_CLIENT WHERE COMPANYID = ?";
			List<Map<String, Object>> list = jdbctemplate.queryForList(sql, companyProfileDetails.getCompanyId());

			List<companyProfiledetails> client = new ArrayList<>();

			for (Map<String, Object> map : list) {
				companyProfiledetails companyprofile = new companyProfiledetails();
				companyprofile.setId(Optional.ofNullable(map.get("client_id")).map(Object::toString).orElse(null));
				companyprofile.setName(Optional.ofNullable(map.get("client_name")).map(Object::toString).orElse(null));
				companyprofile.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(null));

				client.add(companyprofile);
			}

			clientDetails.setData(client);
			clientDetails.setErrors(new APIErrorModel("0000", "fetched sucessfully"));

		} catch (Exception e) {
			e.printStackTrace();
			clientDetails.setErrors(new APIErrorModel("9999", "Failed to fetch Client details."));
		}

		return clientDetails;
	}

}
