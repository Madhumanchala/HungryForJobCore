package com.comunus.hungryForJobCore.service.employeerService;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.APIErrorModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

import lombok.extern.log4j.Log4j2;

@Service
@Log4j2
public class DashboardServiceimpl implements DashboardService{

	@Autowired
	JdbcTemplate jdbcTemplate;
	
	
	@Override
	public ServiceResponseWrapperModel<companyProfiledetails> companyprofile(
			companyProfiledetails companyProfileDetails) {
		ServiceResponseWrapperModel<companyProfiledetails> profiledetails = new ServiceResponseWrapperModel<>();
		try {
			String query = "select companymaster.company_id,companymaster.fullName,companymaster.mobileNo,companymaster.companyName,companymaster.companyEmailId,companymaster.city,companymaster.state,\r\n"
					+ "companymaster.pincode,companymaster.industry,companymaster.companyaddress,jobplan.gst_no,jobplan.clicks from  hfj_candidate_company_master companymaster\r\n"
					+ "left outer join hfj_job_plan jobplan on jobplan.companyId=companymaster.company_id where companymaster.userid=? order by jobplan.id desc limit 1;";
			List<Map<String, Object>> queryForList = jdbcTemplate.queryForList(query, companyProfileDetails.getUserId());
			for (Map<String, Object> map : queryForList) {
				companyProfiledetails companydetails = new companyProfiledetails();
				companydetails.setCompanyId(Optional.ofNullable(map.get("company_id")).map(Object::toString).orElse(null));
				companydetails.setName(Optional.ofNullable(map.get("fullName")).map(Object::toString).orElse(null));
				companydetails.setCompanyName(Optional.ofNullable(map.get("companyName")).map(Object::toString).orElse(null));
				companydetails.setEmailId(Optional.ofNullable(map.get("companyEmailId")).map(Object::toString).orElse(null));
				companydetails.setMobileNumber(Optional.ofNullable(map.get("mobileNo")).map(Object::toString).orElse(null));
				companydetails.setIndustryType(Optional.ofNullable(map.get("industry")).map(Object::toString).orElse(null));
//				companyprofiledetails.setRole(query);
//				companyprofiledetails.setReportingManager(query);
//				companyprofiledetails.setPanNumber(Optional.ofNullable(map.get("mobileNo").toString()).orElse(null));
				companydetails.setAddress(Optional.ofNullable(map.get("companyaddress")).map(Object::toString).orElse(null));
				companydetails.setCity(Optional.ofNullable(map.get("city")).map(Object::toString).orElse(null));
				companydetails.setState(Optional.ofNullable(map.get("state")).map(Object::toString).orElse(null));
				companydetails.setPincode(Optional.ofNullable(map.get("pincode")).map(Object::toString).orElse(null));
				companydetails.setGstnumber(Optional.ofNullable(map.get("gst_no")).map(Object::toString).orElse("Not Registered"));
				companydetails.setCredits(Optional.ofNullable(map.get("clicks")).map(Object::toString).orElse("NA"));
				profiledetails.setData(companydetails);
				profiledetails.setErrors(new APIErrorModel("0000","fetched sucessfully"));
			}
			
		} catch (Exception e) {
			e.printStackTrace();
			log.info("Exception in companyprofile "+e.getMessage());
			// TODO: handle exception
		}
		
		return profiledetails;
	}

}
