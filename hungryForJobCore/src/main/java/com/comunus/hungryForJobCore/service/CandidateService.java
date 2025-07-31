package com.comunus.hungryForJobCore.service;

import com.comunus.hungryForJobCore.model.CareerDetails;
import com.comunus.hungryForJobCore.model.EducationDetails;
import com.comunus.hungryForJobCore.model.ResponseModel;
import com.comunus.hungryForJobCore.model.SignUp;

public interface CandidateService {

	public Object candiateDashboard(CareerDetails carrer);

	public Object candiateDashboardViewDetails(CareerDetails career);

	public Object appliedJob(CareerDetails career);

	public Object myProfile(CareerDetails career);

	public Object getCity(CareerDetails career);

	public Object getEducationByCandidateId(EducationDetails education);

	public Object updateEducationDetails(CareerDetails career);

	public Object updatePersonalDetails(CareerDetails career);

	public Object addSkills(CareerDetails career);

	public Object updateSkills(CareerDetails career);

	public Object updateEmploymentDetails(CareerDetails career);

	public Object getAppliedJob(CareerDetails career);
	
	public Object downloadResume(CareerDetails career);
	
	public Object imageUpload(SignUp sign);
	
	public Object updateCarrerDetails(CareerDetails career);
	
	public Object fetchFieldDetails(ResponseModel responseModel);
	
	public Object recruiterUpdatesCandidate(CareerDetails career);
	
	public Object recruiterAddsCandidate(CareerDetails career);
}
