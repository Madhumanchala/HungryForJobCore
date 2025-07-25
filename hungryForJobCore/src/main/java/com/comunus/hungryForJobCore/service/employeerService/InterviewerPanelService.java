package com.comunus.hungryForJobCore.service.employeerService;

import java.util.List;

import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface InterviewerPanelService {

	public ServiceResponseWrapperModel<SearchResp> addNewInterviewer(companyProfiledetails companyProfiledetails);

	public ServiceResponseWrapperModel<List<companyProfiledetails>> interviewerDetails(
			companyProfiledetails companyProfileDetails);

	public ServiceResponseWrapperModel<ResponseModel>  interviewerHistory(companyProfiledetails companyProfiledetails);
}
