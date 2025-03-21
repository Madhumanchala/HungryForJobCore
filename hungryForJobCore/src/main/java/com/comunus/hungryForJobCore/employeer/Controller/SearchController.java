package com.comunus.hungryForJobCore.employeer.Controller;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.DeductionPoints;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.SearchRequest;
import com.comunus.hungryForJobCore.employeer.Model.managesearchmodel;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.service.employeerService.SearchService;

/*import com.comunus.hungryForJobsCore.employeer.Model.DeductionPoints;
import com.comunus.hungryForJobsCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobsCore.employeer.Model.SearchRequest;
import com.comunus.hungryForJobsCore.exception.CustomException;
import com.comunus.hungryForJobsCore.service.employeerService.SearchService;*/

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class SearchController {
	
	@Autowired
	SearchService searchService;
	
	@PostMapping(path = "/resultSearchCandidates")
	public ResponseEntity<Object> serchCandidate(@RequestBody SearchReq serchReq) throws CustomException {
		log.info("Inside Serch Candidate Controller method");
		log.info(new JSONObject(serchReq));
		return ResponseEntity.ok(searchService.searchCandidate(serchReq));
	}
	
	@PostMapping(path = "/saveSearch")
	public ResponseEntity<Object> saveSearch(@RequestBody SearchReq serchReq) throws CustomException {
		log.info("Inside saveSearch method");
		return ResponseEntity.ok(searchService.saveSearch(serchReq));
	}
	
	@PostMapping(path = "/createFolder")
	public ResponseEntity<Object> createFolder(@RequestBody SearchReq serchReq) throws CustomException {
		log.info("Inside createFolder");
		return ResponseEntity.ok(searchService.createFolder(serchReq));
	}
	
	@PostMapping(path = "/fetchFolderDetails")
	public ResponseEntity<Object> fetchFolderDetails(@RequestBody SearchReq serchReq) throws CustomException {
		log.info("Inside fetchFolderDetails");
		return ResponseEntity.ok(searchService.fetchFolderDetails(serchReq));
	}
	
	@PostMapping(path = "/addExistingFolder")
	public ResponseEntity<Object> addExistingFolder(@RequestBody SearchReq serchReq) throws CustomException {
		log.info("Inside addExistingFolder");
		return ResponseEntity.ok(searchService.addExistingFolder(serchReq));
	}
	
	@PostMapping(path = "/deductPoints")
	public ResponseEntity<Object> clickDeduct(@RequestBody DeductionPoints deduct) throws CustomException {
		log.info("Inside deductPoints");
		return ResponseEntity.ok(searchService.clickDeduct(deduct));
	}
	// sharjrukh
	@PostMapping(path = "/searchEmail")
	public ResponseEntity<Object> searchEmail(@RequestBody SearchRequest data) throws CustomException {
		log.info("Inside searchEmail");
		return ResponseEntity.ok(searchService.searchByEmail(data));
	}
	// sharjrukh

	@PostMapping("/managesearchdetails")
	public ResponseEntity<Object> managesearchdetails(@RequestBody managesearchmodel managesearchdetails) throws CustomException
	{
		log.info("inside managesearchdetails");
		return ResponseEntity.ok(searchService.managesearchdetails(managesearchdetails));
	}
	
	@PostMapping("/updatesavesearchdetails")
	public ResponseEntity<Object> updatesavesearchdetails(@RequestBody managesearchmodel managesearchdetails) throws CustomException
	{
		log.info("inside updatesavesearchdetails");
		return ResponseEntity.ok(searchService.updatesavesearchdetails(managesearchdetails));
	}
	
	@PostMapping("/addcomments")
	public ResponseEntity<Object> addcomments(@RequestBody SearchReq searchreq)
	{
		log.info("inside addcomments");
		return ResponseEntity.ok(searchService.addComments(searchreq));
	}
	
	@PostMapping("/checkpoints")
	public ResponseEntity<Object> checkPoints(@RequestBody SearchReq searchreq)
	{
		log.info("inside check points ");
		return ResponseEntity.ok(searchService.checkPoints(searchreq));
	}
}
