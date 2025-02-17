package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.service.employeerService.DashboardService;

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class DashboardController {

	@Autowired
	DashboardService dashboardService;
	
	
	@PostMapping("/companyProfile")
	public ResponseEntity<Object> companyprofile(@RequestBody companyProfiledetails companyprofile)
	{
		log.info("backend controller called  DashboardController  ===");
		return ResponseEntity.ok(dashboardService.companyprofile(companyprofile));
	}
}
