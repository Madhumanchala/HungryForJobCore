package com.comunus.hungryForJobCore.controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.service.SignUpService;

/*import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.CareerDetails;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.service.SignUpService;*/

import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
public class SignUpController {

	@Autowired
	private SignUpService signUpServiceImpl;

	@PostMapping(path = "/ExistedEmail")
	public ResponseEntity<Object> existedEmail(@RequestBody SignUp signup) throws CustomException {
		log.info("ExistedEmail");
		log.info(new JSONObject(signup));
		return ResponseEntity.ok(signUpServiceImpl.checkExistedEmail(signup));
	}
	
	@PostMapping(path = "/resendotpcandidate")
	public ResponseEntity<Object> resendotpcandidate(@RequestBody SignUp signup) throws CustomException {
		log.info(new JSONObject(signup));
		return ResponseEntity.ok(signUpServiceImpl.resendotpcandidate(signup));
	}

	@PostMapping(path = "/ValidateOtp")
	public ResponseEntity<Object> validateOtp(@RequestBody SignUp signup) throws CustomException {
		log.info("ValidateOtp");
		log.info(new JSONObject(signup));
		return ResponseEntity.ok(signUpServiceImpl.validateOtp(signup));
	}
	
	 @PostMapping(path = "/candiateRegister") 
	  public ResponseEntity<Object> candiateRegister(@RequestBody SignUp signup) throws CustomException 
	  { 
		  log.info("candiateRegister");
		  log.info(new JSONObject(signup));
		  return ResponseEntity.ok(signUpServiceImpl.candiateRegister(signup)); 
	  }
	 
	 @PostMapping(path = "/registerExperience") 
	  public ResponseEntity<Object> candiateExperience() throws CustomException 
	  { 
		  log.info("candiate Experience");
		  return ResponseEntity.ok(signUpServiceImpl.candiateExperience()); 
	  }
	  
	  @PostMapping(path = "/candiateExperienceRegistered") 
	  public ResponseEntity<Object> candiateExperienceRegistered(@RequestBody CareerDetails carrer) throws CustomException 
	  { 
		  log.info("candiateExperienceRegistered");
		  return ResponseEntity.ok(signUpServiceImpl.candiateExperienceRegistered(carrer)); 
	  }
	  
	  @PostMapping(path = "/saveEmployeementDetails") 
	  public ResponseEntity<Object> SaveEmployeementDetails(@RequestBody CareerDetails carrer) throws CustomException 
	  { 
		  log.info("saveEmployeementDetails");
		  return ResponseEntity.ok(signUpServiceImpl.SaveEmployeementDetails(carrer)); 
	  }
	  
	  @PostMapping(path = "/education") 
	  public ResponseEntity<Object> education(@RequestBody String candidateId) throws CustomException 
	  { 
		  log.info("education");
		  return ResponseEntity.ok(signUpServiceImpl.education(candidateId)); 
	  }
	  
	  @PostMapping(path = "/getCourseDetails") 
	  public ResponseEntity<Object> getCourseDetails(@RequestBody CareerDetails carrer) throws CustomException 
	  { 
		  log.info("getCourseDetails");
		  return ResponseEntity.ok(signUpServiceImpl.getCourseDetails(carrer)); 
	  }
	  
	  @PostMapping(path = "/saveEducationDetails") 
	  public ResponseEntity<Object> saveEducationDetails(@RequestBody CareerDetails carrer) throws CustomException 
	  { 
		  log.info("saveEducationDetails ");
		  return ResponseEntity.ok(signUpServiceImpl.saveEducationDetails(carrer)); 
	  }
	  
	  @PostMapping(path = "/saveLastStep") 
	  public ResponseEntity<Object> saveLastStep(@RequestBody SignUp signup) throws CustomException 
	  { 
		  log.info("saveLastStep ");
		  return ResponseEntity.ok(signUpServiceImpl.saveLastStep(signup)); 
	  }
	  
	  @PostMapping(path = "/lastStep") 
	  public ResponseEntity<Object> lastStep(@RequestBody CareerDetails career) throws CustomException 
	  { 
		  log.info("lastStep");
		  return ResponseEntity.ok(signUpServiceImpl.lastStep(career)); 
	  }
	  @PostMapping(path = "/getEmploymentDetails") 
	  public ResponseEntity<Object> getEmploymentDetails(@RequestBody String candidateId) throws CustomException 
	  { 
		  log.info("getEmploymentDetails");
		  return ResponseEntity.ok(signUpServiceImpl.getEmploymentDetails(candidateId)); 
	  }
	  @PostMapping(path = "/fetchCompanyDetails") 
	  public ResponseEntity<Object> fetchCompanyDetails() throws CustomException 
	  { 
		  log.info("fetchCompanyDetails");
		  return ResponseEntity.ok(signUpServiceImpl.fetchCompanyDetails()); 
	  }
	  @PostMapping(path = "/addNewCompany") 
	  public ResponseEntity<Object> addNewCompany(@RequestBody SignUp signup) throws CustomException 
	  { 
		  log.info("addNewCompany");
		  return ResponseEntity.ok(signUpServiceImpl.addNewCompany(signup)); 
	  }

}
