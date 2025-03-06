package com.comunus.hungryForJobCore.employeer.Model;

import java.util.List;

import com.comunus.hungryForJobCore.model.ResponseModel;

import lombok.Data;

@Data
public class SearchResp {

	
	private List<SearchReq> resultSearch;
	private ResponseModel responseModel;
	private List<SearchReq> folderDetails;
	private List<managesearchmodel> manageSearchDetails;
}
