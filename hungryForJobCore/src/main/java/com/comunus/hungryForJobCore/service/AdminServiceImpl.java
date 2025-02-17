package com.comunus.hungryForJobCore.service;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.AdminModel;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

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

    @Override
    public ServiceResponseWrapperModel<ResponseModel> getbusinessUsersDetails() {
        ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
        ResponseModel resp = new ResponseModel();
        List<AdminModel> businessUsersDetails = new ArrayList<>();
        try {
            String sql = "select company.logo, company.companyName, plan.name, planDetails.gst_no, planDetails.utr_no, planDetails.validity, \r\n"
            		+ "  planDetails.status from hfj_candidate_company_master as company inner join hfj_job_plan as \r\n"
            		+ "  planDetails on company.company_id = planDetails.companyId inner join hfj_employer_price_details \r\n"
            		+ "  as plan on planDetails.plan_id = plan.ID where planDetails.status = '1'";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            for (Map<String, Object> map : rows) {
                AdminModel details = new AdminModel();
                
                // Check if the logo is not null and convert it to Base64
                if (map.get("logo") != null) {
                    byte[] logoBytes = (byte[]) map.get("logo");
                    String base64Logo = Base64.getEncoder().encodeToString(logoBytes);
                    details.setLogo(base64Logo);
                } else {
                    details.setLogo(null);
                }

                details.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
                details.setName(map.get("name") != null ? map.get("name").toString() : null);
                details.setGst_no(map.get("gst_no") != null ? map.get("gst_no").toString() : null);
                details.setUtr_no(map.get("utr_no") != null ? map.get("utr_no").toString() : null);
                details.setValidity(map.get("validity") != null ? map.get("validity").toString() : null);
                details.setStatus(map.get("status") != null ? map.get("status").toString() : null);
                businessUsersDetails.add(details);
            }
            resp.setFetchBusinessUsersDetails(businessUsersDetails);
            response.setData(resp);
            response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error fetching business users details", e);
        }
        return response;
    }
    
    public ServiceResponseWrapperModel<ResponseModel> UpdatePlanStatus(AdminModel companyplanDetails) {
    	ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
        try {
            String sql = "UPDATE hfj_job_plan SET status = ? WHERE gst_no = ?";
            log.info(">>>>>>>>>>>>>>companyplanDetails>>>>>>>" + companyplanDetails.getStatus());
            log.info(">>>>>>>>>>>>>getGst_no>>>>>>>>>" + companyplanDetails.getGst_no());

            int result = jdbcTemplate.update(sql,companyplanDetails.getStatus(),companyplanDetails.getGst_no());
log.info(">>>>>>>>>>>>>>>>>>>>>>" + result);
            if (result > 0) {
				log.info("Data Updated Successfully");
				response.setErrors(new APIErrorModel("0000", "Data Updated Successfully"));
			} else {
				log.info("Error While Updating");
				response.setErrors(new APIErrorModel("1111", "Something Went Wrong"));
			}

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error while Updating the company plan status : ", e);
        }
        return response;
	}

    public ServiceResponseWrapperModel<ResponseModel> getRegisterCompanyDetails() {
        ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
        ResponseModel resp = new ResponseModel();
        List<AdminModel> registerCompanyDetails = new ArrayList<>();
        try {
            String sql = "select companyName, fullName, industry, companyEmailId, mobileNo, hiringFor from  hfj_candidate_company_master";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            for (Map<String, Object> map : rows) {
                AdminModel details = new AdminModel();

                details.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
                details.setName(map.get("fullName") != null ? map.get("fullName").toString() : null);
                details.setIndustry(map.get("industry") != null ? map.get("industry").toString() : null);
                details.setCompanyEmailId(map.get("companyEmailId") != null ? map.get("companyEmailId").toString() : null);
                details.setMobileNo(map.get("mobileNo") != null ? map.get("mobileNo").toString() : null);
                registerCompanyDetails.add(details);
            }
            resp.setRegisterCompanyDetails(registerCompanyDetails);
            response.setData(resp);
            response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error fetching business users details", e);
        }
        return response;
    }
    
    public ServiceResponseWrapperModel<ResponseModel> getVerificationPendingDetails() {
        ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
        ResponseModel resp = new ResponseModel();
        List<AdminModel> verificationPendingDetails = new ArrayList<>();
        try {
            String sql = "select distinct company.logo, company.companyName, plan.name, planDetails.gst_no, planDetails.utr_no from \r\n"
            		+ "  hfj_candidate_company_master as \r\n"
            		+ "  company inner join hfj_job_plan as planDetails on company.company_id = planDetails.companyId inner join\r\n"
            		+ "  hfj_employer_price_details as plan  on planDetails.plan_id = plan.ID where \r\n"
            		+ "  planDetails.status = '0' || planDetails.gst_no is null || planDetails.utr_no is null || plan.name is null";
            List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql);
            for (Map<String, Object> map : rows) {
                AdminModel details = new AdminModel();
                if (map.get("logo") != null) {
                    byte[] logoBytes = (byte[]) map.get("logo");
                    String base64Logo = Base64.getEncoder().encodeToString(logoBytes);
                    details.setLogo(base64Logo);
                } else {
                    details.setLogo(null);
                }
                details.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
                details.setName(map.get("name") != null ? map.get("name").toString() : null);
                details.setGst_no(map.get("gst_no") != null ? map.get("gst_no").toString() : null);
                details.setUtr_no(map.get("utr_no") != null ? map.get("utr_no").toString() : null);
                verificationPendingDetails.add(details);
            }
            resp.setVerificationPendingDetails(verificationPendingDetails);
            response.setData(resp);
            response.setErrors(new APIErrorModel("0000", "Successfully fetched the Data"));

        } catch (Exception e) {
            e.printStackTrace();
            log.error("Error fetching business users details", e);
        }
        return response;
    }
}