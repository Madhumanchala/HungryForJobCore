package com.comunus.hungryForJobCore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.EducationDetails;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.service.CandidateServieImpl;

/*import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.CareerDetails;
import com.comunus.hungryForJobsCore.model.EducationDetails;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.service.CandidateServieImpl;*/

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class CandidateController {
	
	@Autowired
	CandidateServieImpl candidateServieImpl;
	
	 @PostMapping(path = "/candiateDashboard") 
	  public ResponseEntity<Object> candidateDashboard(@RequestBody CareerDetails career) throws CustomException 
	  { 
		  log.info("candiateDashboard");
		  return ResponseEntity.ok(candidateServieImpl.candiateDashboard(career)); 
	  }
	 
	  @PostMapping(path="/candidateDashboardViewDetails")
	  public ResponseEntity<Object> candidateViewDetails(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate candidateDashboardViewDetails ");
		  return ResponseEntity.ok(candidateServieImpl.candiateDashboardViewDetails(career));
	  }
	  
	  @PostMapping(path="/appliedJob")
	  public ResponseEntity<Object> appliedJob(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate appliedJob ");
		  return ResponseEntity.ok(candidateServieImpl.appliedJob(career));
	  }
	  
	  @PostMapping(path="/myProfile")
	  public ResponseEntity<Object> myProfile(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate myProfile ");
		  return ResponseEntity.ok(candidateServieImpl.myProfile(career));
	  }
	  
	  @PostMapping(path="/getCity")
	  public ResponseEntity<Object> getCities(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate getCities ");
		  return ResponseEntity.ok(candidateServieImpl.getCity(career));
	  }
	  
	  @PostMapping(path="/getEducationByCandidateId")
	  public ResponseEntity<Object> getEducationByCandidateId(@RequestBody EducationDetails education) 
	  {
		  log.info("candidate getEducationByCandidateId  ");
		  return ResponseEntity.ok(candidateServieImpl.getEducationByCandidateId(education));
	  }
	  
	  @PostMapping(path="/updateEducationDetails")
	  public ResponseEntity<Object> updateEducationDetails(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate updateEducationDetails  ");
		  return ResponseEntity.ok(candidateServieImpl.updateEducationDetails(career));
	  }
	  
	  @PostMapping(path="/updatePersonalDetails")
	  public ResponseEntity<Object> updatePersonalDetails(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate updatePersonalDetails  ");
		  return ResponseEntity.ok(candidateServieImpl.updatePersonalDetails(career));
	  }
	  
	  @PostMapping(path="/addSkills")
	  public ResponseEntity<Object> addSkills(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate addSkills  ");
		  return ResponseEntity.ok(candidateServieImpl.addSkills(career));
	  }
	  
	  @PostMapping(path="/updateSkills")
	  public ResponseEntity<Object> updateSkills(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate updateSkills  ");
		  return ResponseEntity.ok(candidateServieImpl.updateSkills(career));
	  }
	  
	  @PostMapping(path="/updateEmploymentDetails")
	  public ResponseEntity<Object> updateEmploymentDetails(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate updateEmploymentDetails  ");
		  return ResponseEntity.ok(candidateServieImpl.updateEmploymentDetails(career));
	  }
	  
	  @PostMapping(path="/getAppliedJob")
	  public ResponseEntity<Object> getAppliedJob(@RequestBody CareerDetails career) 
	  {
		  log.info("candidate updateEmploymentDetails  ");
		  return ResponseEntity.ok(candidateServieImpl.getAppliedJob(career));
	  }
	  @PostMapping(path = "/downloadResume") 
	  public ResponseEntity<Object> downloadResume(@RequestBody CareerDetails career) throws CustomException 
	  { 
		  log.info("downloadResume");
		  return ResponseEntity.ok(candidateServieImpl.downloadResume(career)); 
	  }
	  @PostMapping(path = "/updateCv") 
	  public ResponseEntity<Object> updateCv(@RequestBody SignUp sign) throws CustomException 
	  { 
		  log.info("downloadResume");
		  return ResponseEntity.ok(candidateServieImpl.updateCv(sign)); 
	  }
	  @PostMapping(path = "/imageUpload") 
	  public ResponseEntity<Object> imageUpload(@RequestBody SignUp sign) throws CustomException 
	  { 
		  log.info("imageUpload");
		  return ResponseEntity.ok(candidateServieImpl.imageUpload(sign)); 
	  }
	  @PostMapping(path = "/updateCarrerDetails") 
	  public ResponseEntity<Object> updateCarrerDetails(@RequestBody CareerDetails career) throws CustomException 
	  { 
		  log.info("updateCarrerDetails");
		  return ResponseEntity.ok(candidateServieImpl.updateCarrerDetails(career)); 
	  }
	  
	  @PostMapping(path = "/getCandidateById") 
	  public ResponseEntity<Object> GetCandidateById(@RequestBody CareerDetails details) throws CustomException 
	  { 
		  log.info("GetCandidateById");
		  return ResponseEntity.ok(candidateServieImpl.myProfile(details));
	  }
	  
//	  @PostMapping(path="/empaddCandidates")
//	  public ResponseEntity<Object> empaddCandidates(@RequestBody String career) 
//	  {
//		  log.info("empaddCandidates myProfile ");
//		  return ResponseEntity.ok(candidateServieImpl.myProfile(career));
//	  }
	  
	  @PostMapping(path="/fetchFieldDetails")
	  public ResponseEntity<Object> fetchFieldDetails(@RequestBody ResponseModel responseModel) 
	  {
		  log.info("fetchFieldDetails");
		  return ResponseEntity.ok(candidateServieImpl.fetchFieldDetails(responseModel));
	  }
	  
	  @PostMapping(path="/recruiterUpdatesCandidate")
	  public ResponseEntity<Object> recruiterUpdatesCandidate(@RequestBody CareerDetails career) 
	  {
		  log.info("recruiterUpdatesCandidate");
		  return ResponseEntity.ok(candidateServieImpl.recruiterUpdatesCandidate(career));
	  }
	  
	  @PostMapping(path="/recruiterAddsCandidate")
	  public ResponseEntity<Object> recruiterAddsCandidate(@RequestBody CareerDetails career) 
	  {
		  log.info("recruiterUpdatesCandidate");
		  return ResponseEntity.ok(candidateServieImpl.recruiterAddsCandidate(career));
	  }
}
