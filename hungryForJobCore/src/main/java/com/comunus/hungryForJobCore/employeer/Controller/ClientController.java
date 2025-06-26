package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.service.employeerService.ClientService;

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
public class ClientController {

	@Autowired
	ClientService clientService;

	@PostMapping("/addClient")
	public ResponseEntity<Object> addNewInterviewer(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE :::::  managejobinfo");
		return ResponseEntity.ok(clientService.addClient(companyProfiledetails));
	}

	@PostMapping("/clientDetails")
	public ResponseEntity<Object> clientDetails(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE :::::  managejobinfo");
		return ResponseEntity.ok(clientService.clientDetails(companyProfiledetails));
	}

}
