package com.comunus.hungryForJobCore.employeer.Controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.JobPlan;
import com.comunus.hungryForJobCore.service.employeerService.JobPostingEmployerService;

/*import com.comunus.hungryForJobsCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.JobPlan;
import com.comunus.hungryForJobsCore.service.employeerService.JobPostingEmployerService;*/

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
public class JobPostController {

	@Autowired
	JobPostingEmployerService jobPostingService;

	@PostMapping(path = "/jobPost")
	public ResponseEntity<Object> jobPost() throws CustomException {
		log.info("INSIDE :::::  jobPost");
		return ResponseEntity.ok(jobPostingService.jobPost());
	}

	@PostMapping(path = "/saveJobPost")
	public ResponseEntity<Object> saveJobPost(@RequestBody JobPosting jobPost) throws CustomException {
		log.info("INSIDE :::::  saveJobPost");
		log.info(new JSONObject(jobPost));
		return ResponseEntity.ok(jobPostingService.saveJobPost(jobPost));
	}

	@PostMapping(path = "/fetchSkillFramework")
	public ResponseEntity<Object> fetchSkillFramework(@RequestBody JobPosting jobPost) throws CustomException {
		log.info("INSIDE :::::  fetchSkillFramework");
		log.info(new JSONObject(jobPost));
		return ResponseEntity.ok(jobPostingService.fetchSkillFramework(jobPost));
	}

	@PostMapping(path = "/SaveJobInternship")
	public ResponseEntity<Object> SaveJobInternship(@RequestBody JobPosting jobPost) throws CustomException {
		log.info("INSIDE :::::  SaveJobInternship");
		log.info(new JSONObject(jobPost));
		return ResponseEntity.ok(jobPostingService.saveJobPostInternship(jobPost));
	}

	@PostMapping(path = "/searchCandidates")
	public ResponseEntity<Object> searchCandidates(@RequestBody String userid) throws CustomException {
		log.info("INSIDE :::::  searchCandidates");
		return ResponseEntity.ok(jobPostingService.searchCandidates(userid));
	}

	@PostMapping(path = "/saveJobPlan")
	public ResponseEntity<Object> saveJobPlan(@RequestBody JobPlan jobPlan) throws CustomException {
		log.info("INSIDE :::::  saveJobPlan");
		return ResponseEntity.ok(jobPostingService.saveJobPlan(jobPlan));
	}
	
	@PostMapping(path = "/employerDownloadResume")
	public ResponseEntity<Object> employerDownloadResume(@RequestBody JobPosting jobPlan) throws CustomException {
		log.info("INSIDE :::::  saveJobPlan");
		return ResponseEntity.ok(jobPostingService.employerDownloadResume(jobPlan));
	}
}
