package com.comunus.hungryForJobCore.service.employeerService;

import org.springframework.stereotype.Service;

import com.comunus.hungryForJobCore.employeer.Model.DeductionPoints;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.SearchRequest;
import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.managesearchmodel;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.DropDown;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;


@Service
public interface SearchService {
	
	public ServiceResponseWrapperModel<SearchResp> searchCandidate(SearchReq serchReq) throws CustomException;

	public ServiceResponseWrapperModel<SearchResp> saveSearch(SearchReq serchReq);

	public ServiceResponseWrapperModel<SearchResp> createFolder(SearchReq serchReq);

	public ServiceResponseWrapperModel<SearchResp> fetchFolderDetails(SearchReq serchReq);

	public ServiceResponseWrapperModel<SearchResp> addExistingFolder(SearchReq serchReq);

	public ServiceResponseWrapperModel<SearchResp> clickDeduct(DeductionPoints deduct);
	
	public ServiceResponseWrapperModel<SearchReq> searchByEmail(SearchRequest data);

	public ServiceResponseWrapperModel<SearchResp> managesearchdetails(managesearchmodel saveSearchmodel);

	public ServiceResponseWrapperModel<ResponseModel> updatesavesearchdetails(managesearchmodel managesearchdetails);

	public ServiceResponseWrapperModel<ResponseModel> addComments(SearchReq searchreq);

	public ServiceResponseWrapperModel<ResponseModel> checkPoints(SearchReq searchreq);



}
