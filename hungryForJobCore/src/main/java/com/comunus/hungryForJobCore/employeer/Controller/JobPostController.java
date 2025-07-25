package com.comunus.hungryForJobCore.employeer.Controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.JobPosting;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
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
	public ResponseEntity<Object> jobPost(@RequestBody JobPosting jobPost) throws CustomException {
		log.info("INSIDE :::::  jobPost");
		return ResponseEntity.ok(jobPostingService.jobPost(jobPost));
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
	public ResponseEntity<Object> searchCandidates(@RequestBody companyProfiledetails companyProfiledetails)
			throws CustomException {
		log.info("INSIDE :::::  searchCandidates");
		return ResponseEntity.ok(jobPostingService.searchCandidates(companyProfiledetails));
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

	@PostMapping(path = "/managejobpost")
	public ResponseEntity<Object> managejobpost(@RequestBody JobPosting jobpost) throws CustomException {
		log.info("INSIDE :::::  managejobpost");
		return ResponseEntity.ok(jobPostingService.managejobpost(jobpost));
	}

	@PostMapping(path = "/editjobpost")
	public ResponseEntity<Object> editjobpost(@RequestBody JobPosting jobpost) {
		log.info("INSIDE :::::  editjobpost");
		return ResponseEntity.ok(jobPostingService.editjobpost(jobpost));
	}

	@PostMapping(path = "/updatejobpost")
	public ResponseEntity<Object> updatejobost(@RequestBody JobPosting jobpost) {
		log.info("INSIDE :::::  updatejobost");
		return ResponseEntity.ok(jobPostingService.updatejobost(jobpost));
	}

	@PostMapping(path = "/jobpostview")
	public ResponseEntity<Object> managejobpostview(@RequestBody JobPosting jobpost) {
		log.info("INSIDE :::::  managejobpostview");
		return ResponseEntity.ok(jobPostingService.managejobpostview(jobpost));
	}

	@PostMapping("/changeCandidateStatusjob")
	public ResponseEntity<Object> changeCandidateStatusjob(@RequestBody JobPosting jobpost) {
		log.info("INSIDE :::::  managejobpostview");
		return ResponseEntity.ok(jobPostingService.changeCandidateStatusjob(jobpost));
	}

	@PostMapping("/managejobinfo")
	public ResponseEntity<Object> managejobinfo(@RequestBody JobPosting jobpost) {
		log.info("INSIDE :::::  managejobinfo");
		return ResponseEntity.ok(jobPostingService.managejobinfo(jobpost));
	}
	
	@PostMapping(path = "/editinternshippost")
	public ResponseEntity<Object> editinternshippost(@RequestBody JobPosting jobpost) {
		log.info("INSIDE :::::  editjobpost");
		return ResponseEntity.ok(jobPostingService.editinternshippost(jobpost));
	}

}
