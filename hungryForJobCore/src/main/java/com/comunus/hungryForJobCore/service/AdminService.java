package com.comunus.hungryForJobCore.service;

import com.comunus.hungryForJobCore.model.AdminModel;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface AdminService {

	public ServiceResponseWrapperModel<ResponseModel> updateplanpriority(Dashboard dash);
	public ServiceResponseWrapperModel<ResponseModel> UpdatePlanStatus(AdminModel companyplanDetails);
	public ServiceResponseWrapperModel<ResponseModel> registerPlanDetails(Dashboard dash);
	public ServiceResponseWrapperModel<ResponseModel> adminpricingplandetails(AdminModel admin);
	public ServiceResponseWrapperModel<ResponseModel> getListOfCompanyDetails(AdminModel admin);
	public ServiceResponseWrapperModel<ResponseModel> updateplandetails(Dashboard dash);

}
