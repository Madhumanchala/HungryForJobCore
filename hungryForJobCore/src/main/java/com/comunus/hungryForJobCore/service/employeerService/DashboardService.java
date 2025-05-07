package com.comunus.hungryForJobCore.service.employeerService;

import com.comunus.hungryForJobCore.employeer.Model.companyProfiledetails;
import com.comunus.hungryForJobCore.model.Dashboard;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;

public interface DashboardService {

	ServiceResponseWrapperModel<companyProfiledetails> companyprofile(companyProfiledetails companyProfileDetails);

	ServiceResponseWrapperModel<ResponseModel> companydashboard(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> createusers(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> manageusers(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> newpassword(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> mySubscription(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> updategstnumber(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> renewalPlan(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> updatePlanDetails(Dashboard dashboard);

	ServiceResponseWrapperModel<ResponseModel> dashboardjobdetails(Dashboard dashboard);

}
