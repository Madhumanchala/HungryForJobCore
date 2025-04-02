package com.comunus.hungryForJobCore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.AdminModel;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.service.AdminService;

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class AdminController {
	
	@Autowired
	AdminService adminServiceImpl;
	
	
	@PostMapping(path = "/updateplanpriority")
	public ResponseEntity<Object> updateplanpriority(@RequestBody Dashboard dash) throws CustomException {
		log.info("updateplanpriority");
		return ResponseEntity.ok(adminServiceImpl.updateplanpriority(dash));
	}
	
	@PostMapping(path = "/updatePlanStatus")
	public ResponseEntity<Object> UpdatePlanStatus(@RequestBody  AdminModel companyplanDetails) throws CustomException {
		log.info("updatePlanStatus");
		return ResponseEntity.ok(adminServiceImpl.UpdatePlanStatus(companyplanDetails));
	}
	@PostMapping(path = "/registerPlanDetails")
	public ResponseEntity<Object> registerPlanDetails(@RequestBody Dashboard dash) throws CustomException {
		log.info("registerPlanDetails");
		return ResponseEntity.ok(adminServiceImpl.registerPlanDetails(dash));
	}
	@PostMapping(path = "/adminpricingplandetails")
	public ResponseEntity<Object> adminpricingplandetails(@RequestBody AdminModel admin) throws CustomException {
		log.info("adminpricingplandetails");
		return ResponseEntity.ok(adminServiceImpl.adminpricingplandetails(admin));
	}
	@PostMapping("/admindashboard")
	public ResponseEntity<Object> adminIndex(@RequestBody AdminModel admin) throws CustomException
	{
		log.info(" admindashboard === ");
		return ResponseEntity.ok(adminServiceImpl.getListOfCompanyDetails(admin));
	}
	@PostMapping("/updateplandetails")
	public ResponseEntity<Object> updateplandetails(@RequestBody Dashboard dash) throws CustomException
	{
		log.info(" updateplandetails === ");
		return ResponseEntity.ok(adminServiceImpl.updateplandetails(dash));
	}
}
