package com.comunus.hungryForJobCore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.AdminModel;
import com.comunus.hungryForJobCore.service.AdminService;

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class AdminController {
	
	@Autowired
	AdminService adminServiceImpl;
	
	
	@PostMapping(path = "/businessUsersDetails")
	public ResponseEntity<Object> businessUsers() throws CustomException {
		log.info("businessUsersDetails");
		return ResponseEntity.ok(adminServiceImpl.getbusinessUsersDetails());
	}
	
	@PostMapping(path = "/updatePlanStatus")
	public ResponseEntity<Object> UpdatePlanStatus(AdminModel companyplanDetails) throws CustomException {
		log.info("updatePlanStatus");
		return ResponseEntity.ok(adminServiceImpl.UpdatePlanStatus(companyplanDetails));
	}
	@PostMapping(path = "/registerCompanyDetails")
	public ResponseEntity<Object> registerCompanyDetails() throws CustomException {
		log.info("registerCompanyDetails");
		return ResponseEntity.ok(adminServiceImpl.getRegisterCompanyDetails());
	}
	@PostMapping(path = "/verificationPendingDetails")
	public ResponseEntity<Object> verificationPendingDetails() throws CustomException {
		log.info("verificationPendingDetails");
		return ResponseEntity.ok(adminServiceImpl.getVerificationPendingDetails());
	}
}
