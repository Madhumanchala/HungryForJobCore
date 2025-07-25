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

import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.JobPlan;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

import lombok.extern.log4j.Log4j2;

@Log4j2
@Service
public class InterviewerPanelServiceImpl implements InterviewerPanelService {

	@Autowired
	JdbcTemplate jdbctemplate;

	@Override
	public ServiceResponseWrapperModel<SearchResp> addNewInterviewer(companyProfiledetails companyProfiledetails) {

		ServiceResponseWrapperModel<SearchResp> response = new ServiceResponseWrapperModel<>();

		try {

			if (companyProfiledetails.getFlag().equals("insert")) {

				String sql = "SELECT * FROM hfj_master_interviewer WHERE email = ? AND companyId = ?";
				List<Map<String, Object>> existingInterviewers = jdbctemplate.queryForList(sql,
						companyProfiledetails.getEmailId(), companyProfiledetails.getCompanyId());

				// Step 2: If list is not empty, email already exists
				if (!existingInterviewers.isEmpty()) {
					response.setErrors(new APIErrorModel("1001", "Email already exists"));
					return response;
				}
			}

			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbctemplate).withProcedureName("HFG_INTERVIEWER_PANEL");

			SqlParameterSource inParams = new MapSqlParameterSource()
					.addValue("Json_data", new JSONObject(companyProfiledetails).toString())
					.addValue("flag", companyProfiledetails.getFlag());

			Map<String, Object> out = simpleJdbcCall.execute(inParams);

			log.info("Procedure Output: {}", out);

			if ((Integer) out.get("sp_status") == 0) {
				response.setErrors(new APIErrorModel("0000", "Interviewer Details Saved Successfully"));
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
	public ServiceResponseWrapperModel<List<companyProfiledetails>> interviewerDetails(
			companyProfiledetails companyProfileDetails) {

		ServiceResponseWrapperModel<List<companyProfiledetails>> interviewerDetails = new ServiceResponseWrapperModel<>();

		try {
			String sql = "SELECT * FROM hfj_master_interviewer where companyId = ?";
			List<Map<String, Object>> list = jdbctemplate.queryForList(sql, companyProfileDetails.getCompanyId());

			List<companyProfiledetails> interviewerList = new ArrayList<>();

			for (Map<String, Object> map : list) {
				companyProfiledetails companyprofile = new companyProfiledetails();
				companyprofile.setId(Optional.ofNullable(map.get("interviewer_id")).map(Object::toString).orElse(null));
				companyprofile.setName(Optional.ofNullable(map.get("name")).map(Object::toString).orElse(null));
				companyprofile.setEmailId(Optional.ofNullable(map.get("email")).map(Object::toString).orElse(null));
				companyprofile
						.setMobileNumber(Optional.ofNullable(map.get("mobile")).map(Object::toString).orElse(null));
				companyprofile.setStatus(Optional.ofNullable(map.get("status")).map(Object::toString).orElse(null));

				interviewerList.add(companyprofile);
			}

			interviewerDetails.setData(interviewerList);
			interviewerDetails.setErrors(new APIErrorModel("0000", "fetched sucessfully"));

		} catch (Exception e) {
			e.printStackTrace();
			interviewerDetails.setErrors(new APIErrorModel("9999", "Failed to fetch interviewer details."));
		}

		return interviewerDetails;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> interviewerHistory(companyProfiledetails companyProfiledetails) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<JobPlan> interviewHist = new ArrayList<>();
		try {
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbctemplate);
			SqlParameterSource in = new MapSqlParameterSource().addValue("Json_data", new JSONObject(companyProfiledetails))
					.addValue("flag", "interviewerhistory");

			Map<String, Object> out = simpleJdbcCall.withProcedureName("HFJ_JOB_POSTING_DETAILS").execute(in);
			log.info(out);
			log.info(out.get("sp_status"));
			log.info(out.get("message"));

			if ((Integer) out.get("sp_status") == 0) {
				List<Map<String, Object>> resultSet = (List<Map<String, Object>>) out.get("#result-set-1");
				for (Map<String, Object> map : resultSet) {
					JobPlan  interviewHistoryDetsils = new JobPlan();
					interviewHistoryDetsils.setId(Optional.ofNullable(map.get("job_id")).map(Object::toString).orElse(""));
					interviewHistoryDetsils.setJobTittle(Optional.ofNullable(map.get("job_title")).map(Object::toString).orElse(""));
					interviewHistoryDetsils.setEmployername(Optional.ofNullable(map.get("user_name")).map(Object::toString).orElse(""));
					interviewHistoryDetsils.setCandidateName(Optional.ofNullable(map.get("candidate_name")).map(Object::toString).orElse(""));
					interviewHist.add(interviewHistoryDetsils);
				}
				resp.setInterviewHistory(interviewHist);
				response.setErrors(new APIErrorModel("0000", "fetched Sucessfully"));
			} else {
				log.info(out.get("sp_status"));
				log.info(out.get("message"));
				response.setErrors(new APIErrorModel("1111", "Please Try again later!!"));
				throw new CustomException("Please Try again later!!");
			}

		} catch (Exception e) {
			// TODO: handle exception
			e.printStackTrace();
			log.info("Exceptions is occured == "+e.getMessage());
		}
		return response;
	}

}
