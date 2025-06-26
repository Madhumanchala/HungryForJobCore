package com.comunus.hungryForJobCore.controller;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;

import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
/*import com.comunus.hungryForJobsCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.security.jwt.JwtTokenUtil;
import com.comunus.hungryForJobsCore.security.model.JwtResponse;
import com.comunus.hungryForJobsCore.security.model.LoginRequest;
import com.comunus.hungryForJobsCore.security.services.UserDetailsImpl;
import com.comunus.hungryForJobsCore.service.LoginService;
import com.comunus.hungryForJobsCore.service.SignUpService;*/

import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.security.jwt.JwtTokenUtil;
import com.comunus.hungryForJobCore.security.model.JwtResponse;
import com.comunus.hungryForJobCore.security.model.LoginRequest;
import com.comunus.hungryForJobCore.security.model.User;
import com.comunus.hungryForJobCore.security.services.UserDetailsImpl;
import com.comunus.hungryForJobCore.service.LoginService;
import com.comunus.hungryForJobCore.service.SignUpService;
import com.comunus.hungryForJobCore.service.employeerService.SignupEmployeerServiceimpl;

import io.swagger.annotations.ApiOperation;
import lombok.extern.log4j.Log4j2;

@Log4j2
@RestController
public class LoginController {

	@Autowired
	private JwtTokenUtil jwtTokenUtil;

	@Autowired
	private AuthenticationManager authenticationManager;

	@Autowired
	private LoginService loginService;

	@Autowired
	private SignupEmployeerServiceimpl signUpServiceImpl;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@PostMapping(path = "/login")
	@ApiOperation(value = "Login API")
	public ResponseEntity<Object> login(@RequestBody LoginRequest authenticationRequest,
			HttpServletResponse headerResponse, HttpSession session) throws Exception {
		log.info("@@@@@@ LOGIN REQUEST STARTS @@@@@@@@");
		UsernamePasswordAuthenticationToken authObj = new UsernamePasswordAuthenticationToken(
				authenticationRequest.getUsername(), authenticationRequest.getPassword());
		authObj.setDetails(authenticationRequest);
		session.setAttribute("roletype", authenticationRequest.getRoleType());
		Authentication authentication = authenticationManager.authenticate(authObj);

		UserDetailsImpl users = (UserDetailsImpl) authentication.getPrincipal();

		String companyId = users.getCompanyId();
		//String username = users.getUsername();

		String value = session.getAttribute("updatevalue") != null ? session.getAttribute("updatevalue").toString()
				: null;
		if (value == null && authenticationRequest.getRoleType().equals("candidate")) {
			String sql = "update hfj_candidate_user_master set last_login=? where candidate_email=?";
			jdbcTemplate.update(sql, Timestamp.valueOf(LocalDateTime.now()), authenticationRequest.getUsername());
		}
		log.info("@ USER AUTHENTICATED @");
		log.info(authentication.getDetails());
		log.info(authentication.getPrincipal());
		UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
		SecurityContextHolder.getContext().setAuthentication(authentication);
		// generate token after authentication
		final String token = jwtTokenUtil.generateJwtToken(authentication);
		log.info("@@@@@@ LOGIN REQUEST ENDS @@@@@@@@");
		String planstatus = null;
		String flag = null;
		String newemployer = "0";

		if (authenticationRequest.getRoleType().equals("employer")) {
			flag = session.getAttribute("querytype").toString();
			planstatus = signUpServiceImpl.checkplanStatus(userDetails.getId().toString(), flag);
			if (planstatus.equals("1")) {
				newemployer = signUpServiceImpl.checkNewemployee(userDetails.getId());
			}

		}
		return new ResponseEntity<>(
				new ServiceResponseWrapperModel<>(
						new JwtResponse(token, userDetails.getId(), planstatus, flag, newemployer, companyId)),
				HttpStatus.OK);
	}

	@PostMapping(path = "/login/forgotPassVerifyEmail")
	@ApiOperation(value = "Verify Email API")
	public ResponseEntity<Object> forgotPassVerifyEmail(@RequestBody SignUp signUp) throws Exception {
		log.info("@@@@@@ forgotPassVerifyEmail STARTS @@@@@@@@");
		log.info("@@ email @@ :" + signUp.getEmailInput());
		return ResponseEntity.ok(loginService.verifyEmailOnForgotPassword(signUp));

	}

	@PostMapping(path = "/login/forgotPassVerifyOtp")
	@ApiOperation(value = "Verify Email API")
	public ResponseEntity<Object> forgotPassVerifyOtp(@RequestBody SignUp signUp) throws Exception {
		log.info("@@@@@@ forgotPassVerifyOtp STARTS @@@@@@@@");
		log.info("@@ email @@ :" + signUp.getEmailInput());
		return ResponseEntity.ok(loginService.verifyOTPOnForgotPassword(signUp));

	}

	@PostMapping(path = "/login/forgotPassChangePassword")
	@ApiOperation(value = "Verify Email API")
	public ResponseEntity<Object> forgotPassChangePassword(@RequestBody LoginRequest loginRequest) throws Exception {
		log.info("@@@@@@ forgotPassChangePassword STARTS @@@@@@@@");
		log.info("@@ email @@ :" + loginRequest.getUsername());
		return ResponseEntity.ok(loginService.forgotPassChangePassword(loginRequest));

	}

	@PostMapping("/test")
	public String test(@RequestBody String body) {
		log.info("@@@@@Body :" + body);
		return body;
	}

}
