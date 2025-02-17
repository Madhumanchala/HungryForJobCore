package com.comunus.hungryForJobCore.employeer.Controller;

import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.EmployerSignup;
import com.comunus.hungryForJobCore.employeer.Model.IndustryResponse;
import com.comunus.hungryForJobCore.employeer.Model.Signin;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.service.employeerService.SignupEmployeerServiceimpl;

/*import com.comunus.hungryForJobsCore.employeer.Model.EmployerSignup;
import com.comunus.hungryForJobsCore.employeer.Model.IndustryResponse;
import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.service.employeerService.SignupEmployeerServiceimpl;*/

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class SignupEmployerController {
	
	@Autowired
	SignupEmployeerServiceimpl signupServiceimpl;
	
//	@Autowired
//	JobService jobService;
	
	@PostMapping(path = "/saveEmployer")
	public ResponseEntity<Object> existedEmail(@RequestBody EmployerSignup employerSignup) throws CustomException {
		log.info("INSIDE :::::  ExistedEmail");
		log.info(new JSONObject(employerSignup));
		return ResponseEntity.ok(signupServiceimpl.checkExistedEmail(employerSignup));
	}
	
	@PostMapping(path = "/EmployerValidateOtp")
	public ResponseEntity<Object> employerValidateOtp(@RequestBody EmployerSignup employerSignup) throws CustomException {
		log.info("ValidateOtp");
		log.info(new JSONObject(employerSignup));
		return ResponseEntity.ok(signupServiceimpl.validateOtp(employerSignup));
	}
	
	@PostMapping(path = "/SaveCompanydetails")
	public ResponseEntity<Object> SaveCompanydetails(@RequestBody EmployerSignup employerSignup) throws CustomException {
		log.info(" INSIDE SaveCompanydetails");
		log.info(new JSONObject(employerSignup));
		return ResponseEntity.ok(signupServiceimpl.saveCompanydata(employerSignup));
	}
	
	@PostMapping(path = "/getAllIndustries")
	public ResponseEntity<Object> getAllDepartments() throws CustomException {
		return ResponseEntity.ok(signupServiceimpl.getAllIndustries());
	}

	@PostMapping(path = "/saveIndustryDetails")
	public ResponseEntity<Object> saveIndustryDetails(@RequestBody IndustryResponse industryResponse) throws CustomException {
		log.info(new JSONObject(industryResponse));
		return ResponseEntity.ok(signupServiceimpl.SaveIndustry(industryResponse));
	}

	@PostMapping(path = "/getAllPriceData")
	public ResponseEntity<Object> getAllPriceData() throws CustomException {
		log.info("Inside getAllPriceDetails Method");
		return ResponseEntity.ok(signupServiceimpl.getAllPriceDetails());
	}
	
	@PostMapping(path="/fetchMenu")
	public ResponseEntity<Object> getAllMenu() throws CustomException {
		log.info("Inside getAllMenu Method");
		return ResponseEntity.ok(signupServiceimpl.getAllMenu());
	}
	
	@PostMapping("/planDetails")
	public ResponseEntity<Object> planDetails(@RequestBody SignUp signin) throws CustomException
	{
		log.info("Inside planDetails Method ==== ");
		return ResponseEntity.ok(signupServiceimpl.getplanDetails(signin));
	}
	
	
	

}
