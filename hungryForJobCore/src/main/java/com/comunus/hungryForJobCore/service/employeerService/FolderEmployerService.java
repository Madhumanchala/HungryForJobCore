package com.comunus.hungryForJobCore.service.employeerService;

import com.comunus.hungryForJobCore.employeer.Model.FolderDetails;
import com.comunus.hungryForJobCore.employeer.Model.SearchReq;
import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface FolderEmployerService {

	public ServiceResponseWrapperModel<ResponseModel> folderCandidatesDetails(FolderDetails folderdetails);

	public ServiceResponseWrapperModel<ResponseModel> getCandidatesDeailsInFolder(FolderDetails folderdetails);

	public ServiceResponseWrapperModel<SearchResp> deletefolder(SearchReq searchreq);

}
