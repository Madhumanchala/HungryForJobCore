package com.comunus.hungryForJobCore.employeer.Controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.comunus.hungryForJobCore.employeer.Model.FolderDetails;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.service.employeerService.FolderEmployerService;

import lombok.extern.log4j.Log4j2;

@RestController
@Log4j2
public class FolderController {

	@Autowired
	FolderEmployerService folderservice;
	
	
	
	@PostMapping(path="/folderCandidatesDetails")
	public ResponseEntity<Object> fetchFolderDetails(@RequestBody FolderDetails folderdetails)
	{
		log.info("backend controller called  folderCandidatesDetails  ===");
		return ResponseEntity.ok(folderservice.folderCandidatesDetails(folderdetails));
	}
	
	@PostMapping(path="/getCandidatesDeailsInFolder")
	public ResponseEntity<Object> getCandidatesDeailsInFolder(@RequestBody FolderDetails folderdetails)
	{
		log.info("backend controller called  getCandidatesDeailsInFolder  ===");
		return ResponseEntity.ok(folderservice.getCandidatesDeailsInFolder(folderdetails));
	}
	
	@PostMapping(path="/deletefolder")
	public ResponseEntity<Object> deletefolder(@RequestBody SearchReq searchreq)
	{
		log.info("backend controller called  getCandidatesDeailsInFolder  ===");
		return ResponseEntity.ok(folderservice.deletefolder(searchreq));
	}
}
