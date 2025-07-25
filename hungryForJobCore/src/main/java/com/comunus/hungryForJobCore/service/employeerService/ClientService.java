package com.comunus.hungryForJobCore.service.employeerService;

import java.util.List;

import com.comunus.hungryForJobCore.employeer.Model.SearchResp;
import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface ClientService {

	public ServiceResponseWrapperModel<List<companyProfiledetails>> addClient(companyProfiledetails companyProfiledetails);

	public ServiceResponseWrapperModel<List<companyProfiledetails>> clientDetails(
			companyProfiledetails companyProfileDetails);
}
