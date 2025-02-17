package com.comunus.hungryForJobCore.service.employeerService;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface DashboardService {

	ServiceResponseWrapperModel<companyProfiledetails> companyprofile(companyProfiledetails companyProfileDetails);

}
