package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.Dashboard;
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
		log.info("backend controller called  DashboardController companyProfile  ===");
		return ResponseEntity.ok(dashboardService.companyprofile(companyprofile));
	}
	
	@PostMapping("/updateCompanyDetails")
	public ResponseEntity<Object> companydashboard(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController updateCompanyDetails  ===");
		return ResponseEntity.ok(dashboardService.companydashboard(dashboard));
	}
	
	@PostMapping("/createusers")
	public ResponseEntity<Object> createusers(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController  createusers ===");
		return ResponseEntity.ok(dashboardService.createusers(dashboard));
	}
	
	@PostMapping("/manageusers")
	public ResponseEntity<Object> manageusers(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController manageusers  ===");
		return ResponseEntity.ok(dashboardService.manageusers(dashboard));
	}
	
	@PostMapping("/newpassword")
	public ResponseEntity<Object> newpassword(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController newpassword  ===");
		return ResponseEntity.ok(dashboardService.newpassword(dashboard));
	}
	
	@PostMapping("/mySubscription")
	public ResponseEntity<Object> mySubscription(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController  mySubscription ===");
		return ResponseEntity.ok(dashboardService.mySubscription(dashboard));
	}
	
	@PostMapping("/updategstnumber")
	public ResponseEntity<Object> updategstnumber(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController  updategstnumber ===");
		return ResponseEntity.ok(dashboardService.updategstnumber(dashboard));
	}
	@PostMapping("/renewalPlan")
	public ResponseEntity<Object> renewalPlan(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController  renewalPlan ===");
		return ResponseEntity.ok(dashboardService.renewalPlan(dashboard));
	}
	@PostMapping("/updatePlanDetails")
	public ResponseEntity<Object> updatePlanDetails(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController updatePlanDetails  ===");
		return ResponseEntity.ok(dashboardService.updatePlanDetails(dashboard));
	}
	@PostMapping("/dashboardjobdetails")
	public ResponseEntity<Object> dashboardjobdetails(@RequestBody Dashboard dashboard)
	{
		log.info("backend controller called  DashboardController  dashboardjobdetails  ===");
		return ResponseEntity.ok(dashboardService.dashboardjobdetails(dashboard));
	}
}
