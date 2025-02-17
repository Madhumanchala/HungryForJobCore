package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.Signin;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.service.employeerService.SignupEmployeerServiceimpl;

/*import com.comunus.hungryForJobsCore.employeer.Model.EmployerSignup;
import com.comunus.hungryForJobsCore.employeer.Model.Signin;
import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.service.employeerService.SignupEmployeerServiceimpl;*/

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class SignInController {
	
	
	@Autowired
	SignupEmployeerServiceimpl signupServiceimpl;
	
//	@Autowired
//	JobService jobService;
	
	@PostMapping(path = "/loginCheck")
	public ResponseEntity<Object> loginCheck(@RequestBody Signin employerSignin) throws CustomException {
		log.info("INSIDE :::::  ExistedEmail");
		return ResponseEntity.ok(signupServiceimpl.checkLogin(employerSignin.getEmail(), employerSignin.getPassword()));
	}
	
	@PostMapping("/expireOtp")
	public ResponseEntity<Object> expireOtp(@RequestBody Signin employerSignin) throws CustomException {
		log.info("INSIDE :::::  expireOtp");
		return ResponseEntity.ok(signupServiceimpl.expireOtp(employerSignin));
	}
}
