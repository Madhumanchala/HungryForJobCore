package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.service.employeerService.InterviewerPanelService;
import com.comunus.hungryForJobCore.service.employeerService.JobPostingEmployerService;

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
public class InterviewPanelController {

	@Autowired
	InterviewerPanelService interviewerPanelService;

	@PostMapping("/addNewInterviewer")
	public ResponseEntity<Object> addNewInterviewer(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE :::::  managejobinfo");
		return ResponseEntity.ok(interviewerPanelService.addNewInterviewer(companyProfiledetails));
	}

	@PostMapping("/interviewerDetails")
	public ResponseEntity<Object> interviewerDetails(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE :::::  managejobinfo");
		return ResponseEntity.ok(interviewerPanelService.interviewerDetails(companyProfiledetails));
	}

	@PostMapping("/interviewhistory")
	public ResponseEntity<Object> interviewerHistory(@RequestBody companyProfiledetails companyProfiledetails) {
		log.info("INSIDE :::::  managejobinfo");
		return ResponseEntity.ok(interviewerPanelService.interviewerHistory(companyProfiledetails));
	}

}
