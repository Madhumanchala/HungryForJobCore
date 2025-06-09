package com.comunus.hungryForJobCore.service;

import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.SignUp;

public interface SignUpService {

	public Object checkExistedEmail(SignUp signup);

	public Object validateOtp(SignUp signup);

	public Object candiateRegister(SignUp signup);

	public Object candiateExperience();

	public Object candiateExperienceRegistered(CareerDetails carrer);

	public Object SaveEmployeementDetails(CareerDetails carrer);

	public Object education(String candidateId);

	public Object getCourseDetails(CareerDetails carrer);

	public Object saveEducationDetails(CareerDetails carrer);

	public Object saveLastStep(SignUp signup);

	public Object lastStep(CareerDetails career);

	public Object getEmploymentDetails(String candidateId);

	public Object fetchCompanyDetails();

	public Object addNewCompany(SignUp signup);

	public Object resendotpcandidate(SignUp signup);

}
