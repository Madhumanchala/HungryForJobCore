package com.comunus.hungryForJobCore.service.employeerService;

import java.util.List;

import com.comunus.hungryForJobCore.employeer.Model.EmployerSignup;
import com.comunus.hungryForJobCore.employeer.Model.IndustryResponse;
import com.comunus.hungryForJobCore.employeer.Model.PricingDetails;
import com.comunus.hungryForJobCore.employeer.Model.Signin;
import com.comunus.hungryForJobCore.exception.CustomException;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.ServiceResponseWrapperModel;



public interface SignupEmployeerService {
	
	public Object checkExistedEmail(EmployerSignup employerSignup);
	
	public Object validateOtp(EmployerSignup employerSignup);
	
	public Object saveCompanydata(EmployerSignup employerSignup);
	
	public ServiceResponseWrapperModel<List<IndustryResponse>> getAllIndustries() throws CustomException;
	
	public ServiceResponseWrapperModel<IndustryResponse> SaveIndustry(IndustryResponse industryResponse) throws CustomException;
	
	public ServiceResponseWrapperModel<List<PricingDetails>> getAllPriceDetails() throws CustomException;
	
	public ServiceResponseWrapperModel<ResponseModel> expireOtp(Signin employerSignin);
	




}
