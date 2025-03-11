package com.comunus.hungryForJobCore.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.codec.binary.Base64;
import org.json.JSONObject;
import org.json.XML;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.simple.SimpleJdbcCall;
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;

import lombok.extern.log4j.Log4j2;

/*import com.comunus.hungryForJobsCore.model.APIErrorModel;
import com.comunus.hungryForJobsCore.model.Dashboard;
import com.comunus.hungryForJobsCore.model.ResponseModel;
import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobsCore.model.SignUp;*/

@Log4j2
@Service
public class indexServiceimpl implements indexService{

	@Autowired
	CandidateServieImpl signupservice;
	
	@Autowired
	SignUpServiceImpl signupservicesimpl;
	
	@Autowired
	JdbcTemplate jdbcTemplate;
	
	public static String formatToIndianUnits(double amount) {
//      if (amount >= 1000000000000.0) {
//          return String.format("%.2f lakh crore", amount / 1000000000000.0);
//      } 
		if (amount >= 10000000.0) {
          return String.format("%.0f Cr", amount / 10000000);
      } else if (amount >= 100000.0) {
          return String.format("%.0f LPA", amount / 100000);
       
      }else if (amount >= 10000.0) {
          return String.format("%.0f K", amount / 100000); // Converts ten thousand to fraction of LPA
      }  
      else if (amount >= 1000.0) {
          return String.format("%.0f  K", amount / 1000);
      } else {
          return String.format("%.0f", amount);
      }
  }
	
	public ServiceResponseWrapperModel<ResponseModel> searchjob(SignUp signup) {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		List<Dashboard> jobPostingDetails = new ArrayList<>();
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

			JSONObject obj = new JSONObject();
			obj.put("skillsCandidate", "%"+signup.getSkills()+"%");
			obj.put("location", signup.getLocation());
			obj.put("exp", signup.getExp());
//			String xml = XML.toString(obj);
			MapSqlParameterSource in = new MapSqlParameterSource();
			in.addValue("signupXml", obj);
			if(signup.getSkills() !=null && signup.getLocation() !=null && signup.getExp() !=null)
			{
				in.addValue("Type", "jobdetailsByALLStarting");
			}
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorCode = res.get("errorcode").toString();
			String message=res.get("message").toString();
			if(errorCode.equals("0000"))
			{
				for (Map<String, Object> map : resultSet) {
					Dashboard dash = new Dashboard();
					dash.setId(map.get("ID") != null ? map.get("ID").toString() : null);
					dash.setJobHeading(map.get("job_title") != null ? map.get("job_title").toString() : null);
					dash.setJobDescription(
							map.get("job_description") != null ? map.get("job_description").toString() : null);
					dash.setFromYearExp(
							map.get("min_exp") != null ? map.get("min_exp").toString() : null);
					dash.setToYearExp(map.get("max_exp") != null ? map.get("max_exp").toString() : null);
//					dash.setFromMonthExp(
//							map.get("exp_from_months") != null ? map.get("exp_from_months").toString() : null);
//					dash.setToMonthExp(
//							map.get("exp_to_months") != null ? map.get("exp_to_months").toString() : null);
					String createdDate = map.get("created_date") != null ? map.get("created_date").toString()
							: null;
					if (createdDate != null) {
						String[] splitdate = createdDate.split("T");
						dash.setCreatedDate(splitdate[0]);
					} else {
						dash.setCreatedDate("");
					}
//					String ctc = map.get("max_ctc") != null ? map.get("max_ctc").toString() : null;
//					String ctsStart = "0";
//					String ctcEnd = "0";
//					if (ctc != null) {
//						if (ctc.contains(".")) {
//							String[] parts = ctc.split("\\.");
//							ctsStart = parts[0];
//							ctcEnd = parts[1];
//						}
//					}
					String ctsStart = map.get("min_salary") != null ? map.get("min_salary").toString() : null;
					String ctcEnd = map.get("max_salary") != null ? map.get("max_salary").toString() : null;
					if(ctsStart != null)
					{
						String convertfromctc=formatToIndianUnits(Double.parseDouble(ctsStart));
						dash.setFromCtc(convertfromctc);
					}
					if(ctcEnd != null)
					{
						dash.setToCtc(formatToIndianUnits(Double.parseDouble(ctcEnd)));
					}
//					dash.setFromCtc(ctsStart);
//					dash.setToCtc(ctcEnd);
					dash.setLocation(map.get("location_name") != null ? map.get("location_name").toString() : null);
					dash.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
					dash.setAboutCompany(map.get("about_company") != null ? map.get("about_company").toString() : null);
					dash.setCompanyAddress(map.get("company_address") != null ? map.get("company_address").toString() : null);
//					dash.setAreaName(map.get("area_name") != null ? map.get("area_name").toString() : null);
					jobPostingDetails.add(dash);
				}
				response.setErrors(new APIErrorModel("0000", "SUCCESS in FETCHING "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "Failed in FETCHING "));
			}
			
			resp.setJobPostingDetails(jobPostingDetails);
			response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is searchjob"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

	@Override
	public ServiceResponseWrapperModel<ResponseModel> index() {
		// TODO Auto-generated method stub
		ServiceResponseWrapperModel<ResponseModel> response = new ServiceResponseWrapperModel<>();
		ResponseModel resp = new ResponseModel();
		CareerDetails carrer = new CareerDetails();
		List<Dashboard> jobPostingDetails = new ArrayList<>();
		try {
			
			SimpleJdbcCall simpleJdbcCall = new SimpleJdbcCall(jdbcTemplate).withProcedureName("HFG_SIGNUP_GETDETAILS");

			JSONObject obj = new JSONObject();
			MapSqlParameterSource in = new MapSqlParameterSource();
			in.addValue("signupXml","");
			in.addValue("Type", "loadingPagejobDetails"); 
			Map<String, Object> res = simpleJdbcCall.execute(in);
			List<Map<String, Object>> resultSet = (List<Map<String, Object>>) res.get("#result-set-1");
			String errorCode = res.get("errorcode").toString();
			String message=res.get("message").toString();
			if(errorCode.equals("0000"))
			{
				for (Map<String, Object> map : resultSet) {
					Dashboard dash = new Dashboard();
					dash.setId(map.get("ID") != null ? map.get("ID").toString() : null);
					dash.setJobHeading(map.get("job_title") != null ? map.get("job_title").toString() : null);
					dash.setJobDescription(
							map.get("job_description") != null ? map.get("job_description").toString() : null);
					dash.setFromYearExp(
							map.get("min_exp") != null ? map.get("min_exp").toString() : null);
					dash.setToYearExp(map.get("max_exp") != null ? map.get("max_exp").toString() : null);
					String createdDate = map.get("created_date") != null ? map.get("created_date").toString()
							: null;
					if (createdDate != null) {
						String[] splitdate = createdDate.split("T");
						dash.setCreatedDate(splitdate[0]);
					} else {
						dash.setCreatedDate("");
					}
					String ctsStart = map.get("min_salary") != null ? map.get("min_salary").toString() : null;
					String ctcEnd = map.get("max_salary") != null ? map.get("max_salary").toString() : null;
					if(ctsStart != null)
					{
						String convertfromctc=formatToIndianUnits(Double.parseDouble(ctsStart));
						dash.setFromCtc(convertfromctc);
					}
					if(ctcEnd != null)
					{
						dash.setToCtc(formatToIndianUnits(Double.parseDouble(ctcEnd)));
					}
					dash.setLocation(map.get("location_name") != null ? map.get("location_name").toString() : null);
					dash.setCompanyName(map.get("companyName") != null ? map.get("companyName").toString() : null);
					dash.setAboutCompany(map.get("about_company") != null ? map.get("about_company").toString() : null);
					dash.setCompanyAddress(map.get("company_address") != null ? map.get("company_address").toString() : null);
					if(map.get("logo") != null)
					{
						byte[] image=(byte[]) map.get("logo");
						byte[] base64Img=Base64.encodeBase64(image);
						String base64String = new String(base64Img,"UTF-8");
						dash.setLogo(base64String);
					}
					jobPostingDetails.add(dash);
				}
				carrer.setAllCities(signupservicesimpl.fetchDropDownData("getAllCitiesDetails"));
				response.setErrors(new APIErrorModel("0000", "SUCCESS in FETCHING "));
			}else
			{
				response.setErrors(new APIErrorModel("1111", "Failed in FETCHING "));
			}
			resp.setCareerDetails(carrer);
			resp.setJobPostingDetails(jobPostingDetails);
			response.setData(resp);
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception is occured in index"+e.getMessage());
			// TODO: handle exception
		}
		return response;
	}

}
