package com.comunus.hungryForJobCore.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.SignUp;
import com.comunus.hungryForJobCore.service.indexService;

/*import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.model.SignUp;
import com.comunus.hungryForJobsCore.service.indexService;*/

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class indexController {

	@Autowired
	indexService indexserviceimpl;
	
	@PostMapping(path = "/searchedJob")
	public ResponseEntity<Object> existedEmail(@RequestBody SignUp signup) throws CustomException {
		log.info("searchedJob");
		return ResponseEntity.ok(indexserviceimpl.searchjob(signup));
	}
	
	@PostMapping(path = "/index")
	public ResponseEntity<Object> index() throws CustomException {
		log.info("searchedJob");
		return ResponseEntity.ok(indexserviceimpl.index());
	}
}
