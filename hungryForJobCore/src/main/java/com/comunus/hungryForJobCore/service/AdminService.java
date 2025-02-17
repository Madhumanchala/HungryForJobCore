package com.comunus.hungryForJobCore.service;

import com.comunus.hungryForJobCore.model.AdminModel;

public interface AdminService {

	Object getbusinessUsersDetails();
	Object UpdatePlanStatus(AdminModel companyplanDetails);
	Object getRegisterCompanyDetails();
	Object getVerificationPendingDetails();


	
}
