package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.service.employeerService.ManagerPanelService;

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
public class ManagerPanelController {
	
	@Autowired
	ManagerPanelService managerPanelService;
	
	@PostMapping("/addNewManager")
	public ResponseEntity<Object> addNewManager(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE :::::  addNewManager");
		return ResponseEntity.ok(managerPanelService.addNewManager(companyProfiledetails));
	}

	@PostMapping("/managerDetails")
	public ResponseEntity<Object> managerDetails(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE ::::: managerDetails");
		return ResponseEntity.ok(managerPanelService.managerDetails(companyProfiledetails));
	}
}
