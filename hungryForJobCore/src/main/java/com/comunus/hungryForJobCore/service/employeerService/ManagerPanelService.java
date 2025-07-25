package com.comunus.hungryForJobCore.service.employeerService;

import java.util.List;

import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface ManagerPanelService {

	public ServiceResponseWrapperModel<SearchResp> addNewManager(companyProfiledetails companyProfiledetails);

	public ServiceResponseWrapperModel<List<companyProfiledetails>> managerDetails(
			companyProfiledetails companyProfileDetails);
}
